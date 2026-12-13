package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.client.ClientSensoriel;

import java.util.List;
import java.util.function.Supplier;

/** Highlights people for a sensory player, for some time. Their position is sent too: they can be too far for the client to know them. */
public class SensedPlayersS2CPacket {
    public record Presence(int entityId, Vec3 position) { }

    private final List<Presence> presences;
    private final int ticks;
    private final boolean withDistance;

    public SensedPlayersS2CPacket(List<ServerPlayer> people, int ticks, boolean withDistance) {
        this.presences = people.stream().map(player -> new Presence(player.getId(), player.position())).toList();
        this.ticks = ticks;
        this.withDistance = withDistance;
    }

    public SensedPlayersS2CPacket(FriendlyByteBuf buf) {
        this.presences = buf.readList(b -> new Presence(b.readVarInt(), new Vec3(b.readDouble(), b.readDouble(), b.readDouble())));
        this.ticks = buf.readVarInt();
        this.withDistance = buf.readBoolean();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeCollection(presences, (b, presence) -> {
            b.writeVarInt(presence.entityId());
            b.writeDouble(presence.position().x);
            b.writeDouble(presence.position().y);
            b.writeDouble(presence.position().z);
        });
        buf.writeVarInt(ticks);
        buf.writeBoolean(withDistance);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientSensoriel.show(presences, ticks, withDistance));
    }
}
