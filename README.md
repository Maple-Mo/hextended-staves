# Hextended Staves — Minecraft 1.21.1 / NeoForge port (unofficial)

> An arsenal-based Hex Casting addon, with its version upgraded using DeepSeek; may not be
> maintained going forward.

Unofficial community port of [Hextended Staves](https://github.com/abilliontrillionstars/hextended-staves)
(originally Minecraft 1.20.1 / Fabric) to **Minecraft 1.21.1 + NeoForge 21.1.x**.

This branch (`1.21.1-neoforge`) contains the port. Upstream's `main` branch is untouched, so the
1.20.1 Fabric version is still available there.

> Not affiliated with the original author. Upstream is released under CC0-1.0, and this port keeps
> the same terms (see `LICENSE`).

## Requirements

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge `21.1.248` or newer (`[21.1.248,)`) |
| Hex Casting | `0.12.0-devel` or newer (`[0.12.0-devel,)`) — **as of this release Hex Casting has no public 1.21.1 build**, you have to obtain/build it yourself |
| Optional | Patchouli (adds the guidebook entries), Curios (bauble slots) |

## Installing

Drop the jar from the [Releases](../../releases) page into your `mods` folder, next to Hex Casting
and its own dependencies (`paucal`, `caelus`, `inline`, `kotlinforforge`, `patchouli`).

## Building from source

There is no Gradle + remap pipeline here on purpose: NeoForge 1.20.2+ loads jars compiled against
official (Mojang) names directly, so `javac` + `jar` is enough.

```powershell
# 1. put the compile-time mod dependencies next to the project
mkdir libs
copy <your-hexcasting-neoforge-1.21.1-*.jar> libs\
copy <kotlinforforge-*-all.jar>                libs\

# 2. build (NeoForgeHome = the launcher folder that contains meta\libraries and meta\versions)
pwsh -File tools/build.ps1 -NeoForgeHome 'E:\MC'
```

The jar and its `.sha256` land in `dist/`.

## What changed compared to the 1.20.1 Fabric version

This is a real port, not a rename — the 1.20.5+ data-component migration alone touches every
item that stores state:

* **Registration**: `BuiltInRegistries` / manual `Registry.register` → NeoForge `DeferredRegister`
  (`Items`, `CreativeModeTab`, `RecipeSerializer`); ids are unchanged.
* **Item state moved from raw NBT to data components**: media (`HexDataComponents.MEDIA`),
  iota holder (`IOTA_HOLDER_IOTA` / `SEALED_IOTA_HOLDER`), spellbook pages
  (`SPELLBOOK_PAGES`, `SELECTED_SPELLBOOK_PAGE`, `SPELLBOOK_PAGE_NAMES`).
* **Attributes**: `getDefaultAttributeModifiers(EquipmentSlot)` (moved to `Item.Properties#attributes`,
  because 1.21 bakes the `ATTRIBUTE_MODIFIERS` component in the `Item` constructor — overriding the
  method is dead code), `AttributeModifier` is now a record keyed by `ResourceLocation`, and the
  attribute holders are `Holder<Attribute>`.
* **Recipes**: `CraftingContainer` → `CraftingInput`, `assemble(..., HolderLookup.Provider)`,
  `SimpleCraftingRecipeSerializer` factories take `CraftingBookCategory`, recipe JSON results use
  `result.id` instead of `result.item`, and the data folders are `recipe` / `advancement` /
  `tags/item`.
* **Client**: Fabric's colour-provider and model-predicate registries → `RegisterColorHandlersEvent.Item`
  and `ItemProperties.register` in `FMLClientSetupEvent`.
* **No mixins**: the 1.20.1 shift-scroll/bound-spellbook and overcast hooks were removed together
  with the items they served (see below), so this port ships zero mixins.

Removed on purpose (v1.0.2, on request): `hextended:spellbook_cover`, `hextended:bound_spellbook`
and `hextended:charged_amethyst_diadem` — item classes, registrations, recipes, models/textures,
advancement, book entry, lang keys and their supporting mixins.

Also fixed while porting: the improvised amethyst staff's capacity used a `static` field, so its
`50` dust capacity never took effect; it now really holds 50 dust.

See [docs/PORT-NOTES.md](docs/PORT-NOTES.md) for the full change list and
[docs/RELEASE-v1.21.1-1.0.2.md](docs/RELEASE-v1.21.1-1.0.2.md) for this release's notes.

## License and credits

* Upstream mod and assets: CC0-1.0 (see `LICENSE`), by Lanis / abilliontrillionstars.
* This port: released under the same CC0-1.0 terms.
* Hex Casting (dependency, not bundled): MIT, by petrak@ / gamma-delta.
