<#
.SYNOPSIS
    Builds the Minecraft 1.21.1 / NeoForge port of Hextended Staves with plain javac.

.DESCRIPTION
    NeoForge 1.20.2+ loads mod jars compiled against official (Mojang) names directly, so no
    Gradle remap pipeline is required - javac + jar is enough.

    Requirements:
      * -NeoForgeHome : a local Minecraft 1.21.1 + NeoForge 21.1.x installation directory,
                        i.e. the folder that contains meta\libraries and meta\versions
                        (the game data folder of your launcher).
      * libs\hexcasting-neoforge-1.21.1-*.jar  Hex Casting for 1.21.1 (not published publicly yet)
      * libs\kotlinforforge-*-all.jar         Kotlin stdlib - Hex Casting's API is written in Kotlin
    Any other jar dropped into libs\ is added to the compile classpath as well.

.EXAMPLE
    pwsh -File tools/build.ps1 -NeoForgeHome 'C:\Users\me\AppData\Roaming\ModrinthApp\MC'

.EXAMPLE
    pwsh -File tools/build.ps1 -NeoForgeHome 'E:\MC' -ModVersion '1.21.1-1.0.3' -BugNote 'known-issue'
#>
param(
    [Parameter(Mandatory = $true)][string]$NeoForgeHome,
    [string]$NeoForgeVersion = '21.1.248',
    [string]$LibsDir = 'libs',
    [string]$OutDir = 'dist',
    [string]$ModVersion = '1.21.1-1.0.2',
    [string]$JavaHome = $env:JAVA_HOME,
    # Optional known-bug tag; the artifact keeps it in the file name.
    [string]$BugNote = ''
)

$ErrorActionPreference = 'Stop'

$Root       = Split-Path -Parent $PSScriptRoot
$SrcMain    = Join-Path $Root 'src\main'
$BuildDir   = Join-Path $Root 'build'
$ClassesDir = Join-Path $BuildDir 'classes'
$LibsPath   = if ([System.IO.Path]::IsPathRooted($LibsDir)) { $LibsDir } else { Join-Path $Root $LibsDir }
$OutPath    = if ([System.IO.Path]::IsPathRooted($OutDir)) { $OutDir } else { Join-Path $Root $OutDir }
$NeoForgeHome = (Resolve-Path $NeoForgeHome).Path

if (-not $JavaHome) {
    $javaCmd = Get-Command java -ErrorAction SilentlyContinue
    if (-not $javaCmd) { throw 'Java 21 not found: pass -JavaHome or set JAVA_HOME' }
    $JavaHome = Split-Path -Parent (Split-Path -Parent $javaCmd.Source)
}
$Javac   = Join-Path $JavaHome 'bin\javac.exe'
$JarTool = Join-Path $JavaHome 'bin\jar.exe'
foreach ($exe in @($Javac, $JarTool)) {
    if (-not (Test-Path $exe)) { throw "missing java tool: $exe" }
}

Write-Host "== javac: $Javac"

Write-Host "== resolving NeoForge $NeoForgeVersion from $NeoForgeHome"
$LibsRoot = Join-Path $NeoForgeHome 'meta\libraries'
$VersRoot = Join-Path $NeoForgeHome 'meta\versions'
if (-not (Test-Path $LibsRoot)) { throw "not a launcher data dir (missing meta\libraries): $NeoForgeHome" }

$versionDir = Get-ChildItem $VersRoot -Directory | Where-Object { $_.Name -like "*$NeoForgeVersion" } | Select-Object -First 1
if (-not $versionDir) { throw "NeoForge $NeoForgeVersion is not installed in $VersRoot" }
$versionJson = Get-ChildItem $versionDir.FullName -Filter '*.json' | Select-Object -First 1
if (-not $versionJson) { throw "version json not found in $($versionDir.FullName)" }
$json = Get-Content $versionJson.FullName -Raw | ConvertFrom-Json

$cp = New-Object System.Collections.Generic.List[string]
$nfDir = Join-Path $LibsRoot "net\neoforged\neoforge\$NeoForgeVersion"
foreach ($jar in @("neoforge-$NeoForgeVersion-client.jar", "neoforge-$NeoForgeVersion-universal.jar")) {
    $full = Join-Path $nfDir $jar
    if (-not (Test-Path $full)) { throw "missing NeoForge jar: $full" }
    $cp.Add($full)
}
$srg = Get-ChildItem (Join-Path $LibsRoot 'net\minecraft\client') -Recurse -Filter '*-srg.jar' | Select-Object -First 1
if (-not $srg) { throw 'Minecraft srg jar not found under meta\libraries\net\minecraft\client' }
$cp.Add($srg.FullName)
foreach ($lib in $json.libraries) {
    $rel = $lib.downloads.artifact.path
    if (-not $rel) { continue }
    $full = Join-Path $LibsRoot ($rel -replace '/', '\')
    if (Test-Path $full) { $cp.Add($full) }
}
# bootstraplauncher etc. live on the module path at runtime; on the class path they only cause
# duplicate-module errors at launch, so drop anything that is also listed in the -p argument
$moduleKeys = @{}
$jvmRaw = New-Object System.Collections.Generic.List[string]
foreach ($a in $json.arguments.jvm) {
    if ($a -is [string]) { $jvmRaw.Add($a) } else { foreach ($v in $a.value) { $jvmRaw.Add($v) } }
}
for ($i = 0; $i -lt $jvmRaw.Count; $i++) {
    if ($jvmRaw[$i] -eq '-p' -and ($i + 1) -lt $jvmRaw.Count) {
        $val = $jvmRaw[$i + 1].Replace('${library_directory}', $LibsRoot).Replace('${classpath_separator}', ';')
        foreach ($m in $val.Split(';')) {
            if ($m.Trim()) {
                $grand = Split-Path -Parent (Split-Path -Parent $m)
                $moduleKeys[(Split-Path $grand -Leaf).ToLowerInvariant()] = $true
            }
        }
    }
}
function Get-ArtifactKey([string]$p) {
    $grand = Split-Path -Parent (Split-Path -Parent $p)
    return (Split-Path $grand -Leaf).ToLowerInvariant()
}
$filtered = @($cp | Where-Object { -not $moduleKeys.ContainsKey((Get-ArtifactKey $_)) })
$cp = New-Object System.Collections.Generic.List[string]
foreach ($entry in $filtered) { $cp.Add($entry) }

Write-Host "== adding mod compile dependencies from $LibsPath"
if (-not (Test-Path $LibsPath)) { throw "missing libs folder: $LibsPath (see README)" }
$libJars = @(Get-ChildItem $LibsPath -Filter '*.jar' -ErrorAction SilentlyContinue)
if (-not ($libJars | Where-Object { $_.Name -like 'hexcasting-neoforge-1.21.1-*.jar' })) {
    throw "Hex Casting 1.21.1 jar not found in $LibsPath (expected hexcasting-neoforge-1.21.1-*.jar)"
}
if (-not ($libJars | Where-Object { $_.Name -like 'kotlinforforge-*-all.jar' })) {
    throw "kotlinforforge-*-all.jar not found in $LibsPath (Kotlin stdlib is required to compile against Hex Casting)"
}
foreach ($j in $libJars) { $cp.Add($j.FullName); Write-Host "   + $($j.Name)" }

Write-Host '== compiling'
if (Test-Path $ClassesDir) { Remove-Item $ClassesDir -Recurse -Force }
New-Item -ItemType Directory -Force -Path $ClassesDir, $OutPath | Out-Null
$sources = Get-ChildItem (Join-Path $SrcMain 'java') -Recurse -Filter '*.java' | ForEach-Object { $_.FullName }
Write-Host ("   java sources: " + $sources.Count)

$argFile = Join-Path $BuildDir 'javac.args'
$cpString = (($cp | Select-Object -Unique) -join ';') -replace '\\', '/'
$argLines = @(
    '--release', '21', '-encoding', 'UTF-8', '-nowarn', '-proc:none',
    '-d', "`"$($ClassesDir -replace '\\', '/')`"",
    "-cp `"$cpString`""
) + ($sources | ForEach-Object { "`"$($_ -replace '\\', '/')`"" })
[System.IO.File]::WriteAllLines($argFile, [string[]]$argLines, (New-Object System.Text.UTF8Encoding($false)))
& $Javac "@$argFile"
if ($LASTEXITCODE -ne 0) { throw "javac failed with exit code $LASTEXITCODE" }

Write-Host '== packaging'
Copy-Item (Join-Path $SrcMain 'resources\*') $ClassesDir -Recurse -Force

# the licence and attribution travel inside the jar, like upstream's from("LICENSE")
foreach ($legal in @('LICENSE', 'NOTICE')) {
    $legalPath = Join-Path $Root $legal
    if (Test-Path $legalPath) { Copy-Item $legalPath $ClassesDir -Force }
}
$tag = ''
if ($BugNote) { $tag = '-BUG-' + ($BugNote -replace '[^A-Za-z0-9\-\+]', '_') }
$jarName = "hextended-staves-$ModVersion-neoforge$tag.jar"
$outJar = Join-Path $OutPath $jarName
if (Test-Path $outJar) {
    $outJar = Join-Path $OutPath ($jarName -replace '\.jar$', ('-' + (Get-Date -Format 'yyyyMMdd-HHmmss') + '.jar'))
}
$manifest = Join-Path $BuildDir 'MANIFEST.MF'
@(
    'Manifest-Version: 1.0',
    'Implementation-Title: hextended',
    "Implementation-Version: $ModVersion",
    'Implementation-Vendor: hextended-staves (unofficial 1.21.1 NeoForge port)'
) | Set-Content -Path $manifest -Encoding ASCII
& $JarTool --create --file $outJar --manifest $manifest -C $ClassesDir .
if ($LASTEXITCODE -ne 0) { throw "jar failed with exit code $LASTEXITCODE" }

$hash = (Get-FileHash $outJar -Algorithm SHA256).Hash.ToLowerInvariant()
"$hash *$(Split-Path $outJar -Leaf)" | Set-Content (($outJar -replace '\.jar$', '.jar.sha256')) -Encoding ASCII

Write-Host ("== done: " + $outJar + " (" + [math]::Round((Get-Item $outJar).Length / 1KB, 1) + " KiB)")
Write-Host ("   sha256: " + $hash)
