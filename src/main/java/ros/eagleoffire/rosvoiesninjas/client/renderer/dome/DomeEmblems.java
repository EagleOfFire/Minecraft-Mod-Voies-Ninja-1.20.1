package ros.eagleoffire.rosvoiesninjas.client.renderer.dome;

import net.minecraft.resources.ResourceLocation;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;

/** The emblems of a dome, spread evenly on its sphere. The shader places them with the same formulas. */
class DomeEmblems {
    static final ResourceLocation TEXTURE = new ResourceLocation(ROSVoiesNinjas.MODID, "textures/barriere/dome_emblem.png");

    private static final int MAX = 48;

    static int count(int radius) {
        return Math.min(MAX, Math.round(10 + 0.9F * radius * radius));
    }

    /** Side of an emblem on a sphere of radius 1. They never touch each other. */
    static float size(int count) {
        return (float) Math.sqrt(4 * Math.PI / count) * 0.78F;
    }
}
