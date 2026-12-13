package ros.eagleoffire.rosvoiesninjas.sceau;

import java.util.Locale;

/** The ranks of a seal, from the weakest to the strongest. */
public enum SceauRank {
    D, C, B, A, S;

    /** Fuinjutsu level that goes with the rank: 1 for D, up to 5 for S. */
    public int getLevel() {
        return ordinal() + 1;
    }

    /** Lower case letter, as used in the registry names. */
    public String getId() {
        return name().toLowerCase(Locale.ROOT);
    }
}
