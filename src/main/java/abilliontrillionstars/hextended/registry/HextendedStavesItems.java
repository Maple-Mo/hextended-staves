package abilliontrillionstars.hextended.registry;

import abilliontrillionstars.hextended.HextendedStaves;
import abilliontrillionstars.hextended.items.ItemBatteryStaff;
import abilliontrillionstars.hextended.items.ItemDrawingOrb;
import abilliontrillionstars.hextended.items.ItemExtendedAmethystStaff;
import abilliontrillionstars.hextended.items.ItemExtendedStaff;
import at.petrak.hexcasting.common.items.ItemStaff;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

/**
 * 1.20.1 registered items by hand through BuiltInRegistries.ITEM; 1.21/NeoForge wants a
 * DeferredRegister, so the whole "map of ResourceLocation -> Item" was replaced by deferred
 * holders that keep the exact same registry ids (including the "staff/" sub-paths).
 */
public class HextendedStavesItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(HextendedStaves.MOD_ID);

    /** Registry order == creative tab order, like the original LinkedHashMap. */
    private static final List<DeferredItem<? extends Item>> TAB_ORDER = new ArrayList<>();

    private static <T extends Item> DeferredItem<T> add(String name, Function<Item.Properties, T> factory) {
        return add(name, factory, new Item.Properties().stacksTo(1));
    }

    private static <T extends Item> DeferredItem<T> add(String name, Function<Item.Properties, T> factory,
                                                       Item.Properties properties) {
        DeferredItem<T> item = ITEMS.registerItem(name, factory, properties);
        TAB_ORDER.add(item);
        return item;
    }

    // ---- plain (short) staves ----
    public static final DeferredItem<ItemStaff> MOSS_STAFF = add("staff/moss", ItemStaff::new);
    public static final DeferredItem<ItemStaff> FLOWERED_MOSS_STAFF = add("staff/flowered_moss", ItemStaff::new);
    public static final DeferredItem<ItemStaff> PRISMARINE_STAFF = add("staff/prismarine", ItemStaff::new);
    public static final DeferredItem<ItemStaff> DARK_PRISMARINE_STAFF = add("staff/dark_prismarine", ItemStaff::new);
    public static final DeferredItem<ItemStaff> OBSIDIAN_STAFF = add("staff/obsidian", ItemStaff::new);
    public static final DeferredItem<ItemStaff> PURPUR_STAFF = add("staff/purpur", ItemStaff::new);

    // ---- extended (long) decorative staves ----
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_MOSS_STAFF = add("staff/long/moss", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_FLOWERED_MOSS_STAFF = add("staff/long/flowered_moss", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_PRISMARINE_STAFF = add("staff/long/prismarine", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_DARK_PRISMARINE_STAFF = add("staff/long/dark_prismarine", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_OBSIDIAN_STAFF = add("staff/long/obsidian", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_PURPUR_STAFF = add("staff/long/purpur", ItemExtendedStaff::new, ItemExtendedStaff.properties());

    // ---- battery staves ----
    public static final DeferredItem<ItemBatteryStaff> LESSER_BATTERY_STAFF = add("staff/lesser_battery", ItemBatteryStaff::new);
    public static final DeferredItem<ItemStaff> SEALED_LESSER_BATTERY_STAFF = add("staff/sealed_lesser_battery", ItemStaff::new);
    public static final DeferredItem<ItemExtendedAmethystStaff> LESSER_BATTERY_EXTENDED_STAFF = add("staff/long/lesser_battery", ItemExtendedAmethystStaff::new, ItemExtendedAmethystStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> SEALED_LESSER_BATTERY_EXTENDED_STAFF = add("staff/long/sealed_lesser_battery", ItemExtendedStaff::new, ItemExtendedStaff.properties());

    // ---- extended wood staves ----
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_OAK_STAFF = add("staff/long/oak", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_SPRUCE_STAFF = add("staff/long/spruce", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_BIRCH_STAFF = add("staff/long/birch", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_JUNGLE_STAFF = add("staff/long/jungle", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_DARK_OAK_STAFF = add("staff/long/dark_oak", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_ACACIA_STAFF = add("staff/long/acacia", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_CRIMSON_STAFF = add("staff/long/crimson", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_WARPED_STAFF = add("staff/long/warped", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_MANGROVE_STAFF = add("staff/long/mangrove", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_BAMBOO_STAFF = add("staff/long/bamboo", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_CHERRY_STAFF = add("staff/long/cherry", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_EDIFIED_STAFF = add("staff/long/edified", ItemExtendedStaff::new, ItemExtendedStaff.properties());
    public static final DeferredItem<ItemExtendedStaff> EXTENDED_MINDSPLICE_STAFF = add("staff/long/mindsplice", ItemExtendedStaff::new, ItemExtendedStaff.properties());

    public static final DeferredItem<ItemExtendedStaff> EXTENDED_QUENCHED_STAFF = add("staff/long/quenched", ItemExtendedStaff::new, ItemExtendedStaff.properties());

    // ---- functional items ----
    public static final DeferredItem<ItemDrawingOrb> DRAWING_ORB = add("staff/drawing_orb", ItemDrawingOrb::new);

    /** Fills the creative tab in the same order the original mod registered its items. */
    public static void fillCreativeTab(CreativeModeTab.ItemDisplayParameters params, CreativeModeTab.Output output) {
        for (DeferredItem<? extends Item> item : TAB_ORDER) {
            output.accept(item.get());
        }
    }
}
