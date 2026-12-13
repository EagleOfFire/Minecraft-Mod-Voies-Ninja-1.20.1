package ros.eagleoffire.rosvoiesninjas.networking.packet;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;
import ros.eagleoffire.rosvoiesninjas.client.ClientVoiesNinjasData;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRules;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;

import java.util.EnumSet;
import java.util.function.Supplier;

/** Sends a player what the menus need: their own points, the seals they can create, and the values of the config. */
public class VoiesNinjasDataSyncS2CPacket {
    private final PlayerVoiesNinjas voies;
    private final EnumSet<SceauType> creatableSceaux;
    private final int sceauChoicesLeft;
    private final int maxTimer;

    public VoiesNinjasDataSyncS2CPacket(PlayerVoiesNinjas voies) {
        this.voies = voies;
        this.creatableSceaux = SceauRules.creatableTypes(voies);
        this.sceauChoicesLeft = SceauRules.choicesLeft(voies);
        this.maxTimer = ModCommonConfigs.EXPLOSIF_MAX_TIMER.get();
    }

    public VoiesNinjasDataSyncS2CPacket(FriendlyByteBuf buf) {
        this.voies = PlayerVoiesNinjas.read(buf);
        this.creatableSceaux = buf.readEnumSet(SceauType.class);
        this.sceauChoicesLeft = buf.readVarInt();
        this.maxTimer = buf.readVarInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        voies.write(buf);
        buf.writeEnumSet(creatableSceaux, SceauType.class);
        buf.writeVarInt(sceauChoicesLeft);
        buf.writeVarInt(maxTimer);
    }

    public void handle(Supplier<NetworkEvent.Context> supplier) {
        ClientVoiesNinjasData.set(voies, creatableSceaux, sceauChoicesLeft, maxTimer);
    }
}
