package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.items.SceauItem;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

import java.util.function.Supplier;

/** Sets the timer of the explosive seal held by the player. */
public class SetTimerC2SPacket {
    private final int seconds;

    public SetTimerC2SPacket(int seconds) {
        this.seconds = seconds;
    }

    public SetTimerC2SPacket(FriendlyByteBuf buf) {
        this.seconds = buf.readVarInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeVarInt(seconds);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player == null) return;

        ItemStack stack = player.getMainHandItem();
        if (stack.getItem() instanceof SceauItem sceau && sceau.getType() == SceauType.EXPLOSIF) {
            SceauItem.setTimer(stack, Mth.clamp(seconds, 0, ModCommonConfigs.EXPLOSIF_MAX_TIMER.get()));
        }
    }
}
