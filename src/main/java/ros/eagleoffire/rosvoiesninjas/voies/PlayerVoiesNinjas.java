package ros.eagleoffire.rosvoiesninjas.voies;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.util.Mth;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;

import java.util.EnumMap;
import java.util.Map;

/**
 * The points of a player: those they can still spend, and those invested in each path, worth one level each.
 * The server holds the real values, the client gets a copy for the menus.
 */
@AutoRegisterCapability
public class PlayerVoiesNinjas {
    /** A player never has more points than this in total, spent or not. */
    public static final int MAX_TOTAL_POINTS = 8;

    private int availablePoints;
    private final Map<VoieNinja, Integer> levels = new EnumMap<>(VoieNinja.class);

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
        if (points < 0 || getTotalPoints() - availablePoints + points > MAX_TOTAL_POINTS) return false;
        availablePoints = points;
        return true;
    }

    /** @return false, with nothing changed, if the level is not between 0 and 5 or if the player would have too many points in total */
    public boolean setLevel(VoieNinja voie, int level) {
        if (level < 0 || level > VoieNinja.MAX_LEVEL) return false;
        if (getTotalPoints() - getLevel(voie) + level > MAX_TOTAL_POINTS) return false;
        levels.put(voie, level);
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

    public void reset() {
        availablePoints = 0;
        levels.clear();
    }

    public void copyFrom(PlayerVoiesNinjas source) {
        availablePoints = source.availablePoints;
        levels.clear();
        levels.putAll(source.levels);
    }

    public CompoundTag saveNBTData() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("available", availablePoints);
        for (VoieNinja voie : VoieNinja.values()) {
            tag.putInt(voie.getId(), getLevel(voie));
        }
        return tag;
    }

    public void loadNBTData(CompoundTag tag) {
        availablePoints = Mth.clamp(tag.getInt("available"), 0, MAX_TOTAL_POINTS);
        for (VoieNinja voie : VoieNinja.values()) {
            levels.put(voie, Mth.clamp(tag.getInt(voie.getId()), 0, VoieNinja.MAX_LEVEL));
        }
    }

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
