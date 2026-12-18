package ros.eagleoffire.rosvoiesninjas.dome;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class DomeShellTest {
    /** All those that the config allows. */
    static IntStream radii() {
        return IntStream.rangeClosed(2, 24);
    }

    /** Even by an edge or by a corner: a spell that moves step by step would slip through. */
    @ParameterizedTest
    @MethodSource("radii")
    void insideNeverTouchesOutside(int radius) {
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (isInside(x, y, z, radius)) assertNoNeighbourOutside(x, y, z, radius);
                }
            }
        }
    }

    @ParameterizedTest
    @CsvSource({"3, 194", "4, 314", "5, 482", "6, 674", "8, 1250"})
    void numberOfBlocks(int radius, int expected) {
        int count = 0;
        for (int x = -radius; x <= radius; x++) {
            for (int y = -radius; y <= radius; y++) {
                for (int z = -radius; z <= radius; z++) {
                    if (DomeShell.contains(x, y, z, radius)) count++;
                }
            }
        }
        assertEquals(expected, count);
    }

    private static void assertNoNeighbourOutside(int x, int y, int z, int radius) {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) {
                for (int dz = -1; dz <= 1; dz++) {
                    assertFalse(isOutside(x + dx, y + dy, z + dz, radius),
                            "Gap between " + x + " " + y + " " + z + " and its neighbour " + dx + " " + dy + " " + dz);
                }
            }
        }
    }

    private static boolean isInside(int x, int y, int z, int radius) {
        return !DomeShell.contains(x, y, z, radius) && x * x + y * y + z * z < radius * radius;
    }

    private static boolean isOutside(int x, int y, int z, int radius) {
        return !DomeShell.contains(x, y, z, radius) && x * x + y * y + z * z > radius * radius;
    }
}
