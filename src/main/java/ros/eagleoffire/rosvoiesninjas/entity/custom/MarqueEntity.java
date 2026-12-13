package ros.eagleoffire.rosvoiesninjas.entity.custom;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.entity.ModEntities;
import ros.eagleoffire.rosvoiesninjas.sensoriel.Detection;
import ros.eagleoffire.rosvoiesninjas.technique.Technique;
import ros.eagleoffire.rosvoiesninjas.utils.Messages;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;

/** Carries a sensory technique to the first player it meets, in a straight line. It has no model: only its owner sees its trail. */
public class MarqueEntity extends ThrowableProjectile {
    private static final float BLOCKS_PER_TICK = 2.0F;

    private Technique technique = Technique.MARQUE;
    private int ticksLeft;

    public MarqueEntity(EntityType<? extends MarqueEntity> entityType, Level level) {
        super(entityType, level);
    }

    public static void launch(ServerPlayer player, Technique technique) {
        MarqueEntity mark = new MarqueEntity(ModEntities.MARQUE.get(), player.level());
        mark.setOwner(player);
        mark.technique = technique;
        mark.ticksLeft = Mth.ceil(ModCommonConfigs.SENSORIEL.projectileDistance.get() / BLOCKS_PER_TICK);
        mark.setPos(player.getX(), player.getEyeY() - 0.1, player.getZ());
        mark.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, BLOCKS_PER_TICK, 0.0F);
        player.level().addFreshEntity(mark);
    }

    @Override
    public void tick() {
        super.tick();
        if (!(this.level() instanceof ServerLevel level) || this.isRemoved()) return;
        if (!(this.getOwner() instanceof ServerPlayer owner) || --this.ticksLeft <= 0) {
            this.miss();
            return;
        }
        level.sendParticles(owner, ParticleTypes.END_ROD, true, this.getX(), this.getY(), this.getZ(), 1, 0, 0, 0, 0);
    }

    @Override
    protected boolean canHitEntity(Entity target) {
        return this.getOwner() instanceof ServerPlayer owner && Detection.isDetectable(owner, target);
    }

    @Override
    protected void onHitEntity(EntityHitResult hit) {
        if (this.getOwner() instanceof ServerPlayer owner && hit.getEntity() instanceof ServerPlayer target) {
            this.discard();
            PlayerVoiesNinjas.of(owner).getSensoriel().touch(owner, target, technique);
        }
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        if (!this.level().isClientSide) this.miss();
    }

    private void miss() {
        this.discard();
        if (this.getOwner() instanceof ServerPlayer owner) Messages.say(owner, "touched_nobody");
    }

    @Override
    protected float getGravity() {
        return 0.0F;
    }

    @Override
    protected void defineSynchedData() {
    }
}
