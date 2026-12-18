package ros.eagleoffire.rosvoiesninjas.client.renderer.dome;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.event.RegisterShadersEvent;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;
import org.slf4j.Logger;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.client.ClientDomes;

import java.io.IOException;

/** Draws a dome with the shader of the mod, in assets/rosvoiesninjas/shaders/core. */
class DomeShader {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Vector4f NO_RIPPLE = new Vector4f(0, 1, 0, -99);

    @Nullable
    private static ShaderInstance shader;
    /** A sphere of radius 1, sent to the graphics card once and for all. */
    @Nullable
    private static VertexBuffer sphere;

    static void register(RegisterShadersEvent event) {
        shader = null;
        try {
            event.registerShader(new ShaderInstance(event.getResourceProvider(), new ResourceLocation(ROSVoiesNinjas.MODID, "dome_barriere"),
                    DefaultVertexFormat.POSITION), loaded -> shader = loaded);
        } catch (IOException e) {
            LOGGER.error("The shader of the domes does not work on this computer: they are drawn without it", e);
        }
    }

    static boolean isAvailable() {
        return shader != null;
    }

    static void draw(DomeView view, Matrix4f worldToCamera, Matrix4f projection) {
        if (sphere == null) sphere = createSphere();

        int emblems = DomeEmblems.count(view.radius());
        Vec3 camera = view.middle().reverse();
        shader.safeGetUniform("CameraPos").set((float) camera.x, (float) camera.y, (float) camera.z);
        shader.safeGetUniform("Radius").set(view.drawnRadius());
        shader.safeGetUniform("Time").set(view.time());
        shader.safeGetUniform("Rise").set(view.rise());
        shader.safeGetUniform("Fade").set(view.fade());
        shader.safeGetUniform("FarSide").set(view.farSide());
        shader.safeGetUniform("EdgeStrength").set(view.edge());
        shader.safeGetUniform("Color").set(view.color());
        shader.safeGetUniform("EmblemCount").set(emblems);
        shader.safeGetUniform("EmblemSize").set(DomeEmblems.size(emblems));
        for (int i = 0; i < ClientDomes.MAX_RIPPLES; i++) {
            shader.safeGetUniform("Ripple" + i).set(i < view.ripples().size() ? view.ripples().get(i) : NO_RIPPLE);
        }

        RenderSystem.setShaderTexture(0, DomeEmblems.TEXTURE);
        // A shader sets the blending when it follows an opaque one: it does it here, before the one that is wanted.
        shader.apply();
        shader.clear();
        RenderSystem.enableBlend();
        // The shader multiplies its colors by their opacity itself, so that it can also add light to what is behind.
        RenderSystem.blendFunc(GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA);
        RenderSystem.enableDepthTest();
        // "Fabulous" graphics draw this stage on a layer of its own, then use its depth to place it in the world.
        RenderSystem.depthMask(Minecraft.useShaderTransparency());
        RenderSystem.enableCull();
        sphere.bind();
        // The far side comes first, because it is seen through the near one. From the inside, there is only a far side.
        GL11.glCullFace(GL11.GL_FRONT);
        sphere.drawWithShader(worldToCamera, projection, shader);
        GL11.glCullFace(GL11.GL_BACK);
        sphere.drawWithShader(worldToCamera, projection, shader);
        VertexBuffer.unbind();
        RenderSystem.depthMask(true);
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableBlend();
    }

    private static VertexBuffer createSphere() {
        Icosphere icosphere = Icosphere.create(4);
        BufferBuilder builder = Tesselator.getInstance().getBuilder();
        builder.begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION);
        for (int corner : icosphere.triangles()) {
            Vector3f direction = icosphere.corners().get(corner);
            builder.vertex(direction.x, direction.y, direction.z).endVertex();
        }
        VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        buffer.bind();
        buffer.upload(builder.end());
        VertexBuffer.unbind();
        return buffer;
    }
}
