package ros.eagleoffire.rosvoiesninjas.handler;

import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import ros.eagleoffire.rosvoiesninjas.client.Keybindings;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.block.DomeBlockEntity;
import ros.eagleoffire.rosvoiesninjas.block.ModBlocks;
import ros.eagleoffire.rosvoiesninjas.client.renderer.dome.DomeModel;
import ros.eagleoffire.rosvoiesninjas.client.renderer.dome.DomeRenderer;
import ros.eagleoffire.rosvoiesninjas.client.renderer.entity.SceauRenderer;
import ros.eagleoffire.rosvoiesninjas.config.ModClientConfigs;
import ros.eagleoffire.rosvoiesninjas.entity.ModEntities;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

@Mod.EventBusSubscriber(modid = ROSVoiesNinjas.MODID, bus = Mod.EventBusSubscriber.Bus.MOD,value = Dist.CLIENT)
public class ClientModHandler {
    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event){
        event.register(Keybindings.INSTANCE.OpenVoiesNinjasScreen);
        event.register(Keybindings.INSTANCE.OpenFuinjutsuScreen);
        event.register(Keybindings.INSTANCE.OpenTechniquesScreen);
        Keybindings.INSTANCE.Techniques.values().forEach(event::register);
    }

    @SubscribeEvent
    public static void setup(FMLClientSetupEvent event) {
        DomeRenderer.setup(event);
    }

    @SubscribeEvent
    public static void registerShaders(RegisterShadersEvent event) {
        DomeRenderer.registerShader(event);
    }

    @SubscribeEvent
    public static void wrapDomeModels(ModelEvent.ModifyBakingResult event) {
        for (BlockState state : ModBlocks.DOME.get().getStateDefinition().getPossibleStates()) {
            event.getModels().computeIfPresent(BlockModelShaper.stateToModelLocation(state), (location, model) -> new DomeModel(model));
        }
    }

    /** A piece of dome that keeps the look of grass or leaves also keeps their color, which depends on the biome. */
    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, level, pos, tintIndex) -> level != null && pos != null && level.getBlockEntity(pos) instanceof DomeBlockEntity piece
                ? event.getBlockColors().getColor(piece.getReplaced(), level, pos, tintIndex) : -1, ModBlocks.DOME.get());
    }

    /** F3 + T reads the client config again too. The game then draws all the blocks again, those of the domes included. */
    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) resources -> ModClientConfigs.reload());
    }

    /** Without a renderer, an entity crashes the client as soon as it comes into view. */
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (SceauType type : SceauType.values()) {
            for (SceauRank rank : SceauRank.values()) {
                event.registerEntityRenderer(ModEntities.sceau(type, rank),
                        context -> new SceauRenderer<>(context, sceau -> SceauRenderer.texture(type, rank.getLevel())));
            }
        }
        // A seal being drawn goes from the blank texture, level 0, to the one of its rank.
        event.registerEntityRenderer(ModEntities.SCEAU_DESSIN.get(), context -> new SceauRenderer<>(context, sceau ->
                SceauRenderer.texture(sceau.getSceauType(), (int) (sceau.getProgress() * (sceau.getRank().getLevel() + 1)))));
        event.registerEntityRenderer(ModEntities.NUAGE_FUMIGENE.get(), NoopRenderer::new);
        event.registerEntityRenderer(ModEntities.MARQUE.get(), NoopRenderer::new);
    }
}
