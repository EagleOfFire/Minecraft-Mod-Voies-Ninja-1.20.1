package ros.eagleoffire.rosvoiesninjas.magicspells;

import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;

import java.lang.reflect.Method;

/**
 * Casting a MagicSpells spell reveals a hidden player. The Magic Bridge mod tells when it happens: it is optional, so its
 * event is found by name.
 */
public class SpellCastListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String BRIDGE = "rosmagicspellbridge";
    private static final String EVENT = "ros.eagleoffire.magicbridge.api.event.SpellCastForgeEvent";

    @SuppressWarnings("unchecked")
    public static void register() {
        if (!ModList.get().isLoaded(BRIDGE)) return;
        try {
            Class<PlayerEvent> event = (Class<PlayerEvent>) Class.forName(EVENT);
            Method state = event.getMethod("getState");
            Method spell = event.getMethod("getSpell");
            Method helper = spell.getReturnType().getMethod("helper");
            MinecraftForge.EVENT_BUS.addListener(EventPriority.NORMAL, false, event, cast -> {
                try {
                    // Failed casts count for nothing, nor do the spells that another spell casts.
                    boolean succeeded = state.invoke(cast).toString().equals("NORMAL");
                    if (succeeded && !(boolean) helper.invoke(spell.invoke(cast)) && cast.getEntity() instanceof ServerPlayer player) {
                        PlayerVoiesNinjas.of(player).getInfiltration().onSpell(player);
                    }
                } catch (ReflectiveOperationException e) {
                    throw new IllegalStateException(e);
                }
            });
        } catch (ReflectiveOperationException | ClassCastException e) {
            LOGGER.error("This version of Magic Bridge is not supported: casting a spell will not reveal hidden players", e);
        }
    }
}
