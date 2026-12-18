package ros.eagleoffire.rosvoiesninjas.client.renderer.dome;

import com.mojang.math.Transformation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.ChunkRenderTypeSet;
import net.minecraftforge.client.model.BakedModelWrapper;
import net.minecraftforge.client.model.IQuadTransformer;
import net.minecraftforge.client.model.QuadTransformers;
import net.minecraftforge.client.model.data.ModelData;
import net.minecraftforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import ros.eagleoffire.rosvoiesninjas.block.DomeBlock;
import ros.eagleoffire.rosvoiesninjas.block.DomeBlockEntity;
import ros.eagleoffire.rosvoiesninjas.config.ModClientConfigs;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Gives each piece of a dome the look of the block that it replaced, so that the terrain does not change around the sphere.
 * The model that it wraps is the one of the pieces themselves, shown when the client config asks for the blocks.
 */
public class DomeModel extends BakedModelWrapper<BakedModel> {
    private static final ModelProperty<BlockState> REPLACED = new ModelProperty<>();
    /** Such as between two panes of glass, even if only one of them is a piece. */
    private static final ModelProperty<Set<Direction>> HIDDEN_SIDES = new ModelProperty<>();
    /** The game moves flowers and tall grass a little, so that they do not stand in rows. */
    private static final ModelProperty<Vec3> OFFSET = new ModelProperty<>();

    /** In radians. It moves the corners of a block by less than a hundredth of a pixel of its texture. */
    private static final float TILT = 1.0E-4F;
    private static final Vector3f DIAGONAL = new Vector3f(1, 1, 1).normalize();

    public DomeModel(BakedModel piece) {
        super(piece);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        if (ModClientConfigs.showsDomeBlocks() || !(level.getBlockEntity(pos) instanceof DomeBlockEntity piece)) return data;
        BlockState replaced = piece.getReplaced();
        Set<Direction> hidden = EnumSet.noneOf(Direction.class);
        for (Direction side : Direction.values()) {
            if (!Block.shouldRenderFace(replaced, level, pos, side, pos.relative(side))) hidden.add(side);
        }
        return ModelData.builder().with(REPLACED, replaced).with(OFFSET, replaced.getOffset(level, pos)).with(HIDDEN_SIDES, hidden).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random, ModelData data, @Nullable RenderType renderType) {
        BlockState replaced = data.get(REPLACED);
        if (replaced == null) return super.getQuads(state, side, random, data, renderType);
        if (side != null && data.get(HIDDEN_SIDES).contains(side)) return List.of();

        BakedModel model = modelOf(replaced);
        List<BakedQuad> quads = model.getQuads(replaced, side, random, ModelData.EMPTY, renderType);
        if (quads.isEmpty() || state.getValue(DomeBlock.LOOK) == DomeBlock.Look.SOLID) return quads;

        // The game shades the quads after their block, and a piece is a full block. Flowers have no shade, and the faces that
        // are not on a side of their block have the light of the inside: a tiny tilt is enough to have it.
        boolean shaded = renderType == null || model.useAmbientOcclusion(replaced, renderType);
        Matrix4f place = new Matrix4f().translation(data.get(OFFSET).toVector3f());
        if (side == null) place.rotate(TILT, DIAGONAL);
        IQuadTransformer transformer = QuadTransformers.applying(new Transformation(place));
        return quads.stream().map(quad -> {
            BakedQuad adapted = new BakedQuad(quad.getVertices().clone(), quad.getTintIndex(), quad.getDirection(), quad.getSprite(),
                    quad.isShade(), shaded && quad.hasAmbientOcclusion());
            transformer.processInPlace(adapted);
            return adapted;
        }).toList();
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        BlockState replaced = data.get(REPLACED);
        return replaced == null ? super.getRenderTypes(state, random, data) : modelOf(replaced).getRenderTypes(replaced, random, ModelData.EMPTY);
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        BlockState replaced = data.get(REPLACED);
        return replaced == null ? super.getParticleIcon(data) : modelOf(replaced).getParticleIcon(ModelData.EMPTY);
    }

    private static BakedModel modelOf(BlockState state) {
        return Minecraft.getInstance().getBlockRenderer().getBlockModel(state);
    }
}
