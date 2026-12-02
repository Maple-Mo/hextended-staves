package abilliontrillionstars.hextended.items;

import abilliontrillionstars.hextended.HextendedStaves;
import at.petrak.hexcasting.common.lib.HexAttributes;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/**
 * Same story as {@link ItemExtendedStaff}: the attribute modifiers are baked from
 * {@code Item.Properties} when the item is constructed, so they are declared here as a static
 * component and applied by {@link #properties()}.
 */
public class ItemExtendedAmethystStaff extends ItemBatteryStaff {

    public static final int CAPACITY_IN_DUST = 50;

    /** Base multiplier, matching the original MULTIPLY_BASE operation. */
    public static final AttributeModifier GRID_ZOOM = new AttributeModifier(
            HextendedStaves.resloc("extended_amethyst_staff_grid_zoom"),
            0.15,
            AttributeModifier.Operation.ADD_MULTIPLIED_BASE);

    public static final ItemAttributeModifiers MODIFIERS = ItemAttributeModifiers.builder()
            .add(HexAttributes.GRID_ZOOM, GRID_ZOOM, EquipmentSlotGroup.HEAD)
            .add(HexAttributes.GRID_ZOOM, GRID_ZOOM, EquipmentSlotGroup.MAINHAND)
            .add(HexAttributes.GRID_ZOOM, GRID_ZOOM, EquipmentSlotGroup.OFFHAND)
            .build();

    public ItemExtendedAmethystStaff(Item.Properties properties) {
        super(properties);
    }

    @Override
    protected long capacityInDust() {
        return CAPACITY_IN_DUST;
    }

    public static Item.Properties properties() {
        return new Item.Properties().stacksTo(1).attributes(MODIFIERS);
    }
}
