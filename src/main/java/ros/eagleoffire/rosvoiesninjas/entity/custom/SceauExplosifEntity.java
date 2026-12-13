package ros.eagleoffire.rosvoiesninjas.entity.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.entity.ModDamageTypes;
import ros.eagleoffire.rosvoiesninjas.magicspells.MagicSpellsCommands;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

/**
 * An explosive seal. Once placed, it waits for its timer, then for a visible incantation, and explodes.
 * Touched, or caught in another explosion, it explodes at once. It spares nobody.
 */
public class SceauExplosifEntity extends SceauEntity {
    /** Ticks left before the explosion, -1 if nothing started the countdown. */
    private int fuse = -1;

    public SceauExplosifEntity(EntityType<? extends SceauEntity> entityType, Level level, SceauRank rank) {
        super(entityType, level, SceauType.EXPLOSIF, rank);
    }

    private static int incantationTicks() {
        return (int) (ModCommonConfigs.EXPLOSIF_INCANTATION_SECONDS.get() * 20);
    }

    /** Starts the countdown: the timer, then the incantation. */
    public void light(int timerSeconds) {
        this.fuse = timerSeconds * 20 + incantationTicks();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.fuse < 0 || this.isRemoved() || !(this.level() instanceof ServerLevel level)) return;

        if (this.fuse == 0) {
            this.explode(level);
            return;
        }
        int incantation = incantationTicks();
        if (this.fuse == incantation) {
            this.playSound(SoundEvents.TNT_PRIMED, 1.0F, 1.0F);
        }
        if (this.fuse <= incantation) {
            level.sendParticles(ParticleTypes.FLAME, this.getX(), this.getY(), this.getZ(), 6, 0.25, 0.25, 0.25, 0.02);
            level.sendParticles(ParticleTypes.ENCHANT, this.getX(), this.getY() + 0.5, this.getZ(), 10, 0.4, 0.4, 0.4, 0.5);
        }
        this.fuse--;
    }

    private void explode(ServerLevel level) {
        this.discard();
        ModCommonConfigs.Explosif config = ModCommonConfigs.EXPLOSIF.get(this.getRank());
        if (MagicSpellsCommands.castAt(level, this.position(), config.spell().get())) return;

        double radius = config.radius().get();
        DamageSource damage = ModDamageTypes.source(ModDamageTypes.EXPLOSIF, this, this.getOwner());
        for (Entity target : level.getEntities(this, AABB.ofSize(this.position(), 2 * radius, 2 * radius, 2 * radius))) {
            double distance = Math.sqrt(target.getBoundingBox().distanceToSqr(this.position()));
            if (distance >= radius) continue;
            if (target instanceof LivingEntity) {
                double hearts = config.hearts().get() * (1 - distance / radius) * Explosion.getSeenPercent(this.position(), target);
                if (hearts > 0) target.hurt(damage, (float) (hearts * 2));
            } else if (target instanceof AbstractSceauEntity) {
                target.hurt(damage, 1);
            }
        }

        // Blocks, sound and smoke. ModEvents keeps this second explosion from hurting anybody.
        level.explode(this, this.getX(), this.getY(), this.getZ(), config.blockPower().get().floatValue(),
                ModCommonConfigs.EXPLOSIF_BREAKS_BLOCKS.get() ? Level.ExplosionInteraction.BLOCK : Level.ExplosionInteraction.NONE);
    }

    /** Explodes on the next tick, so that a long chain of seals does not explode within a single call. */
    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (!this.level().isClientSide) this.fuse = 0;
        return true;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Fuse", fuse);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        fuse = tag.contains("Fuse") ? tag.getInt("Fuse") : -1;
    }
}
