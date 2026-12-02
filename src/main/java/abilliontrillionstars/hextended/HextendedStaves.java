package abilliontrillionstars.hextended;

import abilliontrillionstars.hextended.items.DrawingOrbAmbit;
import abilliontrillionstars.hextended.registry.HextendedStavesCreativeTabs;
import abilliontrillionstars.hextended.registry.HextendedStavesItems;
import abilliontrillionstars.hextended.registry.HextendedStavesRecipes;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * NeoForge 1.21.1 entry point.
 * Ported from the 1.20.1 Fabric version of hextended-staves by Lanis / abilliontrillionstars.
 */
@Mod(HextendedStaves.MOD_ID)
public class HextendedStaves {

    public static final String MOD_ID = "hextended";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public HextendedStaves(IEventBus modBus, ModContainer container) {
        LOGGER.info("Hextended Staves (NeoForge 1.21.1 port) is initialising");

        HextendedStavesItems.ITEMS.register(modBus);
        HextendedStavesCreativeTabs.TABS.register(modBus);
        HextendedStavesRecipes.SERIALIZERS.register(modBus);

        modBus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        // Gives the drawing orb its insane ambit extension.
        // 1.21.1 signature gained the CastingImage parameter.
        event.enqueueWork(() -> CastingEnvironment.addCreateEventListener(
                (castenv, image) -> castenv.addExtension(new DrawingOrbAmbit(castenv))
        ));
    }

    public static ResourceLocation resloc(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
