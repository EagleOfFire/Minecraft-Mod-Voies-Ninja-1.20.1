package ros.eagleoffire.rosvoiesninjas.client.renderer.entity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.entity.custom.AbstractSceauEntity;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

import java.util.function.Function;

/** Draws a placed seal. The textures are laid out for the cloth of the vanilla banner, so its model is reused. */
public class SceauRenderer<T extends AbstractSceauEntity> extends EntityRenderer<T> {
    private static final float SCALE = 0.2F;

    private final Function<T, ResourceLocation> texture;
    private final ModelPart cloth;

    public SceauRenderer(EntityRendererProvider.Context context, Function<T, ResourceLocation> texture) {
        super(context);
        this.texture = texture;
        this.cloth = context.bakeLayer(ModelLayers.BANNER).getChild("flag");
    }

    /** Texture of a seal at this level, from 0 (blank) to 5. The barrier and the mine use those of the V1 seals they come from. */
    public static ResourceLocation texture(SceauType type, int level) {
        String name = "sceau_" + switch (type) {
            case BARRIERE -> "scellement";
            case MINE_CHAKRA -> "chakra_autrui";
            default -> type.getId();
        };
        return new ResourceLocation(ROSVoiesNinjas.MODID,
                "textures/entity/" + name.replace("_", "") + "/" + name + "_entity_niv" + level + ".png");
    }

    @Override
    public void render(T sceau, float yaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        super.render(sceau, yaw, partialTicks, poseStack, buffer, packedLight);
        poseStack.pushPose();
        poseStack.mulPose(Axis.XP.rotationDegrees(sceau.getXRot()));
        poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - sceau.getYRot()));
        poseStack.scale(SCALE, SCALE, SCALE);
        // The cloth is 2.5 blocks high and starts at the origin: center it on the hitbox, close to the block.
        poseStack.translate(0.0F, -1.25F, 0.15F);
        VertexConsumer consumer = buffer.getBuffer(RenderType.entityCutoutNoCull(this.getTextureLocation(sceau)));
        this.cloth.render(poseStack, consumer, packedLight, OverlayTexture.NO_OVERLAY);
        poseStack.popPose();
    }

    @Override
    public ResourceLocation getTextureLocation(T sceau) {
        return this.texture.apply(sceau);
    }
}
