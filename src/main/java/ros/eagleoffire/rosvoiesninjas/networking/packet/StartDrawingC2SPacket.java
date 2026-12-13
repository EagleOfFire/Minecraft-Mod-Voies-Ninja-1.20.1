package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauDessinEntity;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

import java.util.function.Supplier;

/** The player starts to draw a seal on the block they look at. */
public class StartDrawingC2SPacket {
    private final SceauType type;
    private final SceauRank rank;

    public StartDrawingC2SPacket(SceauType type, SceauRank rank) {
        this.type = type;
        this.rank = rank;
    }

    public StartDrawingC2SPacket(FriendlyByteBuf buf) {
        this.type = buf.readEnum(SceauType.class);
        this.rank = buf.readEnum(SceauRank.class);
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeEnum(type);
        buf.writeEnum(rank);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player != null) SceauDessinEntity.start(player, type, rank);
    }
}
