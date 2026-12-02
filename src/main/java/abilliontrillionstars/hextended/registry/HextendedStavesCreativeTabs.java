package abilliontrillionstars.hextended.registry;

import abilliontrillionstars.hextended.HextendedStaves;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class HextendedStavesCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, HextendedStaves.MOD_ID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> STAVES =
            TABS.register("staves", () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + HextendedStaves.MOD_ID))
                    .icon(() -> new ItemStack(HextendedStavesItems.MOSS_STAFF.get()))
                    .displayItems(HextendedStavesItems::fillCreativeTab)
                    .build());
}
