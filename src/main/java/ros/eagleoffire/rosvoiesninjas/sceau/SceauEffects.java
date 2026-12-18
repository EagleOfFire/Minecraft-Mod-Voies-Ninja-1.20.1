package ros.eagleoffire.rosvoiesninjas.sceau;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import ros.eagleoffire.rosvoiesninjas.block.DomeBlock;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.entity.custom.NuageFumigeneEntity;
import ros.eagleoffire.rosvoiesninjas.items.SceauItem;
import ros.eagleoffire.rosvoiesninjas.magicspells.MagicSpellsCommands;
import ros.eagleoffire.rosvoiesninjas.utils.Messages;

/** What the seals do when they are used in hand, instead of being stuck on a block. */
public class SceauEffects {
    /** Uses the seal held by the player, if its type works in hand and if the player is allowed to, and uses it up. */
    public static void useInHand(ServerPlayer player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSpectator() || !(stack.getItem() instanceof SceauItem sceau)) return;
        if (!SceauRules.canUse(player, sceau.getType(), sceau.getRank())) {
            Messages.say(player, "sceau_level", SceauRules.requiredLevel(sceau.getType(), sceau.getRank()));
            return;
        }

        boolean used = switch (sceau.getType()) {
            case CHAKRA -> chakra(player, sceau.getRank());
            case BARRIERE -> barriere(player, sceau.getRank());
            case FUMIGENE -> fumigene(player, sceau.getRank());
            default -> false;
        };
        if (used && !player.getAbilities().instabuild) stack.shrink(1);
    }

    /** Chakra is the mana of MagicSpells: without it, there is nothing to give back. */
    private static boolean chakra(ServerPlayer player, SceauRank rank) {
        ModCommonConfigs.Chakra config = ModCommonConfigs.CHAKRA.get(rank);
        if (!MagicSpellsCommands.castAs(player, config.spell().get()) && !MagicSpellsCommands.addChakra(player, config.amount().get())) {
            Messages.say(player, "no_magicspells");
            return false;
        }
        player.level().playSound(null, player.blockPosition(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 1.4F);
        return true;
    }

    private static boolean barriere(ServerPlayer player, SceauRank rank) {
        ModCommonConfigs.Barriere config = ModCommonConfigs.BARRIERE.get(rank);
        if (MagicSpellsCommands.castAs(player, config.spell().get())) return true;

        DomeBlock.raise(player.serverLevel(), player.blockPosition(), rank, config.radius().get(), config.seconds().get() * 20);
        player.level().playSound(null, player.blockPosition(), SoundEvents.BEACON_ACTIVATE, SoundSource.PLAYERS, 1.0F, 1.2F);
        return true;
    }

    private static boolean fumigene(ServerPlayer player, SceauRank rank) {
        ServerLevel level = player.serverLevel();
        if (MagicSpellsCommands.castAs(player, ModCommonConfigs.FUMIGENE.get(rank).spellInHand().get())) return true;

        NuageFumigeneEntity.release(level, player.position(), rank, player.getUUID());
        int invisibility = ModCommonConfigs.FUMIGENE_INVISIBILITY_SECONDS.get() * 20;
        if (invisibility > 0) {
            player.addEffect(new MobEffectInstance(MobEffects.INVISIBILITY, invisibility, 0, false, false));
        }
        return true;
    }
}
