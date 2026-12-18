package ros.eagleoffire.rosvoiesninjas.client.renderer.dome;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * Draws a dome with the render types of the game only, so that shader packs know what to do with it: a veil, brighter at
 * its edge, and the emblems on flat squares. The numbers are those of the shader.
 */
class SimpleDome {
    private static final RenderType VEIL = RenderType.entityTranslucentEmissive(new ResourceLocation("textures/misc/white.png"), false);
    private static final RenderType EMBLEMS = RenderType.entityTranslucentEmissive(DomeEmblems.TEXTURE, false);

    private static final Icosphere SPHERE = Icosphere.create(3);
    private static final Vector3f PALE = new Vector3f(0.85F, 0.93F, 1);
    private static final Vector3f WHITE = new Vector3f(0.9F, 0.96F, 1);

    private final DomeView view;
    private final Matrix4f worldToCamera;
    /** The color of the rank, made paler. */
    private final Vector3f tint;
    /** The game lights these render types from above: everything says that it faces up, to be fully lit. */
    private final Vector3f normal;

    /** A point of the dome, as the camera sees it. */
    private record Corner(float x, float y, float z, float red, float green, float blue, float alpha) { }

    private SimpleDome(DomeView view, Matrix4f worldToCamera) {
        this.view = view;
        this.worldToCamera = worldToCamera;
        this.tint = new Vector3f(view.color()).lerp(PALE, 0.35F);
        this.normal = worldToCamera.transformDirection(new Vector3f(0, 1, 0));
    }

    static void draw(DomeView view, Matrix4f worldToCamera) {
        Minecraft minecraft = Minecraft.getInstance();
        // "Fabulous" graphics draw this stage on a layer that needs a depth, which these render types do not write.
        if (Minecraft.useShaderTransparency()) minecraft.getMainRenderTarget().bindWrite(false);
        // The corners are turned with the camera here, and not by the game: Oculus draws them later, when the game no longer does it.
        PoseStack modelView = RenderSystem.getModelViewStack();
        modelView.pushPose();
        modelView.setIdentity();
        RenderSystem.applyModelViewMatrix();

        SimpleDome dome = new SimpleDome(view, worldToCamera);
        MultiBufferSource.BufferSource buffers = minecraft.renderBuffers().bufferSource();
        dome.addVeil(buffers.getBuffer(VEIL));
        buffers.endBatch(VEIL);
        dome.addEmblems(buffers.getBuffer(EMBLEMS));
        buffers.endBatch(EMBLEMS);

        modelView.popPose();
        RenderSystem.applyModelViewMatrix();
        if (Minecraft.useShaderTransparency()) minecraft.levelRenderer.getWeatherTarget().bindWrite(false);
    }

    private void addVeil(VertexConsumer consumer) {
        Corner[] corners = SPHERE.corners().stream().map(this::veilCorner).toArray(Corner[]::new);
        Vector3f camera = view.middle().toVector3f().div(-view.drawnRadius());
        int[] triangles = SPHERE.triangles();
        for (int i = 0; i < triangles.length; i += 3) {
            float light = SPHERE.isTurnedTo(i, camera) ? 1 : view.farSide();
            // These render types only know squares: one corner of each triangle is there twice.
            for (int j = 0; j < 4; j++) add(consumer, corners[triangles[i + Math.min(j, 2)]], light, 0.5F, 0.5F);
        }
    }

    private Corner veilCorner(Vector3f direction) {
        Vector3f position = position(direction);
        float facing = 1 - Math.abs(direction.dot(position)) / position.length();
        float edge = facing * facing * Mth.sqrt(facing) * view.edge();
        float ripple = ripples(direction);
        Vector3f color = new Vector3f(tint).mul(0.75F + edge * 0.5F).fma(ripple * 0.3F, WHITE);
        return corner(position, color, (0.1F + edge * 0.55F + ripple) * visibility(direction));
    }

    private void addEmblems(VertexConsumer consumer) {
        int count = DomeEmblems.count(view.radius());
        float half = DomeEmblems.size(count) * view.drawnRadius() / 2;
        Vector3f color = new Vector3f(tint).lerp(WHITE, 0.5F);
        for (int i = 0; i < count; i++) {
            Vector3f direction = DomeEmblems.direction(i, count);
            Vector3f center = position(direction);
            Vector3f right = new Vector3f(0, 1, 0).cross(direction).normalize(half);
            Vector3f down = new Vector3f(right).cross(direction);
            boolean near = direction.dot(center) < 0;
            float light = near ? 1 : view.farSide();
            for (int j = 0; j < 4; j++) {
                int u = j / 2, v = (j + 1) / 2 % 2;
                Vector3f position = new Vector3f(center).fma(2 * u - 1, right).fma(2 * v - 1, down);
                // Turned over on the far side, so that it can be read from there too.
                add(consumer, corner(position, color, 0.6F * visibility(direction)), light, near ? u : 1 - u, v);
            }
        }
    }

    private Vector3f position(Vector3f direction) {
        return view.middle().toVector3f().fma(view.drawnRadius(), direction);
    }

    private Corner corner(Vector3f position, Vector3f color, float alpha) {
        worldToCamera.transformPosition(position);
        return new Corner(position.x, position.y, position.z, Math.min(color.x, 1), Math.min(color.y, 1), Math.min(color.z, 1), Math.min(alpha, 0.95F));
    }

    private void add(VertexConsumer consumer, Corner corner, float light, float u, float v) {
        consumer.vertex(corner.x, corner.y, corner.z, corner.red, corner.green, corner.blue, corner.alpha * light, u, v,
                OverlayTexture.NO_OVERLAY, LightTexture.FULL_BRIGHT, normal.x, normal.y, normal.z);
    }

    /** The dome comes out of the ground from the bottom to the top, and disappears everywhere at once. */
    private float visibility(Vector3f direction) {
        float height = direction.y * 0.5F + 0.5F;
        float risen = view.rise() < 1 ? Mth.clamp((view.rise() - height) * 10, 0, 1) : 1;
        return risen * (1 - view.fade());
    }

    private float ripples(Vector3f direction) {
        float total = 0;
        for (Vector4f ripple : view.ripples()) {
            float age = view.time() - ripple.w;
            if (age < 0 || age > 1.6F) continue;
            float angle = (float) Math.acos(Mth.clamp(direction.x * ripple.x + direction.y * ripple.y + direction.z * ripple.z, -1, 1));
            double gap = Math.min(Math.abs(angle - age * 1.6F) / 0.18F, 1);
            total += (float) (1 - Mth.smoothstep(gap)) * (1 - age / 1.6F) * 1.6F;
        }
        return total;
    }
}
