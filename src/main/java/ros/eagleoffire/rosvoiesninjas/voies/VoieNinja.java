package ros.eagleoffire.rosvoiesninjas.voies;

import net.minecraft.network.chat.Component;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;

/** The ninja paths, in the order of the columns of the main menu. */
public enum VoieNinja {
    GENJUTSU("genjutsu"),
    FUINJUTSU("fuinjutsu"),
    MEDICAL("medical"),
    SENSORIEL("sensoriel"),
    INFILTRATION("infiltration");

    public static final int MAX_LEVEL = 5;

    private final String id;

    VoieNinja(String id) {
        this.id = id;
    }

    /** Name used in the saves, in the commands and in the translation key. */
    public String getId() {
        return id;
    }

    public Component getDisplayName() {
        return Component.translatable("voie." + ROSVoiesNinjas.MODID + "." + id);
    }
}
