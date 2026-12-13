package ros.eagleoffire.rosvoiesninjas.technique;

import net.minecraft.network.chat.Component;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

/** The techniques that a player uses from the menu or with a key, in the order of the menu. The id is part of the names of the texts. */
public enum Technique {
    CAMOUFLAGE("camouflage", VoieNinja.INFILTRATION),
    FUITE("fuite", VoieNinja.INFILTRATION),
    DISPARITION("disparition", VoieNinja.INFILTRATION),
    SONAR("sonar", VoieNinja.SENSORIEL),
    MARQUE("marque", VoieNinja.SENSORIEL),
    REPERAGE("reperage", VoieNinja.SENSORIEL),
    ONDE("onde", VoieNinja.SENSORIEL),
    ANALYSE("analyse", VoieNinja.SENSORIEL),
    DOMAINE("domaine", VoieNinja.SENSORIEL),
    TRAQUE("traque", VoieNinja.SENSORIEL);

    private final String id;
    private final VoieNinja voie;

    Technique(String id, VoieNinja voie) {
        this.id = id;
        this.voie = voie;
    }

    public String getId() {
        return id;
    }

    public VoieNinja getVoie() {
        return voie;
    }

    private String key() {
        return "technique." + ROSVoiesNinjas.MODID + "." + id;
    }

    public Component getDisplayName() {
        return Component.translatable(this.key());
    }

    public Component getDescription() {
        return Component.translatable(this.key() + ".description");
    }
}
