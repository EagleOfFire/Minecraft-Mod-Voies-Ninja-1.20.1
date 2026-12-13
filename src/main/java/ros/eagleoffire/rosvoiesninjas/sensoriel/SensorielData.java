package ros.eagleoffire.rosvoiesninjas.sensoriel;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

/**
 * What a player keeps about the sensory path: the branch taken at each choice, the names they gave to the people they
 * detected, and their own signature, under which the others detect them.
 */
public class SensorielData {
    private static final int MAX_NAMES = 500;

    private final Map<Integer, Branche> branches = new TreeMap<>();
    private final Map<Integer, String> names = new HashMap<>();
    /** 0 until somebody detects the player. */
    private int signature;

    /** Branch taken at one of the levels with a choice, null if the player has not chosen yet. */
    @Nullable
    public Branche getBranche(int choiceLevel) {
        return branches.get(choiceLevel);
    }

    /** @return the lowest level whose technique is still to be chosen, 0 if there is none */
    public int nextChoice(int sensorielLevel) {
        for (int choiceLevel : Branche.CHOICE_LEVELS) {
            if (choiceLevel <= sensorielLevel && !branches.containsKey(choiceLevel)) return choiceLevel;
        }
        return 0;
    }

    public void choose(int choiceLevel, Branche branche) {
        branches.put(choiceLevel, branche);
    }

    /** Forgets the choices above a level, all of them for level 0. */
    public void forgetChoicesAbove(int sensorielLevel) {
        branches.keySet().removeIf(choiceLevel -> choiceLevel > sensorielLevel);
    }

    /** Name given to a signature, null if there is none. */
    @Nullable
    public String getName(int signature) {
        return names.get(signature);
    }

    /** An empty name forgets the previous one. */
    public void setName(int signature, String name) {
        if (name.isBlank()) {
            names.remove(signature);
        } else if (names.size() < MAX_NAMES || names.containsKey(signature)) {
            names.put(signature, name.strip());
        }
    }

    /** Random, and always the same for a player: nobody can work out who it is. */
    public int getSignature() {
        while (signature == 0) signature = new Random().nextInt();
        return signature;
    }

    public void copyFrom(SensorielData source) {
        branches.clear();
        branches.putAll(source.branches);
        names.clear();
        names.putAll(source.names);
        signature = source.signature;
    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        branches.forEach((choiceLevel, branche) -> tag.putString("niveau_" + choiceLevel, branche.getId()));
        tag.putInt("signature", signature);
        CompoundTag namesTag = new CompoundTag();
        names.forEach((known, name) -> namesTag.putString(Integer.toString(known), name));
        tag.put("noms", namesTag);
        return tag;
    }

    public void load(CompoundTag tag) {
        for (int choiceLevel : Branche.CHOICE_LEVELS) {
            for (Branche branche : Branche.values()) {
                if (branche.getId().equals(tag.getString("niveau_" + choiceLevel))) branches.put(choiceLevel, branche);
            }
        }
        signature = tag.getInt("signature");
        CompoundTag namesTag = tag.getCompound("noms");
        for (String known : namesTag.getAllKeys()) names.put(Integer.parseInt(known), namesTag.getString(known));
    }

    /** Only the choices: the client never learns a signature by itself. */
    public void write(FriendlyByteBuf buf) {
        buf.writeMap(branches, FriendlyByteBuf::writeVarInt, FriendlyByteBuf::writeEnum);
    }

    public void read(FriendlyByteBuf buf) {
        branches.putAll(buf.readMap(FriendlyByteBuf::readVarInt, b -> b.readEnum(Branche.class)));
    }
}
