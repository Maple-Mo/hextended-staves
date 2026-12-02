# Licence check — fork vs. upstream

Audit of the published fork (`Maple-Mo/hextended-staves`, branch `1.21.1-neoforge`) against the
original work (`abilliontrillionstars/hextended-staves`).

## Evidence collected

| Item | Upstream | This fork (before fix) | This fork (after fix) |
|---|---|---|---|
| Repository `LICENSE` | CC0-1.0 Universal | CC0-1.0 Universal (kept) | unchanged |
| Mod metadata licence field | `fabric.mod.json`: `"license": "CC0-1.0"` | `neoforge.mods.toml`: **`"MIT"`** ❌ | `"CC0-1.0"` ✅ |
| Licence file inside the built jar | included (`from("LICENSE")` in `build.gradle`) | **missing** ❌ | `LICENSE` + `NOTICE` included ✅ |
| Author credit in metadata | `authors: ["just_laniakea"]` | `authors = "Lanis / abilliontrillionstars"` (inaccurate) | `just_laniakea (abilliontrillionstars)` + `credits` ✅ |
| Bundled third-party binaries | none in the repo | none (jars git-ignored) ✅ | unchanged |
| Third-party dependency | Hex Casting (MIT) — not bundled | not bundled ✅ | unchanged |
| Other licence files / per-file headers | none | none | none |

## Obligations under CC0-1.0

CC0-1.0 is a public-domain dedication: it waives copyright and related rights, so there is **no
attribution requirement**, no copyleft, no share-alike and no redistribution restriction. The only
practical duty is not to imply that the original author endorses this fork, and to keep the licence
text available.

Concretely this fork needs to:

1. keep the `LICENSE` (CC0-1.0) text — done, repository root and inside the jar;
2. not misrepresent the licence of the code — fixed (`MIT` → `CC0-1.0` in the mod metadata);
3. state clearly that it is an unofficial fork, not endorsed by the author — stated in the mod
   metadata `credits` field and in `NOTICE`.

Attribution is voluntary here; it is provided in `NOTICE` and in the mod metadata because it is the
decent thing to do.

## Changes applied

* `src/main/resources/META-INF/neoforge.mods.toml`
  * `license = "CC0-1.0"`
  * `authors = "just_laniakea (abilliontrillionstars)"`
  * new `credits` line naming the original work, its licence, the port author and the DeepSeek tooling
* `tools/build.ps1` copies `LICENSE` and `NOTICE` into the jar, matching upstream behaviour
* `NOTICE` added at the repository root (origin, licence, changes, dependency note)
* `README.md` left untouched, as requested

The already published `v1.21.1-1.0.2` jar is **not** modified (append-only policy); the compliant
build is released separately as `v1.21.1-1.0.3`.
