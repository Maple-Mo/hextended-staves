# Port notes — 1.20.1 Fabric → 1.21.1 NeoForge

Reference summary of everything that had to change. The 1.20.1 sources live on upstream `main`;
this branch is the port.

## 1. Loader and registration

| 1.20.1 Fabric | 1.21.1 NeoForge |
|---|---|
| `ModInitializer#onInitialize` | `@Mod(modId)` constructor + `IEventBus` |
| `Registry.register(BuiltInRegistries.ITEM, id, item)` | `DeferredRegister.Items` / `DeferredItem` |
| `ItemGroupEvents.MODIFY_ENTRIES_ALL` | `CreativeModeTab.builder().displayItems(...)` + `DeferredRegister<CreativeModeTab>` |
| `Registry.register(BuiltInRegistries.RECIPE_SERIALIZER, ...)` | `DeferredRegister<RecipeSerializer<?>>` |
| `new ResourceLocation(ns, path)` | `ResourceLocation.fromNamespaceAndPath(ns, path)` |

Registry ids are byte-for-byte identical to the 1.20.1 version (including paths such as
`hextended:staff/long/oak`), so resource packs and datapacks keep working.

## 2. NBT → data components (1.20.5+)

All item state used to live in raw NBT; on 1.21 those values would silently read back as defaults:

| old NBT key | 1.21 location |
|---|---|
| `media` (battery staff charge) | `HexDataComponents.MEDIA` (`long`) |
| `data` / `sealed` (drawing orb) | `HexDataComponents.IOTA_HOLDER_IOTA` / `SEALED_IOTA_HOLDER` |
| `pages` / `page_idx` / `page_names` | `HexDataComponents.SPELLBOOK_PAGES` / `SELECTED_SPELLBOOK_PAGE` / `SPELLBOOK_PAGE_NAMES` |

## 3. Items

* `ItemBatteryStaff` became a `MediaHolderItem` backed by the `MEDIA` component;
  `withdrawMedia` keeps the original "staff crumbles when nearly empty" behaviour.
* `ItemDrawingOrb` implements `IotaHolderItem` through components; sealing sets
  `SEALED_IOTA_HOLDER` (`Unit`), and the client model predicate id stays
  `hexcasting:overlay_layer` so old resource packs still resolve.
* `ItemExtendedStaff` / `ItemExtendedAmethystStaff` grant the `+0.15` grid-zoom attribute **through
  `Item.Properties#attributes(ItemAttributeModifiers)`**. Overriding
  `getDefaultAttributeModifiers()` (the 1.20.1 way) does nothing on 1.21: the `ATTRIBUTE_MODIFIERS`
  component is baked from the properties inside the `Item` constructor, so that override is dead code.
* `AttributeModifier` is now a record `(ResourceLocation id, double amount, Operation)`;
  `Operation.ADDITION` → `ADD_VALUE`, `MULTIPLY_BASE` → `ADD_MULTIPLIED_BASE`, and the attributes are
  `Holder<Attribute>`.
* `HexBaubleItem#getHexBaubleAttrs` returns `Multimap<Holder<Attribute>, AttributeModifier>`.
* `appendHoverText` takes an `Item.TooltipContext` as its second parameter.

## 4. Recipes

* `CraftingContainer` → `CraftingInput`; `assemble(CraftingInput, HolderLookup.Provider)`.
* `SimpleCraftingRecipeSerializer` factories are now `create(CraftingBookCategory)`; the
  `ResourceLocation` constructor parameter is gone (ids live on the `RecipeHolder`).
* Recipe JSON item stacks use `result.id`, **not** `result.item`; writing the old key makes the whole
  recipe fail to parse and disappear without a loud error.
* Data directories were renamed: `recipes` → `recipe`, `advancements` → `advancement`,
  `tags/items` → `tags/item` (1.20.5+).

## 5. Client

| 1.20.1 Fabric | 1.21.1 NeoForge |
|---|---|
| `ColorProviderRegistry.ITEM.register(...)` | `RegisterColorHandlersEvent.Item` |
| `FabricModelPredicateProviderRegistry.register(...)` | `ItemProperties.register(...)` inside `FMLClientSetupEvent` |
| `ClientModInitializer` | `@EventBusSubscriber(bus = MOD, value = DIST.CLIENT)` |

## 6. Content removed in v1.0.2

`hextended:spellbook_cover`, `hextended:bound_spellbook`, `hextended:charged_amethyst_diadem` were
dropped together with everything that supported them (item classes, registrations, recipes, models
and textures, advancement, Patchouli entry, lang keys, and the three mixins that only existed for
the bound spellbook page-scrolling and the diadem's overcast hook). The port therefore ships **no
mixins at all** and no `hextended.mixins.json`.

## 7. Deliberate differences from the 1.20.1 sources

* Unfinished Botania staves (5 short + 5 long) were not carried over: upstream registers them
  unconditionally although the repository contains no models, textures or lang keys for them
  (they were commented out as "register only if botania is loaded").
* The amethyst staff capacity bug is fixed (see §3).
* The upstream empty `DataGenerator` and the Fabric template `ExampleClientMixin` were dropped.
