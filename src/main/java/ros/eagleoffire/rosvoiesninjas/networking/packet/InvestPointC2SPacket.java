package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.utils.Messages;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjasProvider;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

import java.util.function.Supplier;

/** Asks the server to invest one of the player's available points in a path. */
public class InvestPointC2SPacket {
    private final VoieNinja voie;

    public InvestPointC2SPacket(VoieNinja voie) {
        this.voie = voie;
    }

    public InvestPointC2SPacket(FriendlyByteBuf buf) {
        this.voie = buf.readEnum(VoieNinja.class);
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeEnum(voie);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player == null) return;

        player.getCapability(PlayerVoiesNinjasProvider.PLAYER_VOIES_NINJAS).ifPresent(voies -> {
            voies.invest(voie);
            if (voies.getSensorielData().nextChoice(voies.getLevel(VoieNinja.SENSORIEL)) > 0) Messages.say(player, "technique_to_choose");
            ModMessages.sync(player);
        });
    }
}
