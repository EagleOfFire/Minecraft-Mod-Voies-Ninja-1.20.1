package ros.eagleoffire.rosvoiesninjas.client;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.client.renderer.dome.DomeSparks;
import ros.eagleoffire.rosvoiesninjas.dome.Dome;

import java.util.ArrayDeque;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The domes of the level where the local player is, according to the server, with their latest impacts. */
@Mod.EventBusSubscriber(modid = ROSVoiesNinjas.MODID, value = Dist.CLIENT)
public class ClientDomes {
    /** The shader has room for this many ripples on a dome. */
    public static final int MAX_RIPPLES = 4;

    /** An impact: its direction from the center of the dome, and its game time. */
    public record Ripple(Vector3f direction, long time) { }

    private static Map<Dome, Deque<Ripple>> domes = Map.of();

    public static void set(List<Dome> current) {
        Map<Dome, Deque<Ripple>> updated = new LinkedHashMap<>();
        for (Dome dome : current) updated.put(dome, ripplesAt(dome.center(), dome.radius()));
        domes = updated;
    }

    public static Map<Dome, Deque<Ripple>> get() {
        return Collections.unmodifiableMap(domes);
    }

    /** The oldest ripple leaves its place to the new one. */
    public static void ripple(BlockPos center, int radius, Vector3f direction) {
        domes.forEach((dome, ripples) -> {
            if (!dome.isAt(center, radius)) return;
            if (ripples.size() == MAX_RIPPLES) ripples.removeFirst();
            ripples.addLast(new Ripple(direction, Minecraft.getInstance().level.getGameTime()));
            DomeSparks.burst(dome, direction);
        });
    }

    private static Deque<Ripple> ripplesAt(BlockPos center, int radius) {
        for (Map.Entry<Dome, Deque<Ripple>> entry : domes.entrySet()) {
            if (entry.getKey().isAt(center, radius)) return entry.getValue();
        }
        return new ArrayDeque<>();
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        domes = Map.of();
    }
}
