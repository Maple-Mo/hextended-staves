package abilliontrillionstars.hextended.items;

import at.petrak.hexcasting.api.addldata.ADIotaHolder;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironment;
import at.petrak.hexcasting.api.casting.eval.CastingEnvironmentComponent;
import at.petrak.hexcasting.api.casting.iota.EntityIota;
import at.petrak.hexcasting.api.casting.iota.Iota;
import at.petrak.hexcasting.xplat.IXplatAbstractions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/**
 * Lets a stored entity iota inside a really held drawing orb count as "in range".
 */
public class DrawingOrbAmbit implements CastingEnvironmentComponent.IsVecInRange {

    private final CastingEnvironment env;

    public static class DrawingOrbKey implements Key<IsVecInRange> {}

    public DrawingOrbAmbit(CastingEnvironment env) {
        this.env = env;
    }

    @Override
    public Key<IsVecInRange> getKey() {
        return new DrawingOrbKey();
    }

    @Override
    public boolean onIsVecInRange(Vec3 vec, boolean current) {
        LivingEntity caster = env.getCastingEntity();
        if (caster == null) {
            return current;
        }

        ItemStack orb = null;
        // a drawing orb must be held (in either hand)
        if (caster.getOffhandItem().getItem() instanceof ItemDrawingOrb) {
            orb = caster.getOffhandItem();
        }
        if (caster.getMainHandItem().getItem() instanceof ItemDrawingOrb) {
            orb = caster.getMainHandItem();
        }
        if (orb == null) {
            return current;
        }

        // an iota must be in that drawing orb
        ServerLevel level = env.getWorld();
        ADIotaHolder holder = IXplatAbstractions.INSTANCE.findDataHolder(orb);
        if (holder == null) {
            return current;
        }
        Iota datum = holder.readIota();
        if (datum == null) {
            return current;
        }

        // that iota must be something we can grant ambit on
        if (!(datum instanceof EntityIota entityIota)) {
            return current;
        }
        // 1.21 moved entity resolution behind the level: EntityIota#getEntity(ServerLevel)
        Entity entity = entityIota.getEntity(level);
        if (entity == null) {
            return current;
        }
        Vec3 target = entity.position();

        return current || vec == target;
    }
}
