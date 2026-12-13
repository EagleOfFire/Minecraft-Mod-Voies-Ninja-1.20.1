package ros.eagleoffire.rosvoiesninjas.handler;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ros.eagleoffire.rosvoiesninjas.client.Keybindings;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.client.renderer.entity.SceauRenderer;
import ros.eagleoffire.rosvoiesninjas.entity.ModEntities;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

@Mod.EventBusSubscriber(modid = ROSVoiesNinjas.MODID, bus = Mod.EventBusSubscriber.Bus.MOD,value = Dist.CLIENT)
public class ClientModHandler {
    @SubscribeEvent
    public static void registerKeys(RegisterKeyMappingsEvent event){
        event.register(Keybindings.INSTANCE.OpenVoiesNinjasScreen);
        event.register(Keybindings.INSTANCE.OpenFuinjutsuScreen);
    }

    /** Without a renderer, an entity crashes the client as soon as it comes into view. */
    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        for (SceauType type : SceauType.values()) {
            for (SceauRank rank : SceauRank.values()) {
                event.registerEntityRenderer(ModEntities.sceau(type, rank), context -> new SceauRenderer(context, type, rank));
            }
        }
    }
}
