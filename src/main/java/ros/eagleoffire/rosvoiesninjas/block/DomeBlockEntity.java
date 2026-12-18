package ros.eagleoffire.rosvoiesninjas.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/** Remembers what a piece of dome replaced, and until when. */
public class DomeBlockEntity extends BlockEntity {
    private BlockState replaced = Blocks.AIR.defaultBlockState();
    /** Game time. */
    private long end;

    public DomeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlocks.DOME_ENTITY.get(), pos, state);
    }

    public BlockState getReplaced() {
        return replaced;
    }

    public void setReplaced(BlockState replaced) {
        this.replaced = replaced;
        this.setChanged();
    }

    public long getEnd() {
        return end;
    }

    /** Never shortens the dome. */
    public void lastUntil(long end) {
        this.end = Math.max(this.end, end);
        this.setChanged();
    }

    /** For the players who load the chunk while the dome is there: they never saw what it replaced. */
    @Override
    public CompoundTag getUpdateTag() {
        return this.getBlockState().getValue(DomeBlock.LOOK) == DomeBlock.Look.NONE ? super.getUpdateTag() : this.saveWithoutMetadata();
    }

    @Override
    protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        tag.put("Replaced", NbtUtils.writeBlockState(replaced));
        tag.putLong("End", end);
    }

    @Override
    public void load(CompoundTag tag) {
        super.load(tag);
        replaced = NbtUtils.readBlockState(BuiltInRegistries.BLOCK.asLookup(), tag.getCompound("Replaced"));
        end = tag.getLong("End");
    }
}
