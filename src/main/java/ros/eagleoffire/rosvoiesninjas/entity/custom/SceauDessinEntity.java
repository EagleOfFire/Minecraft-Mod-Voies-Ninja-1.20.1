package ros.eagleoffire.rosvoiesninjas.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.entity.ModEntities;
import ros.eagleoffire.rosvoiesninjas.items.ModItems;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.OpenDrawingS2CPacket;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRules;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.utils.Messages;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * A seal being drawn on a block. It progresses as long as a fuin has the drawing screen open, faster if there are
 * several of them, and becomes an item for the player who started it. Left alone, it fades away.
 */
public class SceauDessinEntity extends AbstractSceauEntity {
    private static final EntityDataAccessor<Integer> TYPE = SynchedEntityData.defineId(SceauDessinEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> RANK = SynchedEntityData.defineId(SceauDessinEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> PROGRESS = SynchedEntityData.defineId(SceauDessinEntity.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Integer> DRAWERS = SynchedEntityData.defineId(SceauDessinEntity.class, EntityDataSerializers.INT);

    /** Players with the drawing screen open. */
    private final Set<UUID> drawers = new HashSet<>();
    private double drawnTicks;
    private int idleTicks;

    public SceauDessinEntity(EntityType<? extends SceauDessinEntity> entityType, Level level) {
        super(entityType, level);
    }

    /** Sticks a blank seal on the block the player looks at, and starts drawing it. */
    public static void start(ServerPlayer player, SceauType type, SceauRank rank) {
        // The menu does not offer these cases.
        if (player.isSpectator() || !SceauRules.canCreate(player, type, rank)) return;
        if (!SceauRules.canCarryMore(player)) {
            Messages.say(player, "sceau_limit", ModCommonConfigs.MAX_CARRIED.get());
            return;
        }

        HitResult hit = player.pick(ModCommonConfigs.DRAWING_DISTANCE.get(), 1.0F, false);
        SceauDessinEntity sceau = ModEntities.SCEAU_DESSIN.get().create(player.level());
        if (sceau == null || hit.getType() != HitResult.Type.BLOCK || !(hit instanceof BlockHitResult block)) {
            Messages.say(player, "no_block");
            return;
        }
        BlockPos pos = block.getBlockPos().relative(block.getDirection());
        sceau.entityData.set(TYPE, type.ordinal());
        sceau.entityData.set(RANK, rank.ordinal());
        sceau.setOwner(player);
        sceau.placeAt(pos, block.getDirection());
        if (!player.mayUseItemAt(pos, block.getDirection(), ItemStack.EMPTY) || !sceau.survives()) {
            Messages.say(player, "no_room");
            return;
        }
        player.level().addFreshEntity(sceau);
        sceau.playPlacementSound();
        sceau.join(player);
    }

    public SceauType getSceauType() {
        return SceauType.values()[entityData.get(TYPE)];
    }

    public SceauRank getRank() {
        return SceauRank.values()[entityData.get(RANK)];
    }

    /** From 0 to 1. */
    public float getProgress() {
        return entityData.get(PROGRESS);
    }

    /** Number of players drawing the seal. */
    public int getDrawers() {
        return entityData.get(DRAWERS);
    }

    /** Does nothing for somebody who already draws: opening the screen twice would count as closing it. */
    private void join(ServerPlayer player) {
        if (drawers.add(player.getUUID())) {
            ModMessages.sendToPlayer(new OpenDrawingS2CPacket(this.getId()), player);
        }
    }

    public void leave(Player player) {
        drawers.remove(player.getUUID());
    }

    private boolean canDraw(@Nullable Player player) {
        return player != null && player.isAlive() && SceauRules.isFuin(player)
                && player.distanceTo(this) <= ModCommonConfigs.DRAWING_DISTANCE.get() + 2;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.isRemoved() || !(this.level() instanceof ServerLevel level)) return;

        drawers.removeIf(id -> !this.canDraw(level.getPlayerByUUID(id)));
        entityData.set(DRAWERS, drawers.size());
        if (drawers.isEmpty()) {
            if (++idleTicks >= ModCommonConfigs.ABANDONED_SECONDS.get() * 20) this.discard();
            return;
        }

        idleTicks = 0;
        drawnTicks += 1 + (drawers.size() - 1) * ModCommonConfigs.HELPER_SPEED.get();
        double duration = ModCommonConfigs.DRAWING_SECONDS.get(this.getRank()).get() * 20;
        if (drawnTicks >= duration) {
            this.finish(level);
            return;
        }
        entityData.set(PROGRESS, (float) (drawnTicks / duration));
        if (this.tickCount % 5 == 0) {
            level.sendParticles(ParticleTypes.ENCHANT, this.getX(), this.getY() + 0.5, this.getZ(), 2 * drawers.size(), 0.3, 0.3, 0.3, 0.5);
        }
    }

    private void finish(ServerLevel level) {
        this.discard();
        ItemStack sceau = new ItemStack(ModItems.sceau(this.getSceauType(), this.getRank()));
        Player owner = this.getOwner();
        if (!this.canDraw(owner) || !SceauRules.canCarryMore(owner) || !owner.getInventory().add(sceau)) {
            this.spawnAtLocation(sceau);
        }
        level.sendParticles(ParticleTypes.ENCHANT, this.getX(), this.getY() + 0.5, this.getZ(), 40, 0.4, 0.4, 0.4, 1);
        this.playSound(SoundEvents.ENCHANTMENT_TABLE_USE, 1.0F, 1.0F);
    }

    /** Another fuin comes to help, or somebody resumes the drawing. */
    @Override
    public InteractionResult interact(Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer serverPlayer) {
            if (SceauRules.isFuin(player)) {
                this.join(serverPlayer);
            } else {
                Messages.say(serverPlayer, "not_fuin");
            }
        }
        return InteractionResult.sidedSuccess(this.level().isClientSide);
    }

    /** Broken before the end: there is nothing to give back. */
    @Override
    public void dropItem(@Nullable Entity breaker) {
        this.playSound(SoundEvents.ITEM_FRAME_BREAK, 1.0F, 1.0F);
    }

    @Override
    protected void defineSynchedData() {
        entityData.define(TYPE, 0);
        entityData.define(RANK, 0);
        entityData.define(PROGRESS, 0.0F);
        entityData.define(DRAWERS, 0);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putString("Type", this.getSceauType().name());
        tag.putString("Rank", this.getRank().name());
        tag.putDouble("DrawnTicks", drawnTicks);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(TYPE, SceauType.valueOf(tag.getString("Type")).ordinal());
        entityData.set(RANK, SceauRank.valueOf(tag.getString("Rank")).ordinal());
        drawnTicks = tag.getDouble("DrawnTicks");
    }
}
