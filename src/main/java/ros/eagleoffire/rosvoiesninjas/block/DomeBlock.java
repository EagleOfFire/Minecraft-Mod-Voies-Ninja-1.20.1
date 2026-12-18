package ros.eagleoffire.rosvoiesninjas.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import ros.eagleoffire.rosvoiesninjas.config.ModClientConfigs;
import ros.eagleoffire.rosvoiesninjas.dome.Dome;
import ros.eagleoffire.rosvoiesninjas.dome.DomeShell;
import ros.eagleoffire.rosvoiesninjas.dome.Domes;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;

import java.util.Locale;

/**
 * A piece of the dome of a barrier seal: unbreakable and temporary. It is invisible in the air and in the water, and keeps
 * the look of the terrain elsewhere. At the end, it puts back what it replaced, even after a restart of the server.
 */
public class DomeBlock extends HalfTransparentBlock implements EntityBlock {
    /** What is seen in the place of a piece. */
    public enum Look implements StringRepresentable {
        /** Nothing: there was only air, or water. */
        NONE,
        /** The replaced block, which lets the light through: leaves, glass, flowers, stairs... */
        PARTIAL,
        /** The replaced block, which stops the light: grass, stone, planks... */
        SOLID;

        @Override
        public String getSerializedName() {
            return name().toLowerCase(Locale.ROOT);
        }
    }

    public static final EnumProperty<Look> LOOK = EnumProperty.create("look", Look.class);
    private static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    private static final IntegerProperty LIGHT = BlockStateProperties.LEVEL;
    /** The light of a piece that shows nothing. The others keep the light of what they replaced. */
    private static final int GLOW = 5;

    /** Changes the block without any effect on its neighbours, so that plants and water around the dome do not move. */
    private static final int SILENT = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    /**
     * Ticks between two checks of the end. A scheduled tick is saved with the time that was left when the chunk was saved: a
     * single one at the end would come too late after a restart, or after a while without anybody around.
     */
    private static final int CHECK_INTERVAL = 20;

    public DomeBlock() {
        super(BlockBehaviour.Properties.of()
                .strength(-1.0F, 3600000.0F).noLootTable().noOcclusion().lightLevel(state -> state.getValue(LIGHT))
                .sound(SoundType.GLASS).pushReaction(PushReaction.BLOCK)
                .isValidSpawn((state, level, pos, type) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> state.getValue(LOOK) == Look.SOLID));
        this.registerDefaultState(this.defaultBlockState().setValue(LOOK, Look.NONE).setValue(WATERLOGGED, false).setValue(LIGHT, GLOW));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LOOK, WATERLOGGED, LIGHT);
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
                level.setBlock(pos, inPlaceOf(replaced, level, pos), SILENT);
                level.scheduleTick(pos, ModBlocks.DOME.get(), Math.min(ticks, CHECK_INTERVAL));
                if (level.getBlockEntity(pos) instanceof DomeBlockEntity dome) dome.setReplaced(replaced);
            }
            if (level.getBlockEntity(pos) instanceof DomeBlockEntity dome) dome.lastUntil(end);
        }
        Domes.add(level, new Dome(center.immutable(), radius, rank, start, end));
    }

    private static BlockState inPlaceOf(BlockState replaced, ServerLevel level, BlockPos pos) {
        Look look = replaced.getRenderShape() != RenderShape.MODEL ? Look.NONE
                : replaced.isSolidRender(level, pos) ? Look.SOLID : Look.PARTIAL;
        return ModBlocks.DOME.get().defaultBlockState().setValue(LOOK, look)
                .setValue(WATERLOGGED, replaced.getFluidState().isSourceOfType(Fluids.WATER))
                .setValue(LIGHT, look == Look.NONE ? GLOW : replaced.getLightEmission(level, pos));
    }

    /** A client knows by itself what it was showing there. The server only tells those who load the chunk afterwards. */
    @Override
    public void onBlockStateChange(LevelReader level, BlockPos pos, BlockState oldState, BlockState newState) {
        if (level.isClientSide() && !oldState.is(this) && level.getBlockEntity(pos) instanceof DomeBlockEntity piece) piece.setReplaced(oldState);
    }

    /** Each client draws a smooth sphere in the air, and only shows the pieces there if its config asks for them. */
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return state.getValue(LOOK) == Look.NONE && !ModClientConfigs.showsDomeBlocks() ? RenderShape.INVISIBLE : RenderShape.MODEL;
    }

    /** There is nothing to draw between two pieces that are shown as they are. Otherwise, see {@link #hidesNeighborFace}. */
    @Override
    public boolean skipRendering(BlockState state, BlockState neighbour, Direction side) {
        return ModClientConfigs.showsDomeBlocks() && super.skipRendering(state, neighbour, side);
    }

    /** A piece hides the sides of its neighbours as the block that it replaced did. */
    @Override
    public boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighbour, Direction side) {
        return !ModClientConfigs.showsDomeBlocks() && level.getBlockEntity(pos) instanceof DomeBlockEntity piece
                && (state.getValue(LOOK) == Look.SOLID || neighbour.skipRendering(piece.getReplaced(), side.getOpposite()));
    }

    /** What stopped the light still does. Elsewhere the daylight goes through, as for the barrier block of the game. */
    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(LOOK) == Look.SOLID ? level.getMaxLightLevel() : 0;
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(LOOK) != Look.SOLID;
    }

    /** The corners around a piece are as dark as around the block that it replaced. */
    @Override
    public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof DomeBlockEntity piece ? piece.getReplaced().getShadeBrightness(level, pos) : 1.0F;
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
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
