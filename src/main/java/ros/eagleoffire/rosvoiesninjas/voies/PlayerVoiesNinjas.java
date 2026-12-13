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
import ros.eagleoffire.rosvoiesninjas.infiltration.Infiltration;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.sensoriel.Sensoriel;
import ros.eagleoffire.rosvoiesninjas.sensoriel.SensorielData;
import ros.eagleoffire.rosvoiesninjas.technique.Technique;

import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * The points of a player: those they can still spend, and those invested in each path, worth one level each.
 * It also holds what they chose in these paths, and what they have under way.
 * The server has the real values, the client gets a copy of what the menus need.
 */
@AutoRegisterCapability
public class PlayerVoiesNinjas {
    private int availablePoints;
    private final Map<VoieNinja, Integer> levels = new EnumMap<>(VoieNinja.class);
    private final Set<SceauType> chosenSceaux = EnumSet.noneOf(SceauType.class);
    private final SensorielData sensorielData = new SensorielData();
    /** When each technique is ready again, in milliseconds since 1970: the cooldowns go on while the player is away. */
    private final Map<Technique, Long> readyAt = new EnumMap<>(Technique.class);
    private boolean camouflageOn = true;

    /** Not saved: what the player has under way. */
    private final Infiltration infiltration = new Infiltration();
    private final Sensoriel sensoriel = new Sensoriel();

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
        if (voie == VoieNinja.SENSORIEL) sensorielData.forgetChoicesAbove(level);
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

    public SensorielData getSensorielData() {
        return sensorielData;
    }

    public Infiltration getInfiltration() {
        return infiltration;
    }

    public Sensoriel getSensoriel() {
        return sensoriel;
    }

    /** Whether the player hides when they stay crouched. */
    public boolean isCamouflageOn() {
        return camouflageOn;
    }

    public void setCamouflageOn(boolean camouflageOn) {
        this.camouflageOn = camouflageOn;
    }

    /** Time before the technique is ready, 0 if it is. */
    public long cooldownMillis(Technique technique) {
        return Math.max(0, readyAt.getOrDefault(technique, 0L) - System.currentTimeMillis());
    }

    public void startCooldown(Technique technique, int seconds) {
        readyAt.put(technique, System.currentTimeMillis() + seconds * 1000L);
    }

    public void endCooldowns() {
        readyAt.clear();
    }

    /** Takes back the points and everything chosen with them. The player keeps the names they gave as a sensor. */
    public void reset() {
        availablePoints = 0;
        levels.clear();
        chosenSceaux.clear();
        sensorielData.forgetChoicesAbove(0);
    }

    public void copyFrom(PlayerVoiesNinjas source) {
        this.reset();
        availablePoints = source.availablePoints;
        levels.putAll(source.levels);
        chosenSceaux.addAll(source.chosenSceaux);
        sensorielData.copyFrom(source.sensorielData);
        readyAt.putAll(source.readyAt);
        camouflageOn = source.camouflageOn;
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
        tag.put("sensoriel_donnees", sensorielData.save());
        CompoundTag cooldowns = new CompoundTag();
        readyAt.forEach((technique, millis) -> cooldowns.putLong(technique.getId(), millis));
        tag.put("recharges", cooldowns);
        tag.putBoolean("camouflage_coupe", !camouflageOn);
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
        sensorielData.load(tag.getCompound("sensoriel_donnees"));
        CompoundTag cooldowns = tag.getCompound("recharges");
        for (Technique technique : Technique.values()) {
            if (cooldowns.contains(technique.getId())) readyAt.put(technique, cooldowns.getLong(technique.getId()));
        }
        camouflageOn = !tag.getBoolean("camouflage_coupe");
    }

    /** Only the points and the sensory choices: the menus get the rest from the rules, see VoiesNinjasDataSyncS2CPacket. */
    public void write(FriendlyByteBuf buf) {
        buf.writeVarInt(availablePoints);
        for (VoieNinja voie : VoieNinja.values()) {
            buf.writeVarInt(getLevel(voie));
        }
        sensorielData.write(buf);
    }

    public static PlayerVoiesNinjas read(FriendlyByteBuf buf) {
        PlayerVoiesNinjas voies = new PlayerVoiesNinjas();
        voies.availablePoints = buf.readVarInt();
        for (VoieNinja voie : VoieNinja.values()) {
            voies.levels.put(voie, buf.readVarInt());
        }
        voies.sensorielData.read(buf);
        return voies;
    }
}
