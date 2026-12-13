package ros.eagleoffire.rosvoiesninjas.sensoriel;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.phys.Vec3;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

import java.util.Comparator;
import java.util.List;

/** Who the sensory techniques can reach, and how the players of the infiltration path escape them. */
public class Detection {
    /** Players in creative mode and spectators are never detected, nor is the one who uses the technique. */
    public static boolean isDetectable(ServerPlayer sensor, Entity target) {
        return target instanceof ServerPlayer && target != sensor && target.isAlive() && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(target);
    }

    /** The detectable players around a place, the closest to the sensor first. */
    public static List<ServerPlayer> playersAround(ServerPlayer sensor, ServerLevel level, Vec3 center, double radius) {
        return level.players().stream()
                .filter(target -> isDetectable(sensor, target) && target.position().closerThan(center, radius))
                .sorted(Comparator.comparingDouble(target -> target.distanceToSqr(sensor)))
                .toList();
    }

    private static int infiltrationLevel(ServerPlayer target) {
        return PlayerVoiesNinjas.of(target).getLevel(VoieNinja.INFILTRATION);
    }

    public static boolean isInfiltrator(ServerPlayer target) {
        return infiltrationLevel(target) > 0;
    }

    /** The sonar and the mark, which evolve, reach an infiltration player by chance. Each call draws again. */
    public static boolean reaches(int stage, ServerPlayer target) {
        return target.getRandom().nextInt(100) < ModCommonConfigs.INFILTRATION.reachChance(stage, infiltrationLevel(target));
    }

    /** The other techniques need a sensory level at least equal to the infiltration level of the target. */
    public static boolean outranks(ServerPlayer sensor, ServerPlayer target) {
        return PlayerVoiesNinjas.of(sensor).getLevel(VoieNinja.SENSORIEL) >= infiltrationLevel(target);
    }
}
