package ros.eagleoffire.rosvoiesninjas.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import ros.eagleoffire.rosvoiesninjas.config.ModClientConfigs;
import ros.eagleoffire.rosvoiesninjas.dome.Dome;
import ros.eagleoffire.rosvoiesninjas.dome.DomeShell;
import ros.eagleoffire.rosvoiesninjas.dome.Domes;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;

/**
 * A piece of the dome of a barrier seal: unbreakable, invisible and temporary. At the end, it puts back what it replaced,
 * even after a restart of the server.
 */
public class DomeBlock extends HalfTransparentBlock implements EntityBlock {
    /** Changes the block without any effect on its neighbours, so that plants and water around the dome do not move. */
    private static final int SILENT = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    /**
     * Ticks between two checks of the end. A scheduled tick is saved with the time that was left when the chunk was saved: a
     * single one at the end would come too late after a restart, or after a while without anybody around.
     */
    private static final int CHECK_INTERVAL = 20;

    public DomeBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(-1.0F, 3600000.0F).noLootTable().noOcclusion().lightLevel(state -> 5)
                .sound(SoundType.GLASS).pushReaction(PushReaction.BLOCK)
                .isValidSpawn((state, level, pos, type) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false));
    }

    /**
     * Raises a sphere around the block at {@code center}. It replaces everything on its way, the ground included, so that
     * nobody digs their way out. Only the blocks with contents stay, such as chests. An older dome there lasts longer.
     */
    public static void raise(ServerLevel level, BlockPos center, SceauRank rank, int radius, int ticks) {
        long start = level.getGameTime();
        long end = start + ticks;
        for (BlockPos pos : BlockPos.betweenClosed(center.offset(-radius, -radius, -radius), center.offset(radius, radius, radius))) {
            boolean inWall = DomeShell.contains(pos.getX() - center.getX(), pos.getY() - center.getY(), pos.getZ() - center.getZ(), radius);
            if (!inWall || level.isOutsideBuildHeight(pos)) continue;

            BlockState replaced = level.getBlockState(pos);
            if (!replaced.hasBlockEntity()) {
                level.setBlock(pos, ModBlocks.DOME.get().defaultBlockState(), SILENT);
                level.scheduleTick(pos, ModBlocks.DOME.get(), Math.min(ticks, CHECK_INTERVAL));
                if (level.getBlockEntity(pos) instanceof DomeBlockEntity dome) dome.setReplaced(replaced);
            }
            if (level.getBlockEntity(pos) instanceof DomeBlockEntity dome) dome.lastUntil(end);
        }
        Domes.add(level, new Dome(center.immutable(), radius, rank, start, end));
    }

    /** Each client draws a smooth sphere instead, and only shows the blocks if its config asks for them. */
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return ModClientConfigs.showsDomeBlocks() ? RenderShape.MODEL : RenderShape.INVISIBLE;
    }

    /** The daylight goes through, as for the barrier block of the game. */
    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    /** An invisible block does not darken the corners of its neighbours. */
    @Override
    public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Override
    public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!(level.getBlockEntity(pos) instanceof DomeBlockEntity dome)) return;
        long ticksLeft = dome.getEnd() - level.getGameTime();
        if (ticksLeft > 0) {
            level.scheduleTick(pos, this, (int) Math.min(ticksLeft, CHECK_INTERVAL));
        } else {
            level.setBlock(pos, dome.getReplaced(), SILENT);
        }
    }

    /** Only possible in creative mode. */
    @Override
    public boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
        BlockState replaced = level.getBlockEntity(pos) instanceof DomeBlockEntity dome ? dome.getReplaced() : fluid.createLegacyBlock();
        return level.setBlock(pos, replaced, level.isClientSide ? Block.UPDATE_ALL_IMMEDIATE : Block.UPDATE_ALL);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DomeBlockEntity(pos, state);
    }
}
