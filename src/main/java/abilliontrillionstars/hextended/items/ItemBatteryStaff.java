package abilliontrillionstars.hextended.items;

import at.petrak.hexcasting.api.item.MediaHolderItem;
import at.petrak.hexcasting.api.misc.MediaConstants;
import at.petrak.hexcasting.api.utils.MathUtils;
import at.petrak.hexcasting.api.utils.MediaHelper;
import at.petrak.hexcasting.common.items.ItemStaff;
import at.petrak.hexcasting.common.lib.HexDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.text.DecimalFormat;

import static at.petrak.hexcasting.common.items.magic.ItemMediaHolder.HEX_COLOR;
import java.util.List;

/**
 * 1.20.1 kept the stored media in the "media" NBT int. 1.21 hexcasting stores it in the
 * {@link HexDataComponents#MEDIA} data component, so reading NBT here would always yield 0.
 */
public class ItemBatteryStaff extends ItemStaff implements MediaHolderItem {

    public static final long CAPACITY_IN_DUST = 30;

    private static final DecimalFormat DUST_AMOUNT = new DecimalFormat("###,###.##");
    private static final DecimalFormat PERCENTAGE = new DecimalFormat("####");

    public ItemBatteryStaff(Properties properties) {
        super(properties);
    }

    /** Capacity in dust units; subclasses override this (the 1.20.1 code accidentally used the static field). */
    protected long capacityInDust() {
        return CAPACITY_IN_DUST;
    }

    @Override
    public long getMedia(ItemStack stack) {
        return stack.getOrDefault(HexDataComponents.MEDIA.get(), 0L);
    }

    @Override
    public long getMaxMedia(ItemStack stack) {
        return MediaConstants.DUST_UNIT * capacityInDust();
    }

    @Override
    public void setMedia(ItemStack stack, long media) {
        long clamped = MathUtils.clamp(media, 0, getMaxMedia(stack));
        if (clamped <= 0) {
            stack.remove(HexDataComponents.MEDIA.get());
        } else {
            stack.set(HexDataComponents.MEDIA.get(), clamped);
        }
    }

    @Override
    public boolean canProvideMedia(ItemStack stack) {
        return true;
    }

    @Override
    public boolean canRecharge(ItemStack stack) {
        return false;
    }

    @Override
    public void onCraftedBy(ItemStack stack, Level level, Player player) {
        setMedia(stack, getMaxMedia(stack));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getMaxMedia(stack) > 0;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return MediaHelper.mediaBarWidth(getMedia(stack), getMaxMedia(stack));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return MediaHelper.mediaBarColor(getMedia(stack), getMaxMedia(stack));
    }

    @Override
    public long withdrawMedia(ItemStack stack, long cost, boolean simulate) {
        long mediaHere = getMedia(stack);
        if (cost < 0) {
            cost = mediaHere;
        }
        if (!simulate) {
            long mediaLeft = mediaHere - cost;
            setMedia(stack, mediaLeft);
            // the improvised staff crumbles away once it is (nearly) spent
            if (mediaLeft < 100) {
                stack.shrink(1);
            }
        }
        return Math.min(cost, mediaHere);
    }

    public static ItemStack withMedia(ItemStack stack, long media, long maxMedia) {
        stack.set(HexDataComponents.MEDIA.get(), MathUtils.clamp(media, 0, maxMedia));
        stack.set(HexDataComponents.MEDIA_MAX.get(), maxMedia);
        return stack;
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        long maxMedia = getMaxMedia(stack);
        if (maxMedia > 0) {
            long media = getMedia(stack);
            float fullness = getMediaFullness(stack);

            TextColor color = TextColor.fromRgb(MediaHelper.mediaBarColor(media, maxMedia));

            Component mediamount = Component.literal(DUST_AMOUNT.format(media / (float) MediaConstants.DUST_UNIT))
                    .withStyle(style -> style.withColor(HEX_COLOR));
            Component percentFull = Component.literal(PERCENTAGE.format(100f * fullness) + "%")
                    .withStyle(style -> style.withColor(color));
            Component maxCapacity = Component.translatable("hexcasting.tooltip.media",
                            DUST_AMOUNT.format(maxMedia / (float) MediaConstants.DUST_UNIT))
                    .withStyle(style -> style.withColor(HEX_COLOR));

            tooltip.add(Component.translatable("hexcasting.tooltip.media_amount.advanced",
                    mediamount, maxCapacity, percentFull));
        }

        super.appendHoverText(stack, context, tooltip, flag);
    }

    // kept for parity with the original API surface
    @SuppressWarnings("unused")
    private static Component styled(Component component, ChatFormatting formatting) {
        return component.copy().withStyle(formatting);
    }
}


