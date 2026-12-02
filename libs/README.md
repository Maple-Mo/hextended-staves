# libs/ — compile-time mod dependencies

This folder is **not** committed (see `.gitignore`); jars are only needed to compile locally.

Drop these in before running `tools/build.ps1`:

| file | why |
|---|---|
| `hexcasting-neoforge-1.21.1-*.jar` | the mod this is an addon for; all Hex Casting API calls compile against it |
| `kotlinforforge-*-all.jar` | Kotlin stdlib — Hex Casting's API is Kotlin, so javac needs the stdlib classes too |

Any further jar in this folder is appended to the compile classpath, so extra API dependencies can
simply be dropped in as well.

> Hex Casting has no public 1.21.1 release yet, so you have to supply a 1.21.1 build yourself.
