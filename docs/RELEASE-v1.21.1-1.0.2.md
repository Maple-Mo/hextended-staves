# Release v1.21.1-1.0.2

> An arsenal-based Hex Casting addon, with its version upgraded using DeepSeek; may not be
> maintained going forward.

Unofficial **Minecraft 1.21.1 / NeoForge** port of Hextended Staves (upstream: Minecraft 1.20.1 / Fabric).

## Download

* `hextended-staves-1.21.1-1.0.2-neoforge.jar`
* `hextended-staves-1.21.1-1.0.2-neoforge.jar.sha256`

## Requirements

* Minecraft **1.21.1**
* NeoForge **21.1.248** or newer
* **Hex Casting for 1.21.1** (`0.12.0-devel` or newer) plus its own dependencies
  (`paucal`, `caelus`, `inline`, `kotlinforforge`, `patchouli`)

> Hex Casting has **no public 1.21.1 release** at the time of this build, so this jar only works if
> you already have a 1.21.1 Hex Casting build (for example a development build). The mod declares
> `hexcasting [0.12.0-devel,)` and will refuse to load otherwise.

## Contents

Everything from the 1.20.1 version **except** the three items removed in this release:

* decorative staves (moss, flowered moss, prismarine, dark prismarine, obsidian, purpur)
* extended ("long") staves for all vanilla and edified woods, plus quenched and mindsplice
* improvised amethyst battery staves (short, extended and sealed variants)
* the drawing orb, its entity-iota ambit behaviour and its sealing recipe
* the creative tab, guidebook entries and recipes (33 recipes)

Removed in this release:

* `hextended:spellbook_cover`
* `hextended:bound_spellbook`
* `hextended:charged_amethyst_diadem`

Their item registrations, recipes, models/textures, advancement, guidebook entry, lang keys and the
mixins that supported them are gone as well — this build ships no mixins.

## Notes

* The extended staves really grant `+0.15` grid zoom now (the 1.20.1 code hooked a method that 1.21
  never calls; see `docs/PORT-NOTES.md` §3). Attributes are applied on equip, so switch hand slots
  once after installing.
* Item ids are unchanged from 1.20.1. Worlds that still contain the three removed items will show
  them as missing items; remove them before/after updating.
* License: CC0-1.0 (same as upstream). Not affiliated with the upstream author.
