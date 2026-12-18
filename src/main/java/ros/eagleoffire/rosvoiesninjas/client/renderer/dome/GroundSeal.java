package ros.eagleoffire.rosvoiesninjas.client.renderer.dome;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.dome.Dome;

/** The circle of glyphs that turns on the ground, under the middle of a dome. */
class GroundSeal {
    static final ResourceLocation TEXTURE = new ResourceLocation(ROSVoiesNinjas.MODID, "textures/barriere/dome_ground_seal.png");

    /** Just above the ground, so that they do not fight for the same pixels. */
    private static final double HEIGHT = 0.02;
    /** Radians per second. */
    private static final float TURN_SPEED = 0.35F;

    /** A square of one block, sent to the graphics card once and for all. */
    @Nullable
    private static VertexBuffer square;

    static void draw(DomeView view, PoseStack poseStack, Matrix4f projection) {
        if (square == null) square = createSquare();

        Vec3 place = view.middle().add(0, groundUnder(Minecraft.getInstance().level, view.dome()) + HEIGHT - view.dome().middle().y, 0);
        float size = Math.min(3.2F, 1 + 0.3F * view.radius());
        float pulse = 0.8F + 0.2F * Mth.sin(view.time() * 2.5F);

        poseStack.pushPose();
        poseStack.translate(place.x, place.y, place.z);
        poseStack.mulPose(Axis.YP.rotation(view.time() * TURN_SPEED));
        poseStack.scale(size, 1, size);

        RenderSystem.setShaderTexture(0, TEXTURE);
        RenderSystem.setShaderColor(view.color().x, view.color().y, view.color().z,
                pulse * view.rise() * (1 - view.fade()) * (1 - fog((float) place.length())));
        RenderSystem.enableBlend();
        RenderSystem.blendFunc(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE);
        RenderSystem.enableDepthTest();
        RenderSystem.depthMask(Minecraft.useShaderTransparency());
        square.bind();
        square.drawWithShader(poseStack.last().pose(), projection, GameRenderer.getPositionTexShader());
        VertexBuffer.unbind();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
        RenderSystem.setShaderColor(1, 1, 1, 1);
        poseStack.popPose();
    }

    /** Top of the first block that can carry a player, from the middle of the dome. At worst, it is the wall of the dome. */
    private static double groundUnder(Level level, Dome dome) {
        BlockPos.MutableBlockPos pos = dome.center().mutable();
        for (int i = 0; i < dome.radius(); i++, pos.move(Direction.DOWN)) {
            BlockState state = level.getBlockState(pos);
            // A thin layer of snow carries nobody, but it hides the ground.
            VoxelShape shape = state.getBlock() instanceof SnowLayerBlock ? state.getShape(level, pos) : state.getCollisionShape(level, pos);
            if (!shape.isEmpty()) return pos.getY() + shape.max(Direction.Axis.Y);
        }
        return pos.getY() + 1;
    }

    /** The shader of the game for this square ignores the fog. The square is small enough to have the same fog everywhere. */
    private static float fog(float distance) {
        float start = RenderSystem.getShaderFogStart();
        return Mth.clamp((distance - start) / (RenderSystem.getShaderFogEnd() - start), 0, 1);
    }

    private static VertexBuffer createSquare() {
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        builder.vertex(-0.5, 0, -0.5).uv(0, 0).endVertex();
        builder.vertex(-0.5, 0, 0.5).uv(0, 1).endVertex();
        builder.vertex(0.5, 0, 0.5).uv(1, 1).endVertex();
        builder.vertex(0.5, 0, -0.5).uv(1, 0).endVertex();
        VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        buffer.bind();
        buffer.upload(builder.end());
        VertexBuffer.unbind();
        return buffer;
    }
}
