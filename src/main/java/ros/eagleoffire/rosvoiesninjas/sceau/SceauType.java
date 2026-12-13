package ros.eagleoffire.rosvoiesninjas.sceau;

import net.minecraft.network.chat.Component;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;

/** The families of seals. The id is part of the registry names and of the texture names. */
public enum SceauType {
    EXPLOSIF("explosif"),
    CHAKRA("chakra"),
    BARRIERE("barriere"),
    FUMIGENE("fumigene"),
    MINE_CHAKRA("mine_chakra");

    private final String id;

    SceauType(String id) {
        this.id = id;
    }

    public String getId() {
        return id;
    }

    public Component getDisplayName() {
        return Component.translatable("sceau." + ROSVoiesNinjas.MODID + "." + id);
    }
}
