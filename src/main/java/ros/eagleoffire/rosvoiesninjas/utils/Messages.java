package ros.eagleoffire.rosvoiesninjas.utils;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;

public class Messages {
    /** Shows message.rosvoiesninjas.{@code key} above the hotbar. */
    public static void say(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable("message." + ROSVoiesNinjas.MODID + "." + key, args), true);
    }
}
