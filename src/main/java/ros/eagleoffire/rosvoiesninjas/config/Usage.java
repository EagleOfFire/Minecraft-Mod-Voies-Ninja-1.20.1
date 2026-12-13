package ros.eagleoffire.rosvoiesninjas.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

/** What every technique has in the config: its price, the time before the next use, and the spell that can replace it. */
public record Usage(IntValue chakra, IntValue cooldownSeconds, ConfigValue<String> spell) {
    static Usage define(ForgeConfigSpec.Builder builder, int chakra, int cooldownSeconds) {
        return new Usage(
                builder.defineInRange("chakra", chakra, 0, 1_000_000),
                builder.defineInRange("secondes_recharge", cooldownSeconds, 0, 1_000_000),
                builder.define("sort_magicspells", ""));
    }
}
