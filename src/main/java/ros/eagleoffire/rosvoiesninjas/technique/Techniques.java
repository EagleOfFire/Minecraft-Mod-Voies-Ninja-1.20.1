package ros.eagleoffire.rosvoiesninjas.technique;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import ros.eagleoffire.rosvoiesninjas.config.InfiltrationConfig;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.config.SensorielConfig;
import ros.eagleoffire.rosvoiesninjas.config.Usage;
import ros.eagleoffire.rosvoiesninjas.entity.custom.MarqueEntity;
import ros.eagleoffire.rosvoiesninjas.magicspells.Chakra;
import ros.eagleoffire.rosvoiesninjas.magicspells.MagicSpellsCommands;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.sensoriel.Branche;
import ros.eagleoffire.rosvoiesninjas.sensoriel.Detection;
import ros.eagleoffire.rosvoiesninjas.sensoriel.SensorielData;
import ros.eagleoffire.rosvoiesninjas.utils.Messages;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Use of the techniques, on the server: who knows them, their price and cooldown, and who they touch. */
public class Techniques {
    /** What the menu shows about a technique: its price, the time before the next use, and whether it is under way. */
    public record Status(int chakra, long cooldownMillis, boolean active) { }

    /** The techniques a player knows, in the order of the menu. */
    public static List<Technique> known(PlayerVoiesNinjas voies) {
        List<Technique> known = new ArrayList<>();
        int infiltration = voies.getLevel(VoieNinja.INFILTRATION);
        if (infiltration >= 1) known.add(Technique.CAMOUFLAGE);
        if (infiltration >= 3) known.add(Technique.FUITE);
        if (infiltration >= 5) known.add(Technique.DISPARITION);

        SensorielData sensoriel = voies.getSensorielData();
        if (sensoriel.getBranche(1) == Branche.GROSSE_ZONE) known.add(Technique.SONAR);
        if (sensoriel.getBranche(1) == Branche.PETITE_ZONE) known.addAll(List.of(Technique.MARQUE, Technique.REPERAGE));
        if (sensoriel.getBranche(2) == Branche.GROSSE_ZONE) known.add(Technique.ONDE);
        if (sensoriel.getBranche(2) == Branche.PETITE_ZONE) known.add(Technique.ANALYSE);
        if (sensoriel.getBranche(4) == Branche.GROSSE_ZONE) known.add(Technique.DOMAINE);
        if (sensoriel.getBranche(4) == Branche.PETITE_ZONE) known.add(Technique.TRAQUE);
        return known;
    }

    /** Null for the camouflage, which is only switched on and off. */
    @Nullable
    private static Usage usage(Technique technique, PlayerVoiesNinjas voies) {
        InfiltrationConfig infiltration = ModCommonConfigs.INFILTRATION;
        SensorielConfig sensoriel = ModCommonConfigs.SENSORIEL;
        int stage = Branche.evolution(voies.getLevel(VoieNinja.SENSORIEL));
        return switch (technique) {
            case CAMOUFLAGE -> null;
            case FUITE -> infiltration.rankB.usage();
            case DISPARITION -> infiltration.rankS.usage();
            case SONAR -> sensoriel.sonar(stage).usage();
            case MARQUE -> sensoriel.marque;
            case REPERAGE -> sensoriel.reperage(stage).usage();
            case ONDE -> sensoriel.onde.usage();
            case ANALYSE -> sensoriel.analyse.usage();
            case DOMAINE -> sensoriel.domaine.usage();
            case TRAQUE -> sensoriel.traque.usage();
        };
    }

    public static Map<Technique, Status> statuses(ServerPlayer player, PlayerVoiesNinjas voies) {
        boolean free = Chakra.get(player).isEmpty();
        Map<Technique, Status> statuses = new EnumMap<>(Technique.class);
        for (Technique technique : known(voies)) {
            Usage usage = usage(technique, voies);
            boolean active = technique == Technique.CAMOUFLAGE ? voies.isCamouflageOn() : voies.getSensoriel().isActive(technique);
            statuses.put(technique, new Status(free || usage == null ? 0 : usage.chakra().get(), voies.cooldownMillis(technique), active));
        }
        return statuses;
    }

    /** @param aimedAt entity under the crosshair of the player, according to their client */
    public static void use(ServerPlayer player, Technique technique, @Nullable Entity aimedAt) {
        PlayerVoiesNinjas voies = PlayerVoiesNinjas.of(player);
        if (!player.isAlive() || player.isSpectator() || !known(voies).contains(technique)) return;

        if (technique == Technique.CAMOUFLAGE) {
            voies.setCamouflageOn(!voies.isCamouflageOn());
            Messages.say(player, voies.isCamouflageOn() ? "camouflage_on" : "camouflage_off");
        } else if (voies.getSensoriel().isActive(technique)) {
            voies.getSensoriel().stop(player, technique);
        } else {
            start(player, voies, technique, aimedAt);
        }
        ModMessages.sync(player);
    }

    private static void start(ServerPlayer player, PlayerVoiesNinjas voies, Technique technique, @Nullable Entity aimedAt) {
        long cooldown = voies.cooldownMillis(technique);
        if (cooldown > 0 && !player.getAbilities().instabuild) {
            Messages.say(player, "cooldown", technique.getDisplayName(), duration(cooldown));
            return;
        }

        Usage usage = usage(technique, voies);
        String spell = usage.spell().get();
        boolean touches = technique == Technique.MARQUE || technique == Technique.ANALYSE || technique == Technique.TRAQUE;
        ServerPlayer target = touches ? withinReach(player, aimedAt) : null;
        boolean throwsMark = voies.getSensorielData().getBranche(1) == Branche.PETITE_ZONE
                && Branche.evolution(voies.getLevel(VoieNinja.SENSORIEL)) >= 2;
        if (touches && target == null && !throwsMark && spell.isBlank()) {
            Messages.say(player, "nobody_within_reach");
            return;
        }
        if (technique == Technique.REPERAGE && !voies.getSensoriel().hasMark() && spell.isBlank()) {
            Messages.say(player, "nobody_marked");
            return;
        }
        if (!Chakra.spend(player, usage.chakra().get())) {
            Messages.say(player, "no_chakra", usage.chakra().get());
            return;
        }

        voies.startCooldown(technique, usage.cooldownSeconds().get());
        if (technique.getVoie() != VoieNinja.INFILTRATION) voies.getInfiltration().onSpell(player);
        if (MagicSpellsCommands.castAs(player, spell)) return;

        if (technique.getVoie() == VoieNinja.INFILTRATION) {
            voies.getInfiltration().vanish(player, technique);
        } else if (!touches) {
            voies.getSensoriel().start(player, technique);
        } else if (target != null) {
            voies.getSensoriel().touch(player, target, technique);
        } else if (throwsMark) {
            MarqueEntity.launch(player, technique);
        }
    }

    /**
     * The player within arm's reach that this one aims at. The client knows best, as the camera can be behind the shoulder
     * of the player, but it is only believed if the target is close and in sight.
     */
    @Nullable
    private static ServerPlayer withinReach(ServerPlayer player, @Nullable Entity aimedAt) {
        int distance = ModCommonConfigs.SENSORIEL.touchDistance.get();
        if (aimedAt instanceof ServerPlayer target && Detection.isDetectable(player, target)
                && player.distanceTo(target) <= distance + 1 && player.hasLineOfSight(target)) {
            return target;
        }
        Vec3 eyes = player.getEyePosition();
        Vec3 reach = player.getLookAngle().scale(distance);
        EntityHitResult hit = ProjectileUtil.getEntityHitResult(player.level(), player, eyes, eyes.add(reach),
                player.getBoundingBox().expandTowards(reach).inflate(1), entity -> Detection.isDetectable(player, entity));
        return hit != null && hit.getEntity() instanceof ServerPlayer target && player.hasLineOfSight(target) ? target : null;
    }

    /** For example "1 h 05", "12 min" or "42 s". */
    public static String duration(long millis) {
        long seconds = (millis + 999) / 1000;
        if (seconds < 60) return seconds + " s";
        long minutes = (seconds + 59) / 60;
        return minutes < 60 ? minutes + " min" : String.format("%d h %02d", minutes / 60, minutes % 60);
    }
}
