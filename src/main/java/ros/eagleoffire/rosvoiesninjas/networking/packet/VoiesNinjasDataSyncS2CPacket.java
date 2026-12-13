package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.client.ClientVoiesNinjasData;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;

import java.util.function.Supplier;

/** Sends a player their own points, for the menus. */
public class VoiesNinjasDataSyncS2CPacket {
    private final PlayerVoiesNinjas voies;

    public VoiesNinjasDataSyncS2CPacket(PlayerVoiesNinjas voies) {
        this.voies = voies;
    }

    public VoiesNinjasDataSyncS2CPacket(FriendlyByteBuf buf) {
        this.voies = PlayerVoiesNinjas.read(buf);
    }

    public void toBytes(FriendlyByteBuf buf) {
        voies.write(buf);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ClientVoiesNinjasData.set(voies);
    }
}
