package ros.eagleoffire.rosvoiesninjas.entity.custom;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

import java.util.List;

/**
 * A seal that goes off when somebody comes close.
 * Its owner does not set it off, and takes it back by hitting it. Hit by anybody else, it goes off.
 */
public abstract class SceauPiegeEntity extends SceauEntity {
    protected SceauPiegeEntity(EntityType<? extends SceauEntity> entityType, Level level, SceauType type, SceauRank rank) {
        super(entityType, level, type, rank);
    }

    /** Width in blocks of the zone that sets it off, centered on the seal. */
    protected abstract double triggerSize();

    /** Ticks before it can go off by itself, once placed. */
    protected abstract int armingTicks();

    /** What happens when it goes off. The seal is already removed. */
    protected abstract void goOff(ServerLevel level);

    private void trigger() {
        this.discard();
        this.goOff((ServerLevel) this.level());
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.level().isClientSide && !this.isRemoved() && this.tickCount >= this.armingTicks()
                && !this.targets(this.triggerSize()).isEmpty()) {
            this.trigger();
        }
    }

    /** Everybody in a zone centered on the seal but its owner, as long as no wall stands in between. */
    protected List<LivingEntity> targets(double size) {
        return this.level().getEntitiesOfClass(LivingEntity.class, AABB.ofSize(this.position(), size, size, size), entity ->
                entity.isAlive() && entity.attackable() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity)
                        && !this.isOwner(entity) && Explosion.getSeenPercent(this.position(), entity) > 0);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        boolean takenBack = !source.is(DamageTypeTags.IS_EXPLOSION) && source.getDirectEntity() instanceof Player player
                && (this.isOwner(player) || player.getAbilities().instabuild);
        if (takenBack) return super.hurt(source, amount);

        if (!this.level().isClientSide && !this.isRemoved()) {
            this.trigger();
        }
        return true;
    }

    /** Nobody broke it: the block behind it is gone, or a piston pushed it. It goes off instead of falling. */
    @Override
    public void dropItem(@Nullable Entity breaker) {
        if (breaker == null) {
            this.trigger();
        } else {
            super.dropItem(breaker);
        }
    }
}
