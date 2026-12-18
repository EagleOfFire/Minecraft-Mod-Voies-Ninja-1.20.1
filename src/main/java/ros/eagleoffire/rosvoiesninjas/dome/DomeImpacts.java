package ros.eagleoffire.rosvoiesninjas.dome;

import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ThrownTrident;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.network.PacketDistributor;
import ros.eagleoffire.rosvoiesninjas.entity.custom.MarqueEntity;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.DomeImpactS2CPacket;

/** What hits a dome makes it ripple, whatever it is: an arrow, a spell... Everything goes through {@link #hit}. */
public class DomeImpacts {
    /** A block of the wall is crossed by the sphere, so none of its points is farther from it than its diagonal. */
    private static final double BLOCK_DIAGONAL = Math.sqrt(3) + 0.01;
    /** Distance from the impact, in blocks. */
    private static final double SEEN_FROM = 128;

    /** A projectile reaches a piece of the wall: it disappears, instead of staying stuck in a block that nobody sees. */
    public static void stop(ServerLevel level, Projectile projectile, Vec3 position) {
        // Only its owner knows about a sensory mark, which disappears by itself.
        if (projectile instanceof MarqueEntity) return;
        hit(level, position);
        // A trident would be lost for its owner.
        if (projectile instanceof ThrownTrident) return;
        // After the impact, which can still have effects: an ender pearl, a spell of MagicSpells carried by an arrow...
        MinecraftServer server = level.getServer();
        server.tell(new TickTask(server.getTickCount(), projectile::discard));
    }

    /** Shows an impact at this position to the players around. Nothing happens if no dome is there. */
    public static void hit(ServerLevel level, Vec3 position) {
        Domes.closest(level, position, BLOCK_DIAGONAL).ifPresent(dome -> {
            Vec3 direction = position.subtract(dome.middle()).normalize();
            ModMessages.sendAround(new DomeImpactS2CPacket(dome.center(), dome.radius(), direction.toVector3f()),
                    new PacketDistributor.TargetPoint(position.x, position.y, position.z, SEEN_FROM, level.dimension()));
        });
    }
}
