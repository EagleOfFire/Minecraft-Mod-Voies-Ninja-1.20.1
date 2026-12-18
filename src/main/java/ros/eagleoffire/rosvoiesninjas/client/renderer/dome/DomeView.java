package ros.eagleoffire.rosvoiesninjas.client.renderer.dome;

import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.joml.Vector4f;
import ros.eagleoffire.rosvoiesninjas.client.ClientDomes;
import ros.eagleoffire.rosvoiesninjas.config.ModClientConfigs;
import ros.eagleoffire.rosvoiesninjas.dome.Dome;

import java.util.Collection;
import java.util.List;

/**
 * What a dome looks like at one frame.
 *
 * @param middle  center of the sphere, from the camera
 * @param time    seconds since the dome was raised: the game time itself is too big to be precise in a shader
 * @param rise    from 0 to 1 while the dome comes out of the ground
 * @param fade    from 0 to 1 while it disappears
 * @param farSide opacity left to the far side of the sphere, which is all that is seen from the inside
 * @param edge    strength of the bright edge
 * @param ripples direction of each impact from the center, and its time
 */
record DomeView(Dome dome, Vec3 middle, float time, float rise, float fade, float farSide, float edge, Vector3f color,
                List<Vector4f> ripples) {
    private static final float RISE_SECONDS = 0.6F;
    private static final float FADE_SECONDS = 1.5F;
    private static final float FAR_SIDE = 0.45F;
    private static final float EDGE_INSIDE = 0.4F;

    static DomeView of(Dome dome, Collection<ClientDomes.Ripple> ripples, double gameTime, Vec3 camera) {
        float time = seconds(gameTime - dome.start());
        boolean inside = camera.closerThan(dome.middle(), dome.drawnRadius());
        int color = ModClientConfigs.domeColor(dome.rank());
        return new DomeView(dome, dome.middle().subtract(camera), time,
                Mth.clamp(time / RISE_SECONDS, 0, 1), fade(dome, gameTime),
                inside ? ModClientConfigs.INSIDE_OPACITY.get().floatValue() : FAR_SIDE, inside ? EDGE_INSIDE : 1,
                new Vector3f(color >> 16 & 255, color >> 8 & 255, color & 255).div(255),
                ripples.stream().map(ripple -> new Vector4f(ripple.direction(), seconds(ripple.time() - dome.start()))).toList());
    }

    static float fade(Dome dome, double gameTime) {
        return Mth.clamp(1 - seconds(dome.end() - gameTime) / FADE_SECONDS, 0, 1);
    }

    private static float seconds(double ticks) {
        return (float) (ticks / 20);
    }

    /** Of the seal: it sets the number of emblems and the size of the circle on the ground. */
    int radius() {
        return dome.radius();
    }

    float drawnRadius() {
        return dome.drawnRadius();
    }
}
