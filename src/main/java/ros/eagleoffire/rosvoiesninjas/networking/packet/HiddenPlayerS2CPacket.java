package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.client.ClientInfiltration;

import java.util.UUID;
import java.util.function.Supplier;

/** Tells those who could see a player that an infiltration technique hides them, or not anymore. */
public class HiddenPlayerS2CPacket {
    private final UUID player;
    private final boolean hidden;

    public HiddenPlayerS2CPacket(UUID player, boolean hidden) {
        this.player = player;
        this.hidden = hidden;
    }

    public HiddenPlayerS2CPacket(FriendlyByteBuf buf) {
        this.player = buf.readUUID();
        this.hidden = buf.readBoolean();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeUUID(player);
        buf.writeBoolean(hidden);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientInfiltration.setHidden(player, hidden));
    }
}
