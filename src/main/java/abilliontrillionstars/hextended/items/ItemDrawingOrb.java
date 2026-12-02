package abilliontrillionstars.hextended.items;

import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.api.item.IotaHolderItem;
import at.petrak.hexcasting.common.items.ItemStaff;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * 1.20.1 stored the iota as a raw compound tag ("data") plus a "sealed" boolean.
 * 1.21 hexcasting moved to data components: IOTA_HOLDER_IOTA and SEALED_IOTA_HOLDER.
 */
public class ItemDrawingOrb extends ItemStaff implements IotaHolderItem {

    public ItemDrawingOrb(Item.Properties properties) {
        super(properties);
    }

    /** Same id the original used (it deliberately lived in the hexcasting namespace). */
    public static final ResourceLocation OVERLAY_PRED =
            ResourceLocation.fromNamespaceAndPath("hexcasting", "overlay_layer");

    public static boolean isSealed(ItemStack stack) {
        return stack.has(HexDataComponents.SEALED_IOTA_HOLDER.get());
    }

    public static void seal(ItemStack stack) {
        stack.set(HexDataComponents.SEALED_IOTA_HOLDER.get(), Unit.INSTANCE);
    }

    @Override
    public boolean writeable(ItemStack stack) {
        return !isSealed(stack);
    }

    @Override
    public boolean canWrite(ItemStack stack, Iota iota) {
        return iota == null || !isSealed(stack);
    }

    @Override
    public void writeDatum(ItemStack stack, Iota iota) {
        if (iota == null) {
            stack.remove(HexDataComponents.IOTA_HOLDER_IOTA.get());
            stack.remove(HexDataComponents.SEALED_IOTA_HOLDER.get());
        } else if (!isSealed(stack)) {
            stack.set(HexDataComponents.IOTA_HOLDER_IOTA.get(), iota);
        }
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        IotaHolderItem.appendHoverText(this, stack, tooltip, flag);
        super.appendHoverText(stack, context, tooltip, flag);
    }

    /** Used by the client model predicate: 0 = empty, 1 = filled, 2 = sealed. */
    public static boolean hasStoredIota(ItemStack stack) {
        return stack.has(HexDataComponents.IOTA_HOLDER_IOTA.get());
    }

    /** 1.21 equivalent of the old TAG_OVERRIDE_VISUALLY NBT check. */
    public static boolean hasVisualOverride(ItemStack stack) {
        return stack.getOrDefault(HexDataComponents.VISUAL_OVERRIDE.get(), java.util.Optional.<at.petrak.hexcasting.api.casting.iota.IotaType<?>>empty()).isPresent();
    }

    @SuppressWarnings("unused")
    private static Level unusedLevelKeepImports(Level level) {
        return level;
    }
}

