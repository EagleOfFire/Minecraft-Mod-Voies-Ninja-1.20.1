package ros.eagleoffire.rosvoiesninjas.entity.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.entity.ModEntities;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;

import java.util.UUID;

/** The cloud of a smoke seal: it blinds those inside. It has no model, only particles. */
public class NuageFumigeneEntity extends Entity {
    private static final EntityDataAccessor<Integer> WIDTH = SynchedEntityData.defineId(NuageFumigeneEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HEIGHT = SynchedEntityData.defineId(NuageFumigeneEntity.class, EntityDataSerializers.INT);

    private int ticksLeft;
    /** Player the cloud does not blind, null when it blinds everybody. */
    @Nullable
    private UUID spared;

    public NuageFumigeneEntity(EntityType<? extends NuageFumigeneEntity> entityType, Level level) {
        super(entityType, level);
    }

    /** Releases the cloud of a seal of this rank. The position is the middle of its base. */
    public static void release(ServerLevel level, Vec3 pos, SceauRank rank, @Nullable UUID owner) {
        ModCommonConfigs.Fumigene config = ModCommonConfigs.FUMIGENE.get(rank);
        NuageFumigeneEntity cloud = new NuageFumigeneEntity(ModEntities.NUAGE_FUMIGENE.get(), level);
        cloud.setPos(pos);
        cloud.entityData.set(WIDTH, config.width().get());
        cloud.entityData.set(HEIGHT, config.height().get());
        cloud.ticksLeft = config.seconds().get() * 20;
        cloud.spared = config.blindsOwner().get() ? null : owner;
        level.addFreshEntity(cloud);
        level.sendParticles(ParticleTypes.EXPLOSION, pos.x, pos.y + 0.5, pos.z, 3, 0.5, 0.3, 0.5, 0);
        cloud.playSound(SoundEvents.FIREWORK_ROCKET_BLAST, 1.0F, 0.6F);
    }

    private AABB area() {
        double half = entityData.get(WIDTH) / 2.0;
        return new AABB(getX() - half, getY() - 0.5, getZ() - half, getX() + half, getY() + entityData.get(HEIGHT), getZ() + half);
    }

    @Override
    public void tick() {
        if (this.level().isClientSide) {
            this.smoke();
        } else if (--this.ticksLeft <= 0) {
            this.discard();
        } else if (this.tickCount % 5 == 0) {
            int blindness = ModCommonConfigs.FUMIGENE_BLINDNESS_SECONDS.get() * 20;
            for (LivingEntity entity : this.level().getEntitiesOfClass(LivingEntity.class, this.area(), EntitySelector.NO_SPECTATORS)) {
                if (!entity.getUUID().equals(this.spared)) {
                    entity.addEffect(new MobEffectInstance(MobEffects.BLINDNESS, blindness, 0, false, false));
                }
            }
        }
    }

    /** Enough smoke to hide somebody from the outside, which depends on the size of a side. The first puff fills the cloud. */
    private void smoke() {
        AABB area = this.area();
        int count = (int) (area.getXsize() * area.getYsize() / 4);
        if (this.tickCount == 1) count *= 40;
        for (int i = 0; i < count; i++) {
            this.level().addAlwaysVisibleParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, true,
                    area.minX + this.random.nextDouble() * area.getXsize(),
                    this.getY() + 0.2 + this.random.nextDouble() * entityData.get(HEIGHT) * 0.7,
                    area.minZ + this.random.nextDouble() * area.getZsize(), 0, 0.005, 0);
        }
    }

    @Override
    protected void defineSynchedData() {
        this.entityData.define(WIDTH, 5);
        this.entityData.define(HEIGHT, 3);
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Width", entityData.get(WIDTH));
        tag.putInt("Height", entityData.get(HEIGHT));
        tag.putInt("TicksLeft", ticksLeft);
        if (spared != null) tag.putUUID("Spared", spared);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        entityData.set(WIDTH, tag.getInt("Width"));
        entityData.set(HEIGHT, tag.getInt("Height"));
        ticksLeft = tag.getInt("TicksLeft");
        if (tag.hasUUID("Spared")) spared = tag.getUUID("Spared");
    }
}
