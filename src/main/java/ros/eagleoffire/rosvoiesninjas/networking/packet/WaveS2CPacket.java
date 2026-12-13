package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.client.ClientSensoriel;

import java.util.function.Supplier;

/** Draws a circle that grows on the ground, by one block per tick. */
public class WaveS2CPacket {
    private final Vec3 center;
    private final int radius;

    public WaveS2CPacket(Vec3 center, int radius) {
        this.center = center;
        this.radius = radius;
    }

    public WaveS2CPacket(FriendlyByteBuf buf) {
        this.center = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
        this.radius = buf.readVarInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeDouble(center.x);
        buf.writeDouble(center.y);
        buf.writeDouble(center.z);
        buf.writeVarInt(radius);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientSensoriel.startWave(center, radius));
    }
}
