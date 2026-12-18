package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.client.ClientDomes;
import ros.eagleoffire.rosvoiesninjas.dome.Dome;

import java.util.List;
import java.util.function.Supplier;

/** All the domes of the level where the player is. It replaces the previous list. */
public class DomesS2CPacket {
    private final List<Dome> domes;

    public DomesS2CPacket(List<Dome> domes) {
        this.domes = domes;
    }

    public DomesS2CPacket(FriendlyByteBuf buf) {
        this.domes = buf.readList(entry -> Dome.load(entry.readNbt()));
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeCollection(domes, (entry, dome) -> entry.writeNbt(dome.save()));
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientDomes.set(domes));
    }
}
