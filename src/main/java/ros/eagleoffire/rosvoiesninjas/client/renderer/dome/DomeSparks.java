package ros.eagleoffire.rosvoiesninjas.client.renderer.dome;

import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Vector3f;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.client.ClientDomes;
import ros.eagleoffire.rosvoiesninjas.config.ModClientConfigs;
import ros.eagleoffire.rosvoiesninjas.dome.Dome;

/** The sparks of a dome: a burst where something hits it, and a few that escape while it falls apart. */
@Mod.EventBusSubscriber(modid = ROSVoiesNinjas.MODID, value = Dist.CLIENT)
public class DomeSparks {
    private static final double SEEN_FROM = 64;
    private static final int BURST = 14;
    /** Each tick, for each square block of the sphere. */
    private static final float ESCAPING = 0.008F;

    private static final RandomSource RANDOM = RandomSource.create();

    /** In this direction from the center of the dome. */
    public static void burst(Dome dome, Vector3f direction) {
        for (int i = 0; i < BURST; i++) spark(dome, new Vec3(direction), Vec3.ZERO.offsetRandom(RANDOM, 0.3F));
    }

    @SubscribeEvent
    public static void onTick(TickEvent.ClientTickEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (event.phase != TickEvent.Phase.END || minecraft.level == null || minecraft.isPaused()) return;

        for (Dome dome : ClientDomes.get().keySet()) {
            float fade = DomeView.fade(dome, minecraft.level.getGameTime());
            if (fade == 0 || fade == 1) continue;
            float area = 4 * Mth.PI * dome.drawnRadius() * dome.drawnRadius();
            int count = Mth.floor(area * ESCAPING + RANDOM.nextFloat());
            for (int i = 0; i < count; i++) {
                Vec3 outward = new Vec3(RANDOM.nextGaussian(), RANDOM.nextGaussian(), RANDOM.nextGaussian()).normalize();
                spark(dome, outward, outward.scale(0.05).add(0, 0.05, 0));
            }
        }
    }

    private static void spark(Dome dome, Vec3 direction, Vec3 speed) {
        Minecraft minecraft = Minecraft.getInstance();
        Vec3 place = dome.middle().add(direction.scale(dome.drawnRadius()));
        if (ModClientConfigs.showsDomeBlocks() || minecraft.options.particles().get() == ParticleStatus.MINIMAL
                || !place.closerThan(minecraft.gameRenderer.getMainCamera().getPosition(), SEEN_FROM)) return;

        if (minecraft.particleEngine.createParticle(ParticleTypes.END_ROD, place.x, place.y, place.z, speed.x, speed.y, speed.z)
                instanceof SimpleAnimatedParticle spark) {
            int color = ModClientConfigs.domeColor(dome.rank());
            spark.setColor(FastColor.ARGB32.lerp(0.5F, color, 0xFFFFFF));
            spark.setFadeColor(color);
            spark.setLifetime(12 + RANDOM.nextInt(20));
            spark.scale(0.6F);
        }
    }
}
