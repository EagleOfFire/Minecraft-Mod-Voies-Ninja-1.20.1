package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauDessinEntity;

import java.util.function.Supplier;

/** The player closed the drawing screen. */
public class StopDrawingC2SPacket {
    private final int sceauId;

    public StopDrawingC2SPacket(int sceauId) {
        this.sceauId = sceauId;
    }

    public StopDrawingC2SPacket(FriendlyByteBuf buf) {
        this.sceauId = buf.readVarInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeVarInt(sceauId);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player != null && player.level().getEntity(sceauId) instanceof SceauDessinEntity sceau) {
            sceau.leave(player);
        }
    }
}
