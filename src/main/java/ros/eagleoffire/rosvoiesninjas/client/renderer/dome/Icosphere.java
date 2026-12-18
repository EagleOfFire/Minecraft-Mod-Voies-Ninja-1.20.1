package ros.eagleoffire.rosvoiesninjas.client.renderer.dome;

import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A sphere of radius 1 made of triangles that all have about the same size.
 *
 * @param corners   directions from the center
 * @param triangles indices of the corners, three by three, counterclockwise when seen from the outside
 */
record Icosphere(List<Vector3f> corners, int[] triangles) {
    private static final float GOLDEN = (1 + (float) Math.sqrt(5)) / 2;
    private static final float[][] ICOSAHEDRON = {
            {-1, GOLDEN, 0}, {1, GOLDEN, 0}, {-1, -GOLDEN, 0}, {1, -GOLDEN, 0},
            {0, -1, GOLDEN}, {0, 1, GOLDEN}, {0, -1, -GOLDEN}, {0, 1, -GOLDEN},
            {GOLDEN, 0, -1}, {GOLDEN, 0, 1}, {-GOLDEN, 0, -1}, {-GOLDEN, 0, 1}};
    private static final int[] ICOSAHEDRON_TRIANGLES = {
            0, 11, 5, 0, 5, 1, 0, 1, 7, 0, 7, 10, 0, 10, 11, 1, 5, 9, 5, 11, 4, 11, 10, 2, 10, 7, 6, 7, 1, 8,
            3, 9, 4, 3, 4, 2, 3, 2, 6, 3, 6, 8, 3, 8, 9, 4, 9, 5, 2, 4, 11, 6, 2, 10, 8, 6, 7, 9, 8, 1};

    /** Each subdivision cuts every triangle into four. */
    static Icosphere create(int subdivisions) {
        List<Vector3f> corners = new ArrayList<>();
        for (float[] corner : ICOSAHEDRON) corners.add(new Vector3f(corner).normalize());

        int[] triangles = ICOSAHEDRON_TRIANGLES;
        for (int i = 0; i < subdivisions; i++) triangles = subdivide(corners, triangles);
        return new Icosphere(corners, triangles);
    }

    /** Whether the outside of the triangle that starts at this index is turned to a point, placed from the center. */
    boolean isTurnedTo(int triangle, Vector3f point) {
        Vector3f a = corners.get(triangles[triangle]), b = corners.get(triangles[triangle + 1]), c = corners.get(triangles[triangle + 2]);
        // Volume of the tetrahedron between the triangle and the point: its sign tells the side.
        float abx = b.x - a.x, aby = b.y - a.y, abz = b.z - a.z, acx = c.x - a.x, acy = c.y - a.y, acz = c.z - a.z;
        return (aby * acz - abz * acy) * (point.x - a.x) + (abz * acx - abx * acz) * (point.y - a.y) + (abx * acy - aby * acx) * (point.z - a.z) > 0;
    }

    private static int[] subdivide(List<Vector3f> corners, int[] triangles) {
        Map<Long, Integer> middles = new HashMap<>();
        int[] smaller = new int[triangles.length * 4];
        int next = 0;
        for (int i = 0; i < triangles.length; i += 3) {
            int a = triangles[i], b = triangles[i + 1], c = triangles[i + 2];
            int ab = middle(corners, middles, a, b), bc = middle(corners, middles, b, c), ca = middle(corners, middles, c, a);
            for (int corner : new int[]{a, ab, ca, b, bc, ab, c, ca, bc, ab, bc, ca}) smaller[next++] = corner;
        }
        return smaller;
    }

    /** Two triangles share each edge, so they share its middle too. */
    private static int middle(List<Vector3f> corners, Map<Long, Integer> middles, int a, int b) {
        return middles.computeIfAbsent((long) Math.min(a, b) << 32 | Math.max(a, b), edge -> {
            corners.add(new Vector3f(corners.get(a)).add(corners.get(b)).normalize());
            return corners.size() - 1;
        });
    }
}
