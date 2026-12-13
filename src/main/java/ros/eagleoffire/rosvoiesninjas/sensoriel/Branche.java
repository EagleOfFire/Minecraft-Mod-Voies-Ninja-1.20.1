package ros.eagleoffire.rosvoiesninjas.sensoriel;

import net.minecraft.network.chat.Component;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;

import java.util.List;

/** The two branches of the sensory path. At some levels, a player takes for good the technique of one or the other. */
public enum Branche {
    GROSSE_ZONE("grosse_zone"),
    PETITE_ZONE("petite_zone");

    /** Levels with a choice. At levels 3 and 5, the technique taken at level 1 evolves. */
    public static final List<Integer> CHOICE_LEVELS = List.of(1, 2, 4);

    private final String id;

    Branche(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public Component getDisplayName() {
        return Component.translatable("branche." + ROSVoiesNinjas.MODID + "." + id);
    }

    /** Name of the technique of this branch at a level, for example "Sonar 2". */
    public Component techniqueAt(int level) {
        return Component.translatable("branche." + ROSVoiesNinjas.MODID + "." + id + ".niveau_" + level);
    }

    public Component descriptionAt(int level) {
        return Component.translatable("branche." + ROSVoiesNinjas.MODID + "." + id + ".niveau_" + level + ".description");
    }

    /** Stage of the technique that evolves: 1, then 2 from level 3, and 3 at level 5. */
    public static int evolution(int level) {
        return level >= 5 ? 3 : level >= 3 ? 2 : 1;
    }
}
