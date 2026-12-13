package ros.eagleoffire.rosvoiesninjas.magicspells;

import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.OptionalInt;

/**
 * The chakra of the players, which is the mana of MagicSpells.
 * A mod cannot load the classes of a Bukkit plugin, so everything goes through reflection, starting from the player.
 * Its commands would do the same, but they write in the console, and a hidden player pays every second.
 */
public class Chakra {
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Set at the first failure, so that the log is not filled every second. */
    private static boolean broken;

    /** @return empty if there is no chakra on this server */
    public static OptionalInt get(ServerPlayer player) {
        try {
            Object mana = manaHandler(player);
            return mana == null ? OptionalInt.empty() : OptionalInt.of((int) method(mana, "getMana").invoke(mana, bukkit(player)));
        } catch (ReflectiveOperationException e) {
            return unavailable(e);
        }
    }

    /**
     * Takes chakra from the player. Everything is free in creative mode, and on a server without chakra.
     *
     * @return false, with nothing taken, if the player does not have enough
     */
    public static boolean spend(ServerPlayer player, int amount) {
        if (amount == 0 || player.getAbilities().instabuild) return true;
        OptionalInt chakra = get(player);
        if (chakra.isEmpty()) return true;
        if (chakra.getAsInt() < amount) return false;
        try {
            Object mana = manaHandler(player);
            Method remove = method(mana, "removeMana");
            Object reason = Arrays.stream(remove.getParameterTypes()[2].getEnumConstants())
                    .filter(value -> value.toString().equals("SPELL_COST")).findFirst().orElseThrow(NoSuchFieldException::new);
            remove.invoke(mana, bukkit(player), amount, reason);
        } catch (ReflectiveOperationException e) {
            unavailable(e);
        }
        return true;
    }

    /** @return null if the server is not a hybrid, or if MagicSpells or its mana are off */
    @Nullable
    private static Object manaHandler(ServerPlayer player) throws ReflectiveOperationException {
        if (broken) return null;
        Object bukkitPlayer = bukkit(player);
        if (bukkitPlayer == null) return null;
        Object server = method(bukkitPlayer, "getServer").invoke(bukkitPlayer);
        Object plugins = method(server, "getPluginManager").invoke(server);
        Object magicSpells = method(plugins, "getPlugin").invoke(plugins, "MagicSpells");
        return magicSpells == null ? null : method(magicSpells, "getManaHandler").invoke(null);
    }

    /** The player as Bukkit sees them, null if the server is not a hybrid. */
    @Nullable
    private static Object bukkit(ServerPlayer player) throws ReflectiveOperationException {
        for (Method method : ServerPlayer.class.getMethods()) {
            if (method.getName().equals("getBukkitEntity")) return method.invoke(player);
        }
        return null;
    }

    private static Method method(Object owner, String name) throws NoSuchMethodException {
        return Arrays.stream(owner.getClass().getMethods()).filter(method -> method.getName().equals(name)).findFirst()
                .orElseThrow(() -> new NoSuchMethodException(owner.getClass().getName() + "." + name));
    }

    private static OptionalInt unavailable(ReflectiveOperationException e) {
        broken = true;
        LOGGER.error("Cannot reach the mana of MagicSpells: the techniques are free until the next restart", e);
        return OptionalInt.empty();
    }
}
