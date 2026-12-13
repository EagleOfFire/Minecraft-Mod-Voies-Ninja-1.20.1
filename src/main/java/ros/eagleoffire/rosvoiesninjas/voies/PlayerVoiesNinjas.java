package ros.eagleoffire.rosvoiesninjas.voies;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import ros.eagleoffire.rosvoiesninjas.client.ClientVoiesNinjasData;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * The points of a player: those they can still spend, and those invested in each path, worth one level each.
 * It also holds the types of seals they chose. The server has the real values, the client gets a copy for the menus.
 */
@AutoRegisterCapability
public class PlayerVoiesNinjas {
    private int availablePoints;
    private final Map<VoieNinja, Integer> levels = new EnumMap<>(VoieNinja.class);
    private final Set<SceauType> chosenSceaux = EnumSet.noneOf(SceauType.class);

    /** The points of a player. On the client, only those of the local player are known. */
    public static PlayerVoiesNinjas of(Player player) {
        return player.level().isClientSide
                ? ClientVoiesNinjasData.get()
                : player.getCapability(PlayerVoiesNinjasProvider.PLAYER_VOIES_NINJAS).orElseGet(PlayerVoiesNinjas::new);
    }

    /** Most points a player can have in total, spent or not. */
    public static int maxTotalPoints() {
        return ModCommonConfigs.MAX_POINTS.get();
    }

    public int getAvailablePoints() {
        return availablePoints;
    }

    public int getLevel(VoieNinja voie) {
        return levels.getOrDefault(voie, 0);
    }

    public int getTotalPoints() {
        return availablePoints + levels.values().stream().mapToInt(Integer::intValue).sum();
    }

    /** @return false, with nothing changed, if the player would have a negative number of points or too many in total */
    public boolean setAvailablePoints(int points) {
        if (points < 0 || getTotalPoints() - availablePoints + points > maxTotalPoints()) return false;
        availablePoints = points;
        return true;
    }

    /** @return false, with nothing changed, if the level is not between 0 and 5 or if the player would have too many points in total */
    public boolean setLevel(VoieNinja voie, int level) {
        if (level < 0 || level > VoieNinja.MAX_LEVEL) return false;
        if (getTotalPoints() - getLevel(voie) + level > maxTotalPoints()) return false;
        levels.put(voie, level);
        if (voie == VoieNinja.FUINJUTSU && level == 0) chosenSceaux.clear();
        return true;
    }

    public boolean canInvest(VoieNinja voie) {
        return availablePoints > 0 && getLevel(voie) < VoieNinja.MAX_LEVEL;
    }

    /** Spends one available point to raise the path by one level, if possible. */
    public void invest(VoieNinja voie) {
        if (!canInvest(voie)) return;
        availablePoints--;
        levels.merge(voie, 1, Integer::sum);
    }

    /** Types of seals the player chose to create. */
    public Set<SceauType> getChosenSceaux() {
        return Collections.unmodifiableSet(chosenSceaux);
    }

    public void chooseSceau(SceauType type) {
        chosenSceaux.add(type);
    }

    /** Lets the player choose again. */
    public void forgetSceaux() {
        chosenSceaux.clear();
    }

    public void reset() {
        availablePoints = 0;
        levels.clear();
        chosenSceaux.clear();
    }

    public void copyFrom(PlayerVoiesNinjas source) {
        this.reset();
        availablePoints = source.availablePoints;
        levels.putAll(source.levels);
        chosenSceaux.addAll(source.chosenSceaux);
    }

    public CompoundTag saveNBTData() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("available", availablePoints);
        for (VoieNinja voie : VoieNinja.values()) {
            tag.putInt(voie.getId(), getLevel(voie));
        }
        ListTag sceaux = new ListTag();
        chosenSceaux.forEach(type -> sceaux.add(StringTag.valueOf(type.getId())));
        tag.put("sceaux", sceaux);
        return tag;
    }

    public void loadNBTData(CompoundTag tag) {
        availablePoints = Math.max(0, tag.getInt("available"));
        for (VoieNinja voie : VoieNinja.values()) {
            levels.put(voie, Mth.clamp(tag.getInt(voie.getId()), 0, VoieNinja.MAX_LEVEL));
        }
        ListTag sceaux = tag.getList("sceaux", Tag.TAG_STRING);
        for (SceauType type : SceauType.values()) {
            if (sceaux.contains(StringTag.valueOf(type.getId()))) chosenSceaux.add(type);
        }
    }

    /** Only the points: the menus get the seals from SceauRules, see VoiesNinjasDataSyncS2CPacket. */
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(availablePoints);
        for (VoieNinja voie : VoieNinja.values()) {
            buf.writeVarInt(getLevel(voie));
        }
    }

    public static PlayerVoiesNinjas read(FriendlyByteBuf buf) {
        PlayerVoiesNinjas voies = new PlayerVoiesNinjas();
        voies.availablePoints = buf.readVarInt();
        for (VoieNinja voie : VoieNinja.values()) {
            voies.levels.put(voie, buf.readVarInt());
        }
        return voies;
    }
}
