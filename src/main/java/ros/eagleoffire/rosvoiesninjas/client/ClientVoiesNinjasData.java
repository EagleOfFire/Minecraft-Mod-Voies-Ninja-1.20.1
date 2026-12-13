package ros.eagleoffire.rosvoiesninjas.client;

import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.technique.Technique;
import ros.eagleoffire.rosvoiesninjas.technique.Techniques;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/** Latest data received from the server about the local player. */
public class ClientVoiesNinjasData {
    private static PlayerVoiesNinjas voies = new PlayerVoiesNinjas();
    private static Set<SceauType> creatableSceaux = Set.of();
    private static int sceauChoicesLeft = 0;
    private static int maxTimer = 0;
    private static Map<Technique, Techniques.Status> techniques = Map.of();
    private static long receivedAt = 0;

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

    /** Techniques the player knows, in the order of the menu. */
    public static Map<Technique, Techniques.Status> getTechniques() {
        return techniques;
    }

    /** Time before the technique is ready, 0 if it is. The clocks of the server and of the player can differ. */
    public static long cooldownMillis(Technique technique) {
        return Math.max(0, techniques.get(technique).cooldownMillis() - (System.currentTimeMillis() - receivedAt));
    }

    public static void set(PlayerVoiesNinjas receivedVoies, Set<SceauType> receivedSceaux, int receivedChoicesLeft,
                           int receivedMaxTimer, Map<Technique, Techniques.Status> receivedTechniques) {
        voies = receivedVoies;
        creatableSceaux = receivedSceaux;
        sceauChoicesLeft = receivedChoicesLeft;
        maxTimer = receivedMaxTimer;
        techniques = new TreeMap<>(receivedTechniques);
        receivedAt = System.currentTimeMillis();
    }
}
