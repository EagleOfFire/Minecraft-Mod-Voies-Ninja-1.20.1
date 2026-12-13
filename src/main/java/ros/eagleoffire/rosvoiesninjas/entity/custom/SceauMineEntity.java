package ros.eagleoffire.rosvoiesninjas.entity.custom;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.joml.Vector3f;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.entity.ModDamageTypes;
import ros.eagleoffire.rosvoiesninjas.magicspells.MagicSpellsCommands;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

/** A chakra mine: it hurts and disorients those around it, but never its owner nor the terrain. */
public class SceauMineEntity extends SceauPiegeEntity {
    private static final DustParticleOptions BLUE_DUST = new DustParticleOptions(new Vector3f(0.2F, 0.6F, 1.0F), 1.5F);

    private final ModCommonConfigs.Mine config;

    public SceauMineEntity(EntityType<? extends SceauEntity> entityType, Level level, SceauRank rank) {
        super(entityType, level, SceauType.MINE_CHAKRA, rank);
        this.config = ModCommonConfigs.MINE.get(rank);
    }

    @Override
    protected double triggerSize() {
        return config.triggerSize().get();
    }

    @Override
    protected int armingTicks() {
        return (int) (ModCommonConfigs.MINE_ARMING_SECONDS.get() * 20);
    }

    @Override
    protected void goOff(ServerLevel level) {
        if (MagicSpellsCommands.castAt(level, this.position(), config.spell().get())) return;

        double size = config.blastSize().get();
        int ticks = config.seconds().get() * 20;
        DamageSource damage = ModDamageTypes.source(ModDamageTypes.MINE_CHAKRA, this, this.getOwner());
        for (LivingEntity target : this.targets(size)) {
            target.addEffect(new MobEffectInstance(MobEffects.CONFUSION, ticks));
            if (config.slowness().get()) {
                target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, ticks));
            }
            target.hurt(damage, (float) (config.hearts().get() * 2));
        }

        int particles = (int) (10 * size);
        level.sendParticles(BLUE_DUST, this.getX(), this.getY(), this.getZ(), 3 * particles, size / 4, size / 8, size / 4, 0);
        level.sendParticles(ParticleTypes.SOUL_FIRE_FLAME, this.getX(), this.getY(), this.getZ(), particles, 0.1, 0.1, 0.1, size / 40);
        this.playSound(SoundEvents.GENERIC_EXPLODE, 1.0F, 1.5F);
    }
}
