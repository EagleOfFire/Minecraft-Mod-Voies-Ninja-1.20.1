package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import org.joml.Vector3f;
import ros.eagleoffire.rosvoiesninjas.client.ClientDomes;

import java.util.function.Supplier;

/** Something hit a dome, in this direction from its center. */
public class DomeImpactS2CPacket {
    private final BlockPos center;
    private final int radius;
    private final Vector3f direction;

    public DomeImpactS2CPacket(BlockPos center, int radius, Vector3f direction) {
        this.center = center;
        this.radius = radius;
        this.direction = direction;
    }

    public DomeImpactS2CPacket(FriendlyByteBuf buf) {
        this.center = buf.readBlockPos();
        this.radius = buf.readVarInt();
        this.direction = buf.readVector3f();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeBlockPos(center);
        buf.writeVarInt(radius);
        buf.writeVector3f(direction);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientDomes.ripple(center, radius, direction));
    }
}
