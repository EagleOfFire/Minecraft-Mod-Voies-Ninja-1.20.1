package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import org.jetbrains.annotations.Nullable;
import ros.eagleoffire.rosvoiesninjas.technique.Technique;
import ros.eagleoffire.rosvoiesninjas.technique.Techniques;

import java.util.function.Supplier;

/** The player uses a technique, or stops it. */
public class UseTechniqueC2SPacket {
    private static final int NOBODY = -1;

    private final Technique technique;
    /** Entity under the crosshair. */
    private final int aimedAt;

    public UseTechniqueC2SPacket(Technique technique, @Nullable Entity aimedAt) {
        this.technique = technique;
        this.aimedAt = aimedAt == null ? NOBODY : aimedAt.getId();
    }

    public UseTechniqueC2SPacket(FriendlyByteBuf buf) {
        this.technique = buf.readEnum(Technique.class);
        this.aimedAt = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeEnum(technique);
        buf.writeInt(aimedAt);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ServerPlayer player = supplier.get().getSender();
        if (player != null) Techniques.use(player, technique, player.level().getEntity(aimedAt));
    }
}
