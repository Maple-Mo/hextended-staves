package abilliontrillionstars.hextended;

import abilliontrillionstars.hextended.items.ItemDrawingOrb;
import abilliontrillionstars.hextended.registry.HextendedStavesItems;
import at.petrak.hexcasting.client.RegisterClientStuff;
import at.petrak.hexcasting.client.render.GaslightingTracker;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.minecraft.client.renderer.item.ItemProperties;

/**
 * Client-only wiring. 1.20.1 used fabric's ColorProviderRegistry / ModelPredicateProviderRegistry;
 * NeoForge uses the mod event bus (RegisterColorHandlersEvent) and ItemProperties.register instead.
 */
@EventBusSubscriber(modid = HextendedStaves.MOD_ID, bus = EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class HextendedStavesClient {

    private HextendedStavesClient() {
    }

    @SubscribeEvent
    public static void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // quenched staff cycles through its four "gaslighting" frames
            ItemProperties.register(
                    HextendedStavesItems.EXTENDED_QUENCHED_STAFF.get(),
                    GaslightingTracker.GASLIGHTING_PRED,
                    (stack, level, holder, seed) -> Math.abs(GaslightingTracker.getGaslightingAmount() % 4));

            // 0 = empty, 1 = filled, 2 = sealed
            ItemProperties.register(
                    HextendedStavesItems.DRAWING_ORB.get(),
                    ItemDrawingOrb.OVERLAY_PRED,
                    (stack, level, holder, seed) -> {
                        if (!ItemDrawingOrb.hasStoredIota(stack) && !ItemDrawingOrb.hasVisualOverride(stack)) {
                            return 0.0F;
                        }
                        return ItemDrawingOrb.isSealed(stack) ? 2.0F : 1.0F;
                    });
        });
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(
                RegisterClientStuff.makeIotaStorageColorizer(HextendedStavesItems.DRAWING_ORB.get()::getColor),
                HextendedStavesItems.DRAWING_ORB.get());
    }
}
