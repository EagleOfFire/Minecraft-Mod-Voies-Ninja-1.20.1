package ros.eagleoffire.rosvoiesninjas.sensoriel;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.config.SensorielConfig;
import ros.eagleoffire.rosvoiesninjas.magicspells.Chakra;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.SensedPlayersS2CPacket;
import ros.eagleoffire.rosvoiesninjas.networking.packet.WaveS2CPacket;
import ros.eagleoffire.rosvoiesninjas.technique.Technique;
import ros.eagleoffire.rosvoiesninjas.technique.Techniques;
import ros.eagleoffire.rosvoiesninjas.utils.Messages;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

import java.util.HashSet;
import java.util.List;
import java.util.OptionalInt;
import java.util.Set;
import java.util.UUID;

/**
 * The sensory techniques of a player, and what they have under way: a mark, a zone... One object per player, on the server.
 * Nothing is saved: it ends with a death or a disconnection.
 */
public class Sensoriel {
    private static final int SECOND = 20;
    /** Ticks between two updates of the people that the player sees. */
    private static final int REFRESH = 10;
    private static final int SONAR_WAVE = 15;

    /** Signatures shown to the player: those they can name. */
    private final Set<Integer> seen = new HashSet<>();

    @Nullable
    private UUID marked;
    private int markTicks;
    private int reperageTicks;

    @Nullable
    private UUID hunted;
    private int huntTicks;

    private Vec3 zoneCenter = Vec3.ZERO;
    @Nullable
    private ResourceKey<Level> zoneDimension;
    private int zoneTicks;

    /** Center of the wave of Onde, and ticks before it reaches its limit. */
    private Vec3 waveCenter = Vec3.ZERO;
    private int waveTicks;

    public boolean hasMark() {
        return markTicks > 0;
    }

    public boolean hasSeen(int signature) {
        return seen.contains(signature);
    }

    /** Techniques that last, and that a second use stops. */
    public boolean isActive(Technique technique) {
        return technique == Technique.DOMAINE && zoneTicks > 0 || technique == Technique.TRAQUE && huntTicks > 0;
    }

    public void stop(ServerPlayer player, Technique technique) {
        if (technique == Technique.DOMAINE) zoneTicks = 0;
        if (technique == Technique.TRAQUE) huntTicks = 0;
        Messages.say(player, "technique_over", technique.getDisplayName());
        ModMessages.sync(player);
    }

    /** Techniques used on oneself. The others touch somebody, see {@link #touch}. */
    public void start(ServerPlayer player, Technique technique) {
        SensorielConfig config = ModCommonConfigs.SENSORIEL;
        player.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 0.6F);
        switch (technique) {
            case SONAR -> this.sonar(player);
            case REPERAGE -> {
                reperageTicks = config.reperage(this.stage(player)).seconds().get() * SECOND;
                if (!this.isWithin(player, marked, config.reperage(this.stage(player)).radius().get())) Messages.say(player, "mark_out_of_reach");
            }
            case ONDE -> {
                waveCenter = player.position();
                waveTicks = config.onde.radius().get();
                ModMessages.sendToTrackers(new WaveS2CPacket(waveCenter, waveTicks), player);
            }
            case DOMAINE -> {
                zoneCenter = player.position();
                zoneDimension = player.level().dimension();
                zoneTicks = config.domaine.seconds().get() * SECOND;
            }
            default -> throw new IllegalArgumentException(technique.getId());
        }
    }

    private int stage(ServerPlayer player) {
        return Branche.evolution(PlayerVoiesNinjas.of(player).getLevel(VoieNinja.SENSORIEL));
    }

    private void sonar(ServerPlayer player) {
        int radius = ModCommonConfigs.SENSORIEL.sonar(this.stage(player)).radius().get();
        List<ServerPlayer> found = Detection.playersAround(player, player.serverLevel(), player.position(), radius).stream()
                .filter(target -> Detection.reaches(this.stage(player), target)).toList();

        ModMessages.sendToPlayer(new WaveS2CPacket(player.position(), SONAR_WAVE), player);
        player.sendSystemMessage(text("sonar", found.size(), radius));
        found.stream().limit(ModCommonConfigs.SENSORIEL.listedPlayers.get()).forEach(target -> {
            MutableComponent line = Component.literal("  ").append(this.identity(player, target))
                    .append(text("distance", Math.round(player.distanceTo(target))));
            Chakra.get(target).ifPresent(chakra -> line.append(text("chakra", this.quantity(chakra))));
            player.sendSystemMessage(line);
        });
    }

    /** The bar code of somebody, or the name that the player gave to it. */
    private Component identity(ServerPlayer player, ServerPlayer target) {
        PlayerVoiesNinjas voies = PlayerVoiesNinjas.of(player);
        // An infiltration player leaves a new trace every time: naming it is of no use.
        int signature = Detection.isInfiltrator(target)
                ? player.getRandom().nextInt() : PlayerVoiesNinjas.of(target).getSensorielData().getSignature();
        seen.add(signature);
        int namingLevel = ModCommonConfigs.SENSORIEL.namingLevel.get();
        return Signature.toComponent(signature, voies.getSensorielData().getName(signature),
                voies.getLevel(VoieNinja.SENSORIEL) >= namingLevel ? 0 : namingLevel);
    }

    private Component quantity(int chakra) {
        SensorielConfig config = ModCommonConfigs.SENSORIEL;
        return text("chakra." + (chakra >= config.hugeChakra.get() ? "immense" : chakra >= config.largeChakra.get() ? "grand"
                : chakra >= config.mediumChakra.get() ? "moyen" : "faible"));
    }

    /** The player touched somebody, with the hand or with a projectile. */
    public void touch(ServerPlayer player, ServerPlayer target, Technique technique) {
        player.playNotifySound(SoundEvents.AMETHYST_BLOCK_RESONATE, SoundSource.PLAYERS, 1.0F, 1.2F);
        boolean reached = technique == Technique.MARQUE ? Detection.reaches(this.stage(player), target) : Detection.outranks(player, target);
        if (!reached) {
            Messages.say(player, "target_escapes");
            return;
        }
        switch (technique) {
            case MARQUE -> {
                marked = target.getUUID();
                markTicks = ModCommonConfigs.SENSORIEL.reperage(this.stage(player)).markSeconds().get() * SECOND;
                Messages.say(player, "marked", Techniques.duration(markTicks * 50L));
            }
            case ANALYSE -> this.analyse(player, target);
            case TRAQUE -> {
                hunted = target.getUUID();
                huntTicks = ModCommonConfigs.SENSORIEL.traque.seconds().get() * SECOND;
            }
            default -> throw new IllegalArgumentException(technique.getId());
        }
    }

    private void analyse(ServerPlayer player, ServerPlayer target) {
        SensorielConfig.Analyse config = ModCommonConfigs.SENSORIEL.analyse;
        player.sendSystemMessage(text("analyse", this.identity(player, target)));
        if (config.showsHealth().get()) {
            player.sendSystemMessage(text("analyse.vie", Math.round(target.getHealth()) / 2.0F, Math.round(target.getMaxHealth()) / 2.0F));
        }
        OptionalInt chakra = Chakra.get(target);
        if (config.showsChakra().get() && chakra.isPresent()) {
            player.sendSystemMessage(text("analyse.chakra", chakra.getAsInt(), this.quantity(chakra.getAsInt())));
        }
        if (config.showsVoies().get()) {
            PlayerVoiesNinjas voies = PlayerVoiesNinjas.of(target);
            MutableComponent levels = Component.empty();
            for (VoieNinja voie : VoieNinja.values()) {
                if (voies.getLevel(voie) == 0) continue;
                if (!levels.getSiblings().isEmpty()) levels.append(", ");
                levels.append(voie.getDisplayName()).append(" " + voies.getLevel(voie));
            }
            player.sendSystemMessage(text("analyse.voies", levels.getSiblings().isEmpty() ? text("analyse.aucune") : levels));
        }
    }

    public void tick(ServerPlayer player) {
        SensorielConfig config = ModCommonConfigs.SENSORIEL;
        boolean refresh = player.tickCount % REFRESH == 0;
        boolean second = player.tickCount % SECOND == 0;

        if (markTicks > 0) markTicks--;
        if (reperageTicks > 0) {
            reperageTicks--;
            if (refresh) this.showIfWithin(player, marked, config.reperage(this.stage(player)).radius().get(), reperageTicks);
        }
        if (waveTicks > 0 && --waveTicks == 0) {
            int radius = config.onde.radius().get();
            this.show(player, this.seenAround(player, player.serverLevel(), waveCenter, radius), config.onde.seconds().get() * SECOND, false);
        }
        if (huntTicks > 0) {
            if (refresh) this.showIfWithin(player, hunted, config.traque.radius().get(), huntTicks);
            if (--huntTicks == 0) {
                this.stop(player, Technique.TRAQUE);
            } else if (second) {
                this.payFor(player, Technique.TRAQUE, config.traque.chakraPerSecond().get());
            }
        }
        if (zoneTicks > 0) {
            if (--zoneTicks == 0) {
                this.stop(player, Technique.DOMAINE);
            } else if (refresh) {
                this.watchZone(player, config.domaine, second);
            }
        }
    }

    private void watchZone(ServerPlayer player, SensorielConfig.Domaine config, boolean second) {
        ServerLevel level = player.server.getLevel(zoneDimension);
        List<ServerPlayer> inside = level == null ? List.of() : this.seenAround(player, level, zoneCenter, config.radius().get());
        if (player.level() == level) this.show(player, inside, Math.min(2 * REFRESH, zoneTicks), false);
        if (second) {
            Messages.say(player, "domaine", inside.size());
            this.payFor(player, Technique.DOMAINE, inside.size() * config.chakraPerPlayer().get());
        }
    }

    private void payFor(ServerPlayer player, Technique technique, int chakra) {
        if (Chakra.spend(player, chakra)) return;
        this.stop(player, technique);
        Messages.say(player, "no_chakra_left");
    }

    private List<ServerPlayer> seenAround(ServerPlayer player, ServerLevel level, Vec3 center, int radius) {
        return Detection.playersAround(player, level, center, radius).stream().filter(target -> Detection.outranks(player, target)).toList();
    }

    private boolean isWithin(ServerPlayer player, @Nullable UUID target, int radius) {
        return target != null && player.serverLevel().getPlayerByUUID(target) instanceof ServerPlayer found
                && Detection.isDetectable(player, found) && player.position().closerThan(found.position(), radius);
    }

    /** Shows somebody until a little after the next update, but not after the end of the technique. */
    private void showIfWithin(ServerPlayer player, @Nullable UUID target, int radius, int ticksLeft) {
        if (this.isWithin(player, target, radius)) {
            this.show(player, List.of((ServerPlayer) player.serverLevel().getPlayerByUUID(target)), Math.min(2 * REFRESH, ticksLeft), true);
        }
    }

    /** Makes the client of the player, and nobody else, highlight these people. */
    private void show(ServerPlayer player, List<ServerPlayer> people, int ticks, boolean withDistance) {
        if (!people.isEmpty()) ModMessages.sendToPlayer(new SensedPlayersS2CPacket(people, ticks, withDistance), player);
    }

    private static MutableComponent text(String key, Object... args) {
        return Component.translatable("sensoriel." + ROSVoiesNinjas.MODID + "." + key, args);
    }
}
