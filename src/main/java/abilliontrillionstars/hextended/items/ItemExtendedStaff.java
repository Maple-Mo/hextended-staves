package abilliontrillionstars.hextended.items;

import abilliontrillionstars.hextended.HextendedStaves;
import at.petrak.hexcasting.common.items.ItemStaff;
import at.petrak.hexcasting.common.lib.HexAttributes;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * 1.20.1 overrode {@code getDefaultAttributeModifiers(EquipmentSlot)} and returned a Guava Multimap.
 *
 * <p>1.21.1 changed this twice over: attributes are now an {@link ItemAttributeModifiers} <b>data
 * component</b>, and that component is baked from {@code Item.Properties} inside the {@code Item}
 * constructor ({@code Properties.buildAndValidateComponents()}). Overriding
 * {@code getDefaultAttributeModifiers()} therefore never runs - which is exactly why the
 * "+0.15 grid zoom" was silently ignored. The modifiers have to be handed to the properties
 * object at registration time instead (same pattern hexcasting's own ItemLens uses).</p>
 */
public class ItemExtendedStaff extends ItemStaff {

    public static final AttributeModifier GRID_ZOOM = new AttributeModifier(
            HextendedStaves.resloc("extended_staff_grid_zoom"),
            0.15,
            AttributeModifier.Operation.ADD_VALUE);

    /** Baked into the item's ATTRIBUTE_MODIFIERS component by {@code Item.Properties#attributes}. */
    public static final ItemAttributeModifiers MODIFIERS = ItemAttributeModifiers.builder()
            .add(HexAttributes.GRID_ZOOM, GRID_ZOOM, EquipmentSlotGroup.MAINHAND)
            .add(HexAttributes.GRID_ZOOM, GRID_ZOOM, EquipmentSlotGroup.OFFHAND)
            .build();

    public ItemExtendedStaff(Item.Properties properties) {
        super(properties);
    }

    /** Convenience for the registry: a stack-to-one item that grants the grid zoom bonus. */
    public static Item.Properties properties() {
        return new Item.Properties().stacksTo(1).attributes(MODIFIERS);
    }
}
