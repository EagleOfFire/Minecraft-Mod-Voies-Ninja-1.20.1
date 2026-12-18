package ros.eagleoffire.rosvoiesninjas.dome;

/**
 * The blocks that make the wall of a dome: all those that the sphere goes through. The inside and the outside then have
 * no face, edge or corner in common, and a spell that moves by steps of one block or less cannot get past the wall.
 */
public class DomeShell {
    /** The offset is counted from the center block, and the sphere starts from the middle of that block. */
    public static boolean contains(int x, int y, int z, int radius) {
        double nearest = square(nearest(x)) + square(nearest(y)) + square(nearest(z));
        double farthest = square(farthest(x)) + square(farthest(y)) + square(farthest(z));
        return nearest <= square(radius) && square(radius) <= farthest;
    }

    /** On one axis, distance from the center to the closest point of the block. */
    private static double nearest(int offset) {
        return Math.max(0, Math.abs(offset) - 0.5);
    }

    private static double farthest(int offset) {
        return Math.abs(offset) + 0.5;
    }

    private static double square(double value) {
        return value * value;
    }
}
