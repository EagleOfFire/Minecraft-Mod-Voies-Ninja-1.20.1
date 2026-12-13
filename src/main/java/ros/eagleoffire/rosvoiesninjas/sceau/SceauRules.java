package ros.eagleoffire.rosvoiesninjas.sceau;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;
import ros.eagleoffire.rosvoiesninjas.items.SceauItem;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

import java.util.EnumSet;

/** Who can use and create seals, and how many a player can carry. Server only: the client does not have the config. */
public class SceauRules {
    /** A fuin is a player with at least one level in Fuinjutsu. */
    public static boolean isFuin(Player player) {
        return PlayerVoiesNinjas.of(player).getLevel(VoieNinja.FUINJUTSU) > 0;
    }

    /** Fuinjutsu level needed to use a seal. Rank D is for everybody, except for the explosive seal, kept for the fuin. */
    public static int requiredLevel(SceauType type, SceauRank rank) {
        boolean forEverybody = rank == SceauRank.D
                && !(type == SceauType.EXPLOSIF && ModCommonConfigs.EXPLOSIF_FOR_FUIN_ONLY.get());
        return forEverybody ? 0 : rank.getLevel();
    }

    /** Everything is allowed in creative mode. */
    public static boolean canUse(Player player, SceauType type, SceauRank rank) {
        return player.getAbilities().instabuild
                || PlayerVoiesNinjas.of(player).getLevel(VoieNinja.FUINJUTSU) >= requiredLevel(type, rank);
    }

    /** Types a player can create: those open to all the fuin, and those they chose. */
    public static EnumSet<SceauType> creatableTypes(PlayerVoiesNinjas voies) {
        EnumSet<SceauType> types = EnumSet.noneOf(SceauType.class);
        if (voies.getLevel(VoieNinja.FUINJUTSU) == 0) return types;

        types.addAll(voies.getChosenSceaux());
        for (SceauType type : SceauType.values()) {
            if (ModCommonConfigs.TYPES_FOR_ALL.get().contains(type.getId())) types.add(type);
        }
        return types;
    }

    /** Number of types a player can still choose. */
    public static int choicesLeft(PlayerVoiesNinjas voies) {
        if (voies.getLevel(VoieNinja.FUINJUTSU) == 0) return 0;
        return Math.max(0, ModCommonConfigs.CHOSEN_TYPES.get() - voies.getChosenSceaux().size());
    }

    public static boolean canCreate(Player player, SceauType type, SceauRank rank) {
        PlayerVoiesNinjas voies = PlayerVoiesNinjas.of(player);
        return voies.getLevel(VoieNinja.FUINJUTSU) >= rank.getLevel() && creatableTypes(voies).contains(type);
    }

    public static boolean canCarryMore(Player player) {
        return player.getAbilities().instabuild || countCarried(player) < ModCommonConfigs.MAX_CARRIED.get();
    }

    private static int countCarried(Player player) {
        Inventory inventory = player.getInventory();
        int count = 0;
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.getItem() instanceof SceauItem) count += stack.getCount();
        }
        return count;
    }

    /** Throws the seals beyond the limit on the ground, wherever they came from: a chest, a command... */
    public static void dropExtra(ServerPlayer player) {
        int extra = player.getAbilities().instabuild ? 0 : countCarried(player) - ModCommonConfigs.MAX_CARRIED.get();
        if (extra <= 0) return;

        Inventory inventory = player.getInventory();
        for (int slot = inventory.getContainerSize() - 1; slot >= 0 && extra > 0; slot--) {
            if (inventory.getItem(slot).getItem() instanceof SceauItem) {
                ItemStack dropped = inventory.removeItem(slot, extra);
                extra -= dropped.getCount();
                player.drop(dropped, false);
            }
        }
        say(player, "sceau_limit", ModCommonConfigs.MAX_CARRIED.get());
    }

    /** Shows message.rosvoiesninjas.{@code key} above the hotbar. */
    public static void say(ServerPlayer player, String key, Object... args) {
        player.displayClientMessage(Component.translatable("message." + ROSVoiesNinjas.MODID + "." + key, args), true);
    }
}
