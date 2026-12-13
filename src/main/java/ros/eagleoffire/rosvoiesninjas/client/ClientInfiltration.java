package ros.eagleoffire.rosvoiesninjas.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Players that an infiltration technique hides, according to the server. The invisibility effect of the game already hides
 * their body and their shadow, but it would leave their armor and what they hold.
 */
@Mod.EventBusSubscriber(modid = ROSVoiesNinjas.MODID, value = Dist.CLIENT)
public class ClientInfiltration {
    private static final Set<UUID> HIDDEN = new HashSet<>();

    public static void setHidden(UUID player, boolean hidden) {
        if (hidden) {
            HIDDEN.add(player);
        } else {
            HIDDEN.remove(player);
        }
    }

    /** The local player still sees themselves, as with the effect of the game. Spectators see everybody. */
    private static boolean isHidden(Player player) {
        LocalPlayer viewer = Minecraft.getInstance().player;
        return HIDDEN.contains(player.getUUID()) && player != viewer && viewer != null && !viewer.isSpectator();
    }

    /** Somebody that the local player senses is drawn, so that their outline shows. */
    @SubscribeEvent
    public static void onRenderPlayer(RenderPlayerEvent.Pre event) {
        if (isHidden(event.getEntity()) && !ClientSensoriel.isSensed(event.getEntity())) event.setCanceled(true);
    }

    /** Each client raises dust behind the players it sees running: not behind those it does not see. */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.side.isClient() && event.phase == TickEvent.Phase.START && event.player.isSprinting() && isHidden(event.player)) {
            event.player.setSprinting(false);
        }
    }

    @SubscribeEvent
    public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
        HIDDEN.clear();
    }
}
