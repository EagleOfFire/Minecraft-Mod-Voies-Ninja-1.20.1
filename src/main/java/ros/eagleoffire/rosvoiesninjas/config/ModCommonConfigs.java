package ros.eagleoffire.rosvoiesninjas.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.ParsingException;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import net.minecraftforge.common.ForgeConfigSpec.DoubleValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import org.jetbrains.annotations.Nullable;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Balancing values, in config/rosvoiesninjas/rosvoiesninjas-common.toml. The comments of the file are in French.
 * Only the server reads them. /voies_ninjas reload takes the changes of the file into account.
 */
public class ModCommonConfigs {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    /** Comment of every value that the specification does not give. */
    static final String TO_BALANCE = "ABSENT DU CAHIER DES CHARGES, valeur par défaut à équilibrer : ";
    private static final String SPELL = "sort_magicspells : laisser vide pour l'effet du mod. Sinon, nom interne du sort MagicSpells lancé à la place, ";
    private static final String SPELL_AT = SPELL + "à l'endroit du sceau : il faut un sort qui vise un lieu.";
    private static final String SPELL_AS = SPELL + "par le joueur.";

    public static final IntValue MAX_POINTS;

    public static final ConfigValue<String> CAST_AS_COMMAND;
    public static final ConfigValue<String> CAST_AT_COMMAND;
    public static final ConfigValue<String> ADD_CHAKRA_COMMAND;

    public static final IntValue MAX_CARRIED;
    public static final IntValue CHOSEN_TYPES;
    public static final ConfigValue<List<? extends String>> TYPES_FOR_ALL;
    public static final BooleanValue EXPLOSIF_FOR_FUIN_ONLY;

    public static final Map<SceauRank, IntValue> DRAWING_SECONDS;
    public static final DoubleValue HELPER_SPEED;
    public static final IntValue DRAWING_DISTANCE;
    public static final IntValue ABANDONED_SECONDS;

    public static final DoubleValue MINE_ARMING_SECONDS;
    public static final Map<SceauRank, Mine> MINE;

    public static final DoubleValue EXPLOSIF_INCANTATION_SECONDS;
    public static final IntValue EXPLOSIF_MAX_TIMER;
    public static final BooleanValue EXPLOSIF_BREAKS_BLOCKS;
    public static final Map<SceauRank, Explosif> EXPLOSIF;

    public static final IntValue FUMIGENE_TRIGGER_DISTANCE;
    public static final IntValue FUMIGENE_BLINDNESS_SECONDS;
    public static final IntValue FUMIGENE_INVISIBILITY_SECONDS;
    public static final Map<SceauRank, Fumigene> FUMIGENE;

    public static final Map<SceauRank, Chakra> CHAKRA;
    public static final Map<SceauRank, Barriere> BARRIERE;

    public static final InfiltrationConfig INFILTRATION;
    public static final SensorielConfig SENSORIEL;

    public record Mine(DoubleValue triggerSize, DoubleValue blastSize, DoubleValue hearts, IntValue seconds,
                       BooleanValue slowness, ConfigValue<String> spell) { }

    public record Explosif(DoubleValue radius, DoubleValue hearts, DoubleValue blockPower, ConfigValue<String> spell) { }

    public record Fumigene(IntValue width, IntValue height, IntValue seconds, BooleanValue blindsOwner,
                           ConfigValue<String> spell, ConfigValue<String> spellInHand) { }

    public record Chakra(IntValue amount, ConfigValue<String> spell) { }

    public record Barriere(IntValue radius, IntValue seconds, ConfigValue<String> spell) { }

    static {
        BUILDER.comment("Équilibrage des voies ninjas. Seul le fichier du serveur compte.",
                        "Après une modification : /voies_ninjas reload, ou redémarrer le serveur.")
                .push("points");
        MAX_POINTS = BUILDER.comment("Nombre maximum de points d'un joueur, investis ou non.").defineInRange("maximum", 8, 1, 25);
        BUILDER.pop();

        BUILDER.comment("Commandes lancées par la console pour appeler MagicSpells (syntaxe de la version 4.0-Beta-14).",
                        "Elles servent au sceau de stockage de chakra, et aux effets et techniques dont sort_magicspells est rempli.",
                        "Sans MagicSpells sur le serveur, c'est l'effet du mod qui est joué.")
                .push("magicspells");
        CAST_AS_COMMAND = BUILDER.comment("Sort lancé par un joueur. Remplacés : %joueur%, %sort%.")
                .define("sort_par_un_joueur", "ms cast as %joueur% %sort%");
        CAST_AT_COMMAND = BUILDER.comment("Sort lancé à un endroit : il faut un sort qui vise un lieu (targeted location). Remplacés : %sort%, %monde%, %x%, %y%, %z%.")
                .define("sort_a_un_endroit", "ms cast at %sort% %monde% %x% %y% %z%");
        ADD_CHAKRA_COMMAND = BUILDER.comment("Chakra rendu à un joueur. Remplacés : %joueur%, %quantite%.")
                .define("rendre_du_chakra", "ms mana add %joueur% %quantite%");
        BUILDER.pop();

        BUILDER.push("sceaux");
        MAX_CARRIED = BUILDER.comment("Nombre maximum de sceaux sur soi, tous types confondus.").defineInRange("maximum_sur_soi", 3, 1, 64);
        CHOSEN_TYPES = BUILDER.comment("Nombre de types de sceaux qu'un fuin choisit de savoir créer.").defineInRange("types_au_choix", 2, 0, 5);
        TYPES_FOR_ALL = BUILDER.comment("Types que tous les fuin savent créer, sans les choisir : explosif, chakra, barriere, fumigene, mine_chakra.")
                .defineList("types_pour_tous_les_fuin", List.of(SceauType.FUMIGENE.getId()),
                        id -> Arrays.stream(SceauType.values()).anyMatch(type -> type.getId().equals(id)));
        EXPLOSIF_FOR_FUIN_ONLY = BUILDER.comment("Le rang D est ouvert à tous. Vrai : sauf pour le sceau explosif, réservé aux fuin.")
                .define("explosif_reserve_aux_fuin", true);

        BUILDER.comment("Création d'un sceau, dessiné sur un bloc par un ou plusieurs fuin.",
                        TO_BALANCE + "toute la section (les durées sont celles de l'animation d'origine).")
                .push("dessin");
        DRAWING_SECONDS = new EnumMap<>(SceauRank.class);
        for (SceauRank rank : SceauRank.values()) {
            DRAWING_SECONDS.put(rank, BUILDER.defineInRange("secondes_rang_" + rank.getId(), 5 + 5 * rank.getLevel(), 1, 3600));
        }
        HELPER_SPEED = BUILDER.comment("Vitesse ajoutée par chaque fuin en plus : 1.0 = à deux, c'est deux fois plus rapide.").defineInRange("vitesse_par_aide", 1.0, 0, 10);
        DRAWING_DISTANCE = BUILDER.comment("Distance maximale, en blocs, entre le sceau et ceux qui le dessinent.").defineInRange("distance", 6, 2, 32);
        ABANDONED_SECONDS = BUILDER.comment("Un sceau que plus personne ne dessine s'efface après ce délai, en secondes.").defineInRange("secondes_avant_effacement", 30, 1, 3600);
        BUILDER.pop();

        BUILDER.comment("Mine de chakra. Valeurs du cahier des charges.",
                        "zone_declenchement et zone_explosion : largeur en blocs, centrée sur la mine. secondes : durée de la nausée et de la lenteur.",
                        SPELL_AT)
                .push("mine_chakra");
        MINE_ARMING_SECONDS = BUILDER.comment(TO_BALANCE + "secondes entre la pose et l'activation de la mine.").defineInRange("secondes_armement", 1.0, 0, 60);
        double[] trigger = {2, 2, 3, 3, 5}, blast = {3, 5, 5, 7, 15}, mineHearts = {5, 8, 15, 25, 25};
        int[] mineSeconds = {15, 20, 15, 25, 50};
        MINE = perRank(rank -> new Mine(
                BUILDER.defineInRange("zone_declenchement", trigger[rank.ordinal()], 0.5, 32),
                BUILDER.defineInRange("zone_explosion", blast[rank.ordinal()], 0.5, 64),
                BUILDER.defineInRange("coeurs", mineHearts[rank.ordinal()], 0, 1000),
                BUILDER.defineInRange("secondes", mineSeconds[rank.ordinal()], 0, 3600),
                BUILDER.define("lenteur", rank.getLevel() >= 3),
                spell()));
        BUILDER.pop();

        BUILDER.comment("Sceau explosif. Il touche tout le monde, y compris celui qui l'a posé.",
                        TO_BALANCE + "rayon (en blocs), coeurs (au centre, diminue jusqu'au bord) et puissance_terrain (4 = TNT).",
                        SPELL_AT)
                .push("explosif");
        EXPLOSIF_INCANTATION_SECONDS = BUILDER.comment("Secondes d'incantation visible avant l'explosion (cahier des charges : 1).").defineInRange("secondes_incantation", 1.0, 0, 60);
        EXPLOSIF_MAX_TIMER = BUILDER.comment(TO_BALANCE + "minuterie maximale, en secondes.").defineInRange("minuterie_maximum", 300, 0, 3600);
        EXPLOSIF_BREAKS_BLOCKS = BUILDER.comment(TO_BALANCE + "l'explosion casse les blocs.").define("casse_le_terrain", true);
        double[] radius = {3, 4, 5, 6, 8}, explosifHearts = {6, 10, 16, 24, 35};
        EXPLOSIF = perRank(rank -> new Explosif(
                BUILDER.defineInRange("rayon", radius[rank.ordinal()], 0.5, 64),
                BUILDER.defineInRange("coeurs", explosifHearts[rank.ordinal()], 0, 1000),
                BUILDER.defineInRange("puissance_terrain", (double) rank.getLevel(), 0, 20),
                spell()));
        BUILDER.pop();

        BUILDER.comment("Sceau fumigène. Le cahier des charges donne le rang D (5 blocs de large, son utilisateur est aveuglé)",
                        "et 30 secondes pour tous les rangs sauf le S.",
                        TO_BALANCE + "largeur du rang C au rang S, hauteur, durée du rang S.",
                        SPELL_AT,
                        "sort_magicspells_en_main : pareil quand il est activé en main, mais le sort est lancé par le joueur.")
                .push("fumigene");
        FUMIGENE_TRIGGER_DISTANCE = BUILDER.comment("Posé, il s'active quand quelqu'un d'autre que son poseur est à cette distance, en blocs.").defineInRange("distance_declenchement", 2, 1, 16);
        FUMIGENE_BLINDNESS_SECONDS = BUILDER.comment("Secondes de cécité, renouvelées tant qu'on est dans le nuage.").defineInRange("secondes_cecite", 2, 1, 60);
        FUMIGENE_INVISIBILITY_SECONDS = BUILDER.comment(TO_BALANCE + "secondes d'invisibilité de celui qui l'active en main.").defineInRange("secondes_invisibilite", 5, 0, 600);
        int[] width = {5, 7, 9, 11, 15}, height = {3, 3, 4, 4, 5}, smokeSeconds = {30, 30, 30, 30, 60};
        FUMIGENE = perRank(rank -> new Fumigene(
                BUILDER.defineInRange("largeur", width[rank.ordinal()], 1, 64),
                BUILDER.defineInRange("hauteur", height[rank.ordinal()], 1, 32),
                BUILDER.defineInRange("secondes", smokeSeconds[rank.ordinal()], 1, 3600),
                BUILDER.define("aveugle_son_utilisateur", rank == SceauRank.D),
                spell(),
                BUILDER.define("sort_magicspells_en_main", "")));
        BUILDER.pop();

        BUILDER.comment("Sceau de stockage de chakra : rend du chakra à celui qui l'utilise. Le chakra est le mana de MagicSpells.",
                        TO_BALANCE + "chakra (dans MagicSpells, la réserve d'un joueur est de 100 par défaut, voir mana.yml).",
                        SPELL_AS)
                .push("chakra");
        int[] amount = {25, 50, 75, 100, 200};
        CHAKRA = perRank(rank -> new Chakra(BUILDER.defineInRange("chakra", amount[rank.ordinal()], 1, 1_000_000), spell()));
        BUILDER.pop();

        BUILDER.comment("Sceau de barrière : dôme autour de celui qui l'utilise. Personne n'y entre ni n'en sort.",
                        TO_BALANCE + "rayon (en blocs) et secondes.",
                        SPELL_AS)
                .push("barriere");
        int[] domeRadius = {3, 4, 5, 6, 8}, domeSeconds = {10, 15, 20, 30, 45};
        BARRIERE = perRank(rank -> new Barriere(
                BUILDER.defineInRange("rayon", domeRadius[rank.ordinal()], 2, 24),
                BUILDER.defineInRange("secondes", domeSeconds[rank.ordinal()], 1, 3600),
                spell()));
        BUILDER.pop();
        BUILDER.pop();

        INFILTRATION = new InfiltrationConfig(BUILDER);
        SENSORIEL = new SensorielConfig(BUILDER);
    }

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    @Nullable
    private static CommentedFileConfig file;

    /** Called when Forge loads the file, at startup. */
    public static void onLoad(ModConfigEvent.Loading event) {
        if (event.getConfig().getSpec() == SPEC) file = (CommentedFileConfig) event.getConfig().getConfigData();
    }

    /**
     * Reads the file again. Forge watches it, but misses the changes that the system reports several at a time.
     *
     * @throws ParsingException if the file is not valid
     */
    public static void reload() {
        if (file == null) return;
        file.load();
        SPEC.setConfig(file);
    }

    private static ConfigValue<String> spell() {
        return BUILDER.define("sort_magicspells", "");
    }

    /** One section per rank: rang_d to rang_s. */
    private static <T> Map<SceauRank, T> perRank(Function<SceauRank, T> section) {
        Map<SceauRank, T> values = new EnumMap<>(SceauRank.class);
        for (SceauRank rank : SceauRank.values()) {
            BUILDER.push("rang_" + rank.getId());
            values.put(rank, section.apply(rank));
            BUILDER.pop();
        }
        return values;
    }
}
