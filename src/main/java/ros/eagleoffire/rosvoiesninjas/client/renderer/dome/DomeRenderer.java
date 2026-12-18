package ros.eagleoffire.rosvoiesninjas.client.renderer.dome;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.event.RenderHighlightEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.block.ModBlocks;
import ros.eagleoffire.rosvoiesninjas.client.ClientDomes;
import ros.eagleoffire.rosvoiesninjas.config.ModClientConfigs;
import ros.eagleoffire.rosvoiesninjas.config.ModClientConfigs.DomeStyle;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Draws the domes as smooth spheres. Their blocks, which stop the players and the projectiles, are invisible in the air. */
@Mod.EventBusSubscriber(modid = ROSVoiesNinjas.MODID, value = Dist.CLIENT)
public class DomeRenderer {
    public static void registerShader(RegisterShadersEvent event) {
        DomeShader.register(event);
    }

    public static void setup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            TextureManager textures = Minecraft.getInstance().getTextureManager();
            textures.register(DomeEmblems.TEXTURE, new SmoothTexture(DomeEmblems.TEXTURE));
            textures.register(GroundSeal.TEXTURE, new SmoothTexture(GroundSeal.TEXTURE));
        });
    }

    /** The last stage of the world: everything that can be seen through a dome is already there, water and clouds included. */
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_WEATHER || ClientDomes.get().isEmpty() || ModClientConfigs.showsDomeBlocks()) return;

        boolean withShader = DomeShader.isAvailable() && ModClientConfigs.DOME_STYLE.get() == DomeStyle.AUTO && !ShaderPacks.inUse();
        for (DomeView view : visibleDomes(event)) {
            GroundSeal.draw(view, event.getPoseStack(), event.getProjectionMatrix());
            if (withShader) {
                DomeShader.draw(view, event.getPoseStack().last().pose(), event.getProjectionMatrix());
            } else {
                SimpleDome.draw(view, event.getPoseStack().last().pose());
            }
        }
    }

    /** From the farthest to the closest, so that each one covers those behind it. */
    private static List<DomeView> visibleDomes(RenderLevelStageEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        double now = minecraft.level.getGameTime() + (double) event.getPartialTick();
        int renderDistance = minecraft.options.getEffectiveRenderDistance() * 16;
        Vec3 camera = event.getCamera().getPosition();

        List<DomeView> views = new ArrayList<>();
        ClientDomes.get().forEach((dome, ripples) -> {
            if (now < dome.start() || now >= dome.end()
                    || dome.middle().distanceTo(camera) > renderDistance + dome.drawnRadius()
                    || !event.getFrustum().isVisible(new AABB(dome.center()).inflate(dome.radius()))) return;
            views.add(DomeView.of(dome, ripples, now, camera));
        });
        views.sort(Comparator.comparingDouble((DomeView view) -> view.middle().length()).reversed());
        return views;
    }

    /** Looking at a dome must not draw the outline of one of its invisible blocks. */
    @SubscribeEvent
    public static void onHighlight(RenderHighlightEvent.Block event) {
        BlockState target = Minecraft.getInstance().level.getBlockState(event.getTarget().getBlockPos());
        if (target.is(ModBlocks.DOME.get()) && target.getRenderShape() == RenderShape.INVISIBLE) event.setCanceled(true);
    }
}
