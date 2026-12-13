package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauEffects;

import java.util.function.Supplier;

/** The player used the seal of their main hand with a left click: the game has no packet of its own for it. */
public class UseSceauC2SPacket {
    public UseSceauC2SPacket() {
    }

    public UseSceauC2SPacket(FriendlyByteBuf buf) {
    }

    public void toBytes(FriendlyByteBuf buf) {
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player != null) SceauEffects.useInHand(player, InteractionHand.MAIN_HAND);
    }
}
