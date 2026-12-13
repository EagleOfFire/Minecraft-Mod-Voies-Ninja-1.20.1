package ros.eagleoffire.rosvoiesninjas.infiltration;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import ros.eagleoffire.rosvoiesninjas.config.InfiltrationConfig;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.magicspells.Chakra;
import ros.eagleoffire.rosvoiesninjas.magicspells.MagicSpellsCommands;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.HiddenPlayerS2CPacket;
import ros.eagleoffire.rosvoiesninjas.technique.Technique;
import ros.eagleoffire.rosvoiesninjas.utils.Messages;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

/**
 * Hides a player of the infiltration path. Ranks D, C and A hide those who stay crouched, ranks B and S are used from the
 * menu or with a key. One object per player, on the server. Nothing is saved: a death or a disconnection makes them visible.
 */
public class Infiltration {
    private static final int SECOND = 20;

    /** What hides the player, named after the rank of the technique. */
    private enum Mode {
        VISIBLE, D, C, B, A, S;

        private boolean isCrouched() {
            return this == D || this == C || this == A;
        }
    }

    private Mode mode = Mode.VISIBLE;
    /** Ticks since the player is hidden, and ticks left for ranks B and S. */
    private int hiddenTicks;
    private int ticksLeft;
    /** Ticks since the last move of a crouched player, and whether they moved since the last payment. */
    private int stillTicks;
    private boolean walked;
    private Vec3 position = Vec3.ZERO;
    /** The player was already invisible, from a potion for example: that effect is not ours to remove. */
    private boolean otherInvisibility;

    public boolean isHidden() {
        return mode != Mode.VISIBLE;
    }

    public void tick(ServerPlayer player, PlayerVoiesNinjas voies) {
        int level = voies.getLevel(VoieNinja.INFILTRATION);
        if (level == 0 && !isHidden()) return;

        InfiltrationConfig config = ModCommonConfigs.INFILTRATION;
        boolean moved = !player.position().closerThan(position, 0.001);
        position = player.position();
        boolean crouched = player.isCrouching();
        stillTicks = crouched && !moved ? stillTicks + 1 : 0;

        if (!isHidden()) {
            boolean rankA = level >= 4;
            InfiltrationConfig.Still technique = rankA ? config.rankA : config.rankD;
            if (voies.isCamouflageOn() && stillTicks == technique.seconds().get() * SECOND && !player.isSpectator()
                    && !MagicSpellsCommands.castAs(player, technique.spell().get())) {
                this.camouflage(player, rankA ? Mode.A : Mode.D);
            }
            return;
        }

        boolean appears = mode.isCrouched()
                ? !crouched || player.isSprinting() || !voies.isCamouflageOn() || moved && level < 2
                : --ticksLeft <= 0;
        // The effect is gone if the player drank milk, for example.
        if (appears || level == 0 || player.isSpectator() || !player.hasEffect(MobEffects.INVISIBILITY)) {
            this.reveal(player);
            return;
        }

        hiddenTicks++;
        if (!mode.isCrouched()) return;
        if (moved) {
            mode = Mode.C;
            walked = true;
        } else if (mode == Mode.C && level >= 4 && stillTicks >= config.rankA.seconds().get() * SECOND) {
            mode = Mode.A;
        }
        if (hiddenTicks % SECOND == 0 && !this.pay(player)) {
            this.reveal(player);
            Messages.say(player, "no_chakra_left");
        } else if (mode != Mode.A && hiddenTicks % 4 == 0) {
            this.leaveTraces(player);
        }
    }

    private void camouflage(ServerPlayer player, Mode mode) {
        this.mode = mode;
        walked = false;
        otherInvisibility = player.hasEffect(MobEffects.INVISIBILITY);
        if (this.pay(player)) {
            this.announce(player);
        } else {
            this.mode = Mode.VISIBLE;
            Messages.say(player, "no_chakra_left");
        }
    }

    /** Pays for the next second, and makes the effect last until then. */
    private boolean pay(ServerPlayer player) {
        InfiltrationConfig config = ModCommonConfigs.INFILTRATION;
        int chakra = (mode == Mode.A ? config.rankA.chakraPerSecond() : walked ? config.rankC.chakraPerSecond() : config.rankD.chakraPerSecond()).get();
        walked = false;
        if (!Chakra.spend(player, chakra)) return false;
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, 2 * SECOND, 0, false, false, true));
        return true;
    }

    /** Dust of the ground at the feet of the player, which somebody attentive can notice. Rank C leaves less of it. */
    private void leaveTraces(ServerPlayer player) {
        BlockState ground = player.level().getBlockState(player.getOnPos());
        if (ground.getRenderShape() != RenderShape.INVISIBLE) {
            player.serverLevel().sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, ground),
                    player.getX(), player.getY() + 0.1, player.getZ(), mode == Mode.C ? 1 : 5, 0.25, 0.05, 0.25, 0.05);
        }
    }

    /** Ranks B and S: the player vanishes at once, for some time. */
    public void vanish(ServerPlayer player, Technique technique) {
        boolean rankB = technique == Technique.FUITE;
        InfiltrationConfig.Vanished config = rankB ? ModCommonConfigs.INFILTRATION.rankB : ModCommonConfigs.INFILTRATION.rankS;
        int ticks = config.seconds().get() * SECOND;
        if (config.speed().get() > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, config.speed().get() - 1, false, false, true));
        }
        // Rank B only adds its speed to a longer rank S.
        if (mode == Mode.S && ticksLeft > ticks) return;

        if (!isHidden()) otherInvisibility = player.hasEffect(MobEffects.INVISIBILITY);
        mode = rankB ? Mode.B : Mode.S;
        ticksLeft = ticks;
        player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, ticks, 0, false, false, true));
        if (rankB) {
            player.serverLevel().sendParticles(ParticleTypes.POOF, player.getX(), player.getY() + 1, player.getZ(), 15, 0.3, 0.5, 0.3, 0.02);
        }
        this.announce(player);
    }

    private void announce(ServerPlayer player) {
        hiddenTicks = 0;
        ModMessages.sendToTrackers(new HiddenPlayerS2CPacket(player.getUUID(), true), player);
        Messages.say(player, "hidden");
    }

    private void reveal(ServerPlayer player) {
        mode = Mode.VISIBLE;
        stillTicks = 0;
        if (!otherInvisibility) player.removeEffect(MobEffects.INVISIBILITY);
        ModMessages.sendToTrackers(new HiddenPlayerS2CPacket(player.getUUID(), false), player);
        Messages.say(player, "revealed");
    }

    public void onDamage(ServerPlayer player) {
        InfiltrationConfig config = ModCommonConfigs.INFILTRATION;
        boolean reveals = switch (mode) {
            case VISIBLE -> false;
            case D -> config.rankD.damageReveals().get();
            case C -> config.rankC.damageReveals().get();
            case B -> config.rankB.damageReveals().get();
            case A -> config.rankA.damageReveals().get();
            case S -> config.rankS.damageReveals().get();
        };
        if (reveals) this.reveal(player);
    }

    public void onAttack(ServerPlayer player) {
        if (isHidden() && ModCommonConfigs.INFILTRATION.attackReveals.get()) this.reveal(player);
    }

    /** The player cast a spell, or used a technique of another path. */
    public void onSpell(ServerPlayer player) {
        if (isHidden() && ModCommonConfigs.INFILTRATION.spellReveals.get()) this.reveal(player);
    }

    public void onJump(ServerPlayer player) {
        if (mode.isCrouched()) this.reveal(player);
    }

    public void onLogout(ServerPlayer player) {
        if (isHidden()) this.reveal(player);
    }
}
