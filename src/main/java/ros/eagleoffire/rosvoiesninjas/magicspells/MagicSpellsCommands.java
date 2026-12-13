package ros.eagleoffire.rosvoiesninjas.magicspells;

import com.mojang.logging.LogUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs;

import java.util.Locale;

/**
 * Calls MagicSpells through its commands, run by the server console, so that the config can replace an effect of this
 * mod by a spell. MagicSpells is a Bukkit plugin: without a hybrid server, every method returns false and does nothing.
 */
public class MagicSpellsCommands {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Makes the player cast the spell, without cost or cooldown. Returns false if the spell is blank or cannot be cast. */
    public static boolean castAs(ServerPlayer player, String spell) {
        if (spell.isBlank()) return false;
        return run(player.server, ModCommonConfigs.CAST_AS_COMMAND.get()
                .replace("%joueur%", player.getGameProfile().getName())
                .replace("%sort%", quoted(spell)));
    }

    /** Casts the spell at a place. Returns false if the spell is blank or cannot be cast. */
    public static boolean castAt(ServerLevel level, Vec3 pos, String spell) {
        if (spell.isBlank()) return false;
        return run(level.getServer(), ModCommonConfigs.CAST_AT_COMMAND.get()
                .replace("%sort%", quoted(spell))
                .replace("%monde%", bukkitName(level))
                .replace("%x%", number(pos.x)).replace("%y%", number(pos.y)).replace("%z%", number(pos.z)));
    }

    public static boolean addChakra(ServerPlayer player, int amount) {
        return run(player.server, ModCommonConfigs.ADD_CHAKRA_COMMAND.get()
                .replace("%joueur%", player.getGameProfile().getName())
                .replace("%quantite%", String.valueOf(amount)));
    }

    private static boolean run(MinecraftServer server, String command) {
        String root = command.split(" ", 2)[0];
        if (server.getCommands().getDispatcher().getRoot().getChild(root) == null) {
            LOGGER.warn("MagicSpells is not available, cannot run: {}", command);
            return false;
        }
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
        return true;
    }

    private static String quoted(String spell) {
        return spell.contains(" ") ? '"' + spell + '"' : spell;
    }

    private static String number(double value) {
        return String.format(Locale.ROOT, "%.2f", value);
    }

    /**
     * Name that Bukkit gives to the dimension. Each hybrid server has its own rule, such as the name of the folder for
     * Mohist ("DIM-1" for the Nether), so the server itself is asked. Without Bukkit, nothing reads this name.
     */
    private static String bukkitName(ServerLevel level) {
        try {
            Object world = level.getClass().getMethod("getWorld").invoke(level);
            return (String) world.getClass().getMethod("getName").invoke(world);
        } catch (ReflectiveOperationException e) {
            return level.getServer().getWorldData().getLevelName();
        }
    }
}
