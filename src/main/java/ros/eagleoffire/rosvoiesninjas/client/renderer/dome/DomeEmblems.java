package ros.eagleoffire.rosvoiesninjas.client.renderer.dome;

import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3f;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;

/** The emblems of a dome, spread evenly on its sphere. The shader places them with the same formulas. */
class DomeEmblems {
    static final ResourceLocation TEXTURE = new ResourceLocation(ROSVoiesNinjas.MODID, "textures/barriere/dome_emblem.png");

    private static final int MAX = 48;
    private static final double GOLDEN_ANGLE = Math.PI * (3 - Math.sqrt(5));

    static int count(int radius) {
        return Math.min(MAX, Math.round(10 + 0.9F * radius * radius));
    }

    /** Side of an emblem on a sphere of radius 1. They never touch each other. */
    static float size(int count) {
        return (float) Math.sqrt(4 * Math.PI / count) * 0.78F;
    }

    /** Direction of an emblem from the center of the sphere: they go down along a Fibonacci spiral. */
    static Vector3f direction(int index, int count) {
        double y = 1 - (index + 0.5) / count * 2;
        double distanceToAxis = Math.sqrt(1 - y * y);
        double angle = index * GOLDEN_ANGLE;
        return new Vector3f((float) (Math.cos(angle) * distanceToAxis), (float) y, (float) (Math.sin(angle) * distanceToAxis));
    }
}
