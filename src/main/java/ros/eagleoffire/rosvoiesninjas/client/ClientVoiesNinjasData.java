package ros.eagleoffire.rosvoiesninjas.client;

import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;

/** Latest points received from the server for the local player. */
public class ClientVoiesNinjasData {
    private static PlayerVoiesNinjas voies = new PlayerVoiesNinjas();

    public static PlayerVoiesNinjas get() {
        return voies;
    }

    public static void set(PlayerVoiesNinjas received) {
        voies = received;
    }
}
