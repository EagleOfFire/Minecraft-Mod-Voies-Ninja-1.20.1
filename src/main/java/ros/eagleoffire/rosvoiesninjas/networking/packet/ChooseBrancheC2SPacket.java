package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.sensoriel.Branche;
import ros.eagleoffire.rosvoiesninjas.sensoriel.SensorielData;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

import java.util.function.Supplier;

/** The player takes, for good, the sensory technique of one of the two branches. */
public class ChooseBrancheC2SPacket {
    private final int level;
    private final Branche branche;

    public ChooseBrancheC2SPacket(int level, Branche branche) {
        this.level = level;
        this.branche = branche;
    }

    public ChooseBrancheC2SPacket(FriendlyByteBuf buf) {
        this.level = buf.readVarInt();
        this.branche = buf.readEnum(Branche.class);
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeVarInt(level);
        buf.writeEnum(branche);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player == null) return;

        PlayerVoiesNinjas voies = PlayerVoiesNinjas.of(player);
        SensorielData data = voies.getSensorielData();
        if (level > 0 && data.nextChoice(voies.getLevel(VoieNinja.SENSORIEL)) == level) data.choose(level, branche);
        ModMessages.sync(player);
    }
}
