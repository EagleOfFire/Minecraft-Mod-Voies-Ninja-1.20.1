package ros.eagleoffire.rosvoiesninjas.entity.custom;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.utils.Utils;

/** An explosive seal: it explodes as soon as it is hit, including by the explosion of another seal. */
public class SceauExplosifEntity extends SceauEntity {
    public SceauExplosifEntity(EntityType<? extends SceauEntity> entityType, Level level, SceauRank rank) {
        super(entityType, level, SceauType.EXPLOSIF, rank);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide && !this.isRemoved()) {
            // Removed first, so that the explosion does not hit this seal again.
            this.kill();
            this.level().explode(source.getEntity(), this.getX(), this.getY(), this.getZ(),
                    Utils.explosionRadius(this.getRank().getLevel()), Level.ExplosionInteraction.BLOCK);
        }
        return true;
    }
}
