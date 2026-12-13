package ros.eagleoffire.rosvoiesninjas.client;

import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;

import java.util.Set;

/** Latest data received from the server about the local player. */
public class ClientVoiesNinjasData {
    private static PlayerVoiesNinjas voies = new PlayerVoiesNinjas();
    private static Set<SceauType> creatableSceaux = Set.of();
    private static int sceauChoicesLeft = 0;
    private static int maxTimer = 0;

    public static PlayerVoiesNinjas get() {
        return voies;
    }

    /** Types of seals the player can create. */
    public static Set<SceauType> getCreatableSceaux() {
        return creatableSceaux;
    }

    /** Number of types the player still has to choose. */
    public static int getSceauChoicesLeft() {
        return sceauChoicesLeft;
    }

    /** Longest timer of an explosive seal, in seconds. */
    public static int getMaxTimer() {
        return maxTimer;
    }

    public static void set(PlayerVoiesNinjas receivedVoies, Set<SceauType> receivedSceaux, int receivedChoicesLeft, int receivedMaxTimer) {
        voies = receivedVoies;
        creatableSceaux = receivedSceaux;
        sceauChoicesLeft = receivedChoicesLeft;
        maxTimer = receivedMaxTimer;
    }
}
