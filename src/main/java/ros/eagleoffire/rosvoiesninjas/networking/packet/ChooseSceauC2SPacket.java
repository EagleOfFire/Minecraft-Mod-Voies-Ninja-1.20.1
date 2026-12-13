package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRules;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjasProvider;

import java.util.function.Supplier;

/** The player chooses, for good, a type of seal they will be able to create. */
public class ChooseSceauC2SPacket {
    private final SceauType type;

    public ChooseSceauC2SPacket(SceauType type) {
        this.type = type;
    }

    public ChooseSceauC2SPacket(FriendlyByteBuf buf) {
        this.type = buf.readEnum(SceauType.class);
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeEnum(type);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player == null) return;

        player.getCapability(PlayerVoiesNinjasProvider.PLAYER_VOIES_NINJAS).ifPresent(voies -> {
            if (SceauRules.choicesLeft(voies) > 0 && !SceauRules.creatableTypes(voies).contains(type)) {
                voies.chooseSceau(type);
            }
            ModMessages.sendToPlayer(new VoiesNinjasDataSyncS2CPacket(voies), player);
        });
    }
}
