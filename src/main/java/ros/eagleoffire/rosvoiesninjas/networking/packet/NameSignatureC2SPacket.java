package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.utils.Messages;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

import java.util.function.Supplier;

/** The player names somebody they detected. An empty name forgets the previous one. */
public class NameSignatureC2SPacket {
    public static final int MAX_LENGTH = 32;

    private final int signature;
    private final String name;

    public NameSignatureC2SPacket(int signature, String name) {
        this.signature = signature;
        this.name = name;
    }

    public NameSignatureC2SPacket(FriendlyByteBuf buf) {
        this.signature = buf.readInt();
        this.name = buf.readUtf(MAX_LENGTH);
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(signature);
        buf.writeUtf(name, MAX_LENGTH);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player == null) return;

        PlayerVoiesNinjas voies = PlayerVoiesNinjas.of(player);
        if (voies.getLevel(VoieNinja.SENSORIEL) >= ModCommonConfigs.SENSORIEL.namingLevel.get() && voies.getSensoriel().hasSeen(signature)) {
            voies.getSensorielData().setName(signature, name);
            Messages.say(player, name.isBlank() ? "signature_forgotten" : "signature_named", name.strip());
        }
    }
}
