package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.client.ClientHooks;

import java.util.function.Supplier;

/** Opens the drawing screen of a seal. */
public class OpenDrawingS2CPacket {
    private final int sceauId;

    public OpenDrawingS2CPacket(int sceauId) {
        this.sceauId = sceauId;
    }

    public OpenDrawingS2CPacket(FriendlyByteBuf buf) {
        this.sceauId = buf.readVarInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeVarInt(sceauId);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHooks.openDrawing(sceauId));
    }
}
