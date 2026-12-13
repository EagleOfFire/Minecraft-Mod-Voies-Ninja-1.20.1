package ros.eagleoffire.rosvoiesninjas.entity.custom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DiodeBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/** What all the seals stuck on a block share: a place on any face of the block, like an item frame, and an owner. */
public abstract class AbstractSceauEntity extends HangingEntity {
    /** Distance from the center of the block to the seal, so that it lies against the face behind it. */
    private static final double OFFSET = 0.46875D;

    /** Player who placed the seal, null if it was not placed by hand. */
    @Nullable
    private UUID owner;

    protected AbstractSceauEntity(EntityType<? extends AbstractSceauEntity> entityType, Level level) {
        super(entityType, level);
    }

    public void setOwner(Player player) {
        this.owner = player.getUUID();
    }

    protected boolean isOwner(Entity entity) {
        return entity.getUUID().equals(owner);
    }

    @Nullable
    protected UUID getOwnerId() {
        return owner;
    }

    /** The owner, if they are in the same dimension. */
    @Nullable
    protected Player getOwner() {
        return owner == null ? null : this.level().getPlayerByUUID(owner);
    }

    /** Puts the seal in the block at {@code pos}, against the block behind it. */
    public void placeAt(BlockPos pos, Direction facing) {
        this.pos = pos;
        this.setDirection(facing);
    }

    @Override
    protected void setDirection(Direction facing) {
        this.direction = facing;
        if (facing.getAxis().isHorizontal()) {
            this.setXRot(0.0F);
            this.setYRot(facing.get2DDataValue() * 90);
        } else {
            this.setXRot(-90 * facing.getAxisDirection().getStep());
            this.setYRot(0.0F);
        }
        this.xRotO = this.getXRot();
        this.yRotO = this.getYRot();
        this.recalculateBoundingBox();
    }

    @Override
    protected void recalculateBoundingBox() {
        if (this.direction == null) return;

        double x = this.pos.getX() + 0.5D - this.direction.getStepX() * OFFSET;
        double y = this.pos.getY() + 0.5D - this.direction.getStepY() * OFFSET;
        double z = this.pos.getZ() + 0.5D - this.direction.getStepZ() * OFFSET;
        this.setPosRaw(x, y, z);

        // Half sizes in blocks: one pixel thick, along the axis the seal faces.
        Direction.Axis axis = this.direction.getAxis();
        double halfX = (axis == Direction.Axis.X ? 1 : this.getWidth()) / 32.0D;
        double halfY = (axis == Direction.Axis.Y ? 1 : this.getHeight()) / 32.0D;
        double halfZ = (axis == Direction.Axis.Z ? 1 : this.getWidth()) / 32.0D;
        this.setBoundingBox(new AABB(x - halfX, y - halfY, z - halfZ, x + halfX, y + halfY, z + halfZ));
    }

    @Override
    public boolean survives() {
        if (!this.level().noCollision(this)) return false;

        BlockState support = this.level().getBlockState(this.pos.relative(this.direction.getOpposite()));
        boolean supported = support.isSolid() || this.direction.getAxis().isHorizontal() && DiodeBlock.isDiode(support);
        return supported && this.level().getEntities(this, this.getBoundingBox(), HANGING_ENTITY).isEmpty();
    }

    @Override
    public int getWidth() {
        return 12;
    }

    @Override
    public int getHeight() {
        return 12;
    }

    @Override
    protected float getEyeHeight(Pose pose, EntityDimensions size) {
        return 0.0F;
    }

    @Override
    public float getPickRadius() {
        return 0.0F;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double distance) {
        double range = 16.0D * 64.0D * getViewScale();
        return distance < range * range;
    }

    @Override
    public void playPlacementSound() {
        this.playSound(SoundEvents.ITEM_FRAME_PLACE, 1.0F, 1.0F);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putByte("Facing", (byte) this.direction.get3DDataValue());
        if (owner != null) tag.putUUID("Owner", owner);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        this.setDirection(Direction.from3DDataValue(tag.getByte("Facing")));
        if (tag.hasUUID("Owner")) owner = tag.getUUID("Owner");
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket() {
        return new ClientboundAddEntityPacket(this, this.direction.get3DDataValue(), this.getPos());
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        this.setDirection(Direction.from3DDataValue(packet.getData()));
    }
}
