package ros.eagleoffire.rosvoiesninjas.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.dome.Dome;

import java.util.List;

/** The domes of the level where the local player is, according to the server. */
@Mod.EventBusSubscriber(modid = ROSVoiesNinjas.MODID, value = Dist.CLIENT)
public class ClientDomes {
    private static List<Dome> domes = List.of();

    public static void set(List<Dome> current) {
        domes = current;
    }

    public static List<Dome> get() {
        return domes;
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        domes = List.of();
    }
}
