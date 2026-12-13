package ros.eagleoffire.rosvoiesninjas.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

import java.util.List;
import java.util.function.Predicate;

import static ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs.TO_BALANCE;

/** Section [infiltration] of the config: one part per rank, as in the specification. */
public class InfiltrationConfig {
    /** Ranks D and A: the player hides by staying still, crouched. */
    public record Still(IntValue seconds, IntValue chakraPerSecond, BooleanValue damageReveals, ConfigValue<String> spell) { }

    /** Rank C: the player stays hidden while walking, crouched. */
    public record Walking(IntValue chakraPerSecond, BooleanValue damageReveals) { }

    /** Ranks B and S: the player vanishes at once, for some time. */
    public record Vanished(IntValue seconds, IntValue speed, BooleanValue damageReveals, Usage usage) { }

    public final BooleanValue spellReveals;
    public final BooleanValue attackReveals;
    public final Still rankD;
    public final Walking rankC;
    public final Vanished rankB;
    public final Still rankA;
    public final Vanished rankS;

    /** Chances, in percent, to reach an infiltration player of level 1 to 5. One list per stage of the sonar and the mark. */
    private final List<ConfigValue<List<Integer>>> reachChances;

    InfiltrationConfig(ForgeConfigSpec.Builder builder) {
        builder.comment("Infiltration. Un joueur caché l'est entièrement : corps, armure, objets en main et pseudo.",
                        "chakra : mana de MagicSpells. Sans MagicSpells, tout est gratuit.",
                        "sort_magicspells : laisser vide pour l'effet du mod. Sinon, nom interne du sort MagicSpells lancé à la place, par le joueur.")
                .push("infiltration");
        spellReveals = builder.comment("Lancer un sort MagicSpells fait réapparaître. Il faut le mod et le plugin Magic Bridge.",
                        "Le cahier des charges ne le dit que pour le rang S, ici c'est pour tous les rangs.")
                .define("lancer_un_sort_revele", true);
        attackReveals = builder.comment(TO_BALANCE + "frapper quelqu'un fait réapparaître.").define("attaquer_revele", true);

        rankD = still(builder, "rang_d", 3, 30,
                "Rang D : accroupi et immobile pendant secondes_immobile, il se camoufle jusqu'à ce qu'il bouge, avec des particules",
                "à ses pieds. Valeurs du cahier des charges.",
                "Attention au chakra : la réserve par défaut de MagicSpells est de 100, de quoi rester camouflé 3 secondes.");
        builder.comment("Rang C : une fois camouflé, il le reste en marchant accroupi. Il réapparaît s'il se lève, court ou saute.",
                        "chakra_par_seconde : pendant qu'il marche. Immobile, c'est celui du rang D. Valeurs du cahier des charges.")
                .push("rang_c");
        rankC = new Walking(builder.defineInRange("chakra_par_seconde", 40, 0, 1_000_000), builder.define("degats_revelent", true));
        builder.pop();
        rankB = vanished(builder, "rang_b", 10, 3, false, 3600,
                "Rang B : il disparaît d'un coup et court plus vite (vitesse : niveau de l'effet, 0 pour aucun).",
                "Valeurs du cahier des charges, sauf chakra et degats_revelent, dont il ne parle pas.");
        rankA = still(builder, "rang_a", 5, 0,
                "Rang A : accroupi et immobile plus longtemps, il disparaît sans particules ni chakra, jusqu'à ce qu'il bouge.",
                "Valeurs du cahier des charges, sauf degats_revelent, dont il ne parle pas.");
        rankS = vanished(builder, "rang_s", 300, 0, true, 7200,
                "Rang S : il disparaît longtemps, sans particules, et se déplace librement.",
                "Valeurs du cahier des charges, sauf chakra, dont il ne parle pas.");

        builder.comment("Chances, en %, que le sonar ou la marque d'un sensoriel touche un joueur en infiltration de niveau 1, 2, 3, 4 et 5.",
                        "Cette résistance est permanente, même quand il n'est pas caché. Valeurs du cahier des charges.")
                .push("resistance");
        Predicate<Object> chances = value -> value instanceof List<?> list && list.size() == VoieNinja.MAX_LEVEL
                && list.stream().allMatch(chance -> chance instanceof Integer percent && percent >= 0 && percent <= 100);
        reachChances = List.of(
                builder.define("sonar_et_marque_1", List.of(80, 50, 15, 0, 0), chances),
                builder.define("sonar_et_marque_2", List.of(100, 80, 55, 15, 0), chances),
                builder.define("sonar_et_marque_3", List.of(100, 100, 80, 65, 50), chances));
        builder.pop();
        builder.pop();
    }

    /** @param stage stage of the sonar or of the mark, from 1 to 3 */
    public int reachChance(int stage, int infiltrationLevel) {
        return infiltrationLevel == 0 ? 100 : reachChances.get(stage - 1).get().get(infiltrationLevel - 1);
    }

    private static Still still(ForgeConfigSpec.Builder builder, String section, int seconds, int chakra, String... comment) {
        builder.comment(comment).push(section);
        Still values = new Still(
                builder.defineInRange("secondes_immobile", seconds, 1, 600),
                builder.defineInRange("chakra_par_seconde", chakra, 0, 1_000_000),
                builder.define("degats_revelent", true),
                builder.define("sort_magicspells", ""));
        builder.pop();
        return values;
    }

    private static Vanished vanished(ForgeConfigSpec.Builder builder, String section, int seconds, int speed,
                                     boolean damageReveals, int cooldown, String... comment) {
        builder.comment(comment).push(section);
        Vanished values = new Vanished(
                builder.defineInRange("secondes", seconds, 1, 1_000_000),
                builder.defineInRange("vitesse", speed, 0, 10),
                builder.define("degats_revelent", damageReveals),
                Usage.define(builder, 0, cooldown));
        builder.pop();
        return values;
    }
}
