package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.client.ClientVoiesNinjasData;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRules;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.technique.Technique;
import ros.eagleoffire.rosvoiesninjas.technique.Techniques;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;

import java.util.EnumSet;
import java.util.Map;
import java.util.function.Supplier;

/** Sends a player what the menus need: their points, the seals they can create, their techniques, and some values of the config. */
public class VoiesNinjasDataSyncS2CPacket {
    private final PlayerVoiesNinjas voies;
    private final EnumSet<SceauType> creatableSceaux;
    private final int sceauChoicesLeft;
    private final int maxTimer;
    private final Map<Technique, Techniques.Status> techniques;

    public VoiesNinjasDataSyncS2CPacket(ServerPlayer player) {
        this.voies = PlayerVoiesNinjas.of(player);
        this.creatableSceaux = SceauRules.creatableTypes(voies);
        this.sceauChoicesLeft = SceauRules.choicesLeft(voies);
        this.maxTimer = ModCommonConfigs.EXPLOSIF_MAX_TIMER.get();
        this.techniques = Techniques.statuses(player, voies);
    }

    public VoiesNinjasDataSyncS2CPacket(FriendlyByteBuf buf) {
        this.voies = PlayerVoiesNinjas.read(buf);
        this.creatableSceaux = buf.readEnumSet(SceauType.class);
        this.sceauChoicesLeft = buf.readVarInt();
        this.maxTimer = buf.readVarInt();
        this.techniques = buf.readMap(b -> b.readEnum(Technique.class),
                b -> new Techniques.Status(b.readVarInt(), b.readVarLong(), b.readBoolean()));
    }

    public void toBytes(FriendlyByteBuf buf) {
        voies.write(buf);
        buf.writeEnumSet(creatableSceaux, SceauType.class);
        buf.writeVarInt(sceauChoicesLeft);
        buf.writeVarInt(maxTimer);
        buf.writeMap(techniques, FriendlyByteBuf::writeEnum, (b, status) -> {
            b.writeVarInt(status.chakra());
            b.writeVarLong(status.cooldownMillis());
            b.writeBoolean(status.active());
        });
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ClientVoiesNinjasData.set(voies, creatableSceaux, sceauChoicesLeft, maxTimer, techniques);
    }
}
