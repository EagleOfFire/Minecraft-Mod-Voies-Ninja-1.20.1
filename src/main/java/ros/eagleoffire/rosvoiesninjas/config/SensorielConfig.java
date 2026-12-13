package ros.eagleoffire.rosvoiesninjas.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;
import net.minecraftforge.common.ForgeConfigSpec.IntValue;

import java.util.ArrayList;
import java.util.List;

import static ros.eagleoffire.rosvoiesninjas.config.ModCommonConfigs.TO_BALANCE;

/** Section [sensoriel] of the config. */
public class SensorielConfig {
    public record Sonar(IntValue radius, Usage usage) { }

    /** Locating the marked player: the mark itself has its own price. */
    public record Reperage(IntValue radius, IntValue markSeconds, IntValue seconds, Usage usage) { }

    public record Onde(IntValue radius, IntValue seconds, Usage usage) { }

    public record Analyse(BooleanValue showsHealth, BooleanValue showsChakra, BooleanValue showsVoies, Usage usage) { }

    public record Domaine(IntValue radius, IntValue seconds, IntValue chakraPerPlayer, Usage usage) { }

    public record Traque(IntValue radius, IntValue seconds, IntValue chakraPerSecond, Usage usage) { }

    public final IntValue mediumChakra;
    public final IntValue largeChakra;
    public final IntValue hugeChakra;
    public final IntValue namingLevel;
    public final IntValue listedPlayers;
    public final IntValue touchDistance;
    public final IntValue projectileDistance;

    private final List<Sonar> sonars = new ArrayList<>();
    private final List<Reperage> reperages = new ArrayList<>();
    public final Usage marque;
    public final Onde onde;
    public final Analyse analyse;
    public final Domaine domaine;
    public final Traque traque;

    SensorielConfig(ForgeConfigSpec.Builder builder) {
        builder.comment("Sensoriel. Les joueurs en créatif et en spectateur ne sont jamais détectés.",
                        "chakra : mana de MagicSpells, dépensé à chaque utilisation. Sans MagicSpells, tout est gratuit.",
                        "secondes_recharge : temps entre deux utilisations, compté depuis le début de la précédente.",
                        "sort_magicspells : laisser vide pour l'effet du mod. Sinon, nom interne du sort MagicSpells lancé à la place, par le joueur.",
                        TO_BALANCE + "tous les chakra, et les secondes_recharge sauf celles du repérage.")
                .push("sensoriel");
        builder.comment(TO_BALANCE + "chakra à partir duquel une personne détectée est annoncée moyenne, grande ou immense.").push("quantite_de_chakra");
        mediumChakra = builder.defineInRange("moyen", 50, 0, 1_000_000);
        largeChakra = builder.defineInRange("grand", 100, 0, 1_000_000);
        hugeChakra = builder.defineInRange("immense", 150, 0, 1_000_000);
        builder.pop();
        namingLevel = builder.comment("Niveau de sensoriel à partir duquel on peut nommer une présence détectée, d'un clic dans le chat.",
                        "Le cahier des charges le décrit pour tous les sensoriels, puis le cite au sonar 3 : mettre 1 pour l'ouvrir à tous.")
                .defineInRange("niveau_pour_nommer", 5, 1, 5);
        listedPlayers = builder.comment(TO_BALANCE + "le sonar compte tout le monde, mais ne détaille dans le chat que les plus proches.")
                .defineInRange("presences_detaillees", 20, 1, 200);

        builder.comment("Grosse zone, niveaux 1, 3 et 5 : compte les joueurs autour de soi et donne leur distance. Rayons du cahier des charges.").push("sonar");
        int[] sonarRadius = {230, 550, 1200}, sonarChakra = {20, 35, 50}, sonarCooldown = {60, 90, 120};
        for (int i = 0; i < 3; i++) {
            builder.push("sonar_" + (i + 1));
            sonars.add(new Sonar(builder.defineInRange("rayon", sonarRadius[i], 1, 100_000), Usage.define(builder, sonarChakra[i], sonarCooldown[i])));
            builder.pop();
        }
        builder.pop();

        builder.comment("Grosse zone, niveau 2 : une onde part de soi, puis les joueurs touchés brillent, pour soi seul. Rayon du cahier des charges.",
                        TO_BALANCE + "secondes pendant lesquelles ils brillent.")
                .push("onde");
        onde = new Onde(builder.defineInRange("rayon", 25, 1, 256), builder.defineInRange("secondes", 5, 1, 3600), Usage.define(builder, 25, 45));
        builder.pop();

        builder.comment("Grosse zone, niveau 4 : zone fixe, où l'on est seul à voir briller les joueurs. Rayon du cahier des charges.",
                        "chakra : au lancement. chakra_par_joueur : pris chaque seconde, pour chaque joueur présent dans la zone.",
                        TO_BALANCE + "secondes et chakra_par_joueur.")
                .push("domaine");
        domaine = new Domaine(builder.defineInRange("rayon", 80, 1, 256), builder.defineInRange("secondes", 300, 1, 86_400),
                builder.defineInRange("chakra_par_joueur", 3, 0, 1_000_000), Usage.define(builder, 40, 300));
        builder.pop();

        builder.comment("Petite zone, niveaux 1, 3 et 5 : marque la personne visée, à distance_contact. À partir de la marque 2, si personne",
                        "n'est à portée, un projectile part jusqu'à distance_projectile. Il sert aussi pour l'analyse et la traque.",
                        TO_BALANCE + "les deux distances, en blocs.")
                .push("marque");
        touchDistance = builder.defineInRange("distance_contact", 3, 1, 64);
        projectileDistance = builder.defineInRange("distance_projectile", 40, 1, 256);
        marque = Usage.define(builder, 10, 30);
        builder.pop();

        builder.comment("Petite zone : montre la personne marquée, à soi seul. Valeurs du cahier des charges, sauf le chakra.",
                        "secondes_marque : durée de la marque. secondes : durée du repérage.")
                .push("reperage");
        int[] spotRadius = {150, 250, 350}, markSeconds = {180, 240, 300}, spotCooldown = {37, 32, 27};
        for (int i = 0; i < 3; i++) {
            builder.push("marque_" + (i + 1));
            reperages.add(new Reperage(builder.defineInRange("rayon", spotRadius[i], 1, 100_000), builder.defineInRange("secondes_marque", markSeconds[i], 1, 86_400),
                    builder.defineInRange("secondes", 7, 1, 3600), Usage.define(builder, 10, spotCooldown[i])));
            builder.pop();
        }
        builder.pop();

        builder.comment("Petite zone, niveau 2 : donne des informations sur la personne touchée.", TO_BALANCE + "lesquelles.").push("analyse");
        analyse = new Analyse(builder.define("montre_la_vie", true), builder.define("montre_le_chakra", true), builder.define("montre_les_voies", true),
                Usage.define(builder, 20, 60));
        builder.pop();

        builder.comment("Petite zone, niveau 4 : voit en permanence la personne touchée, à soi seul. Rayon du cahier des charges.",
                        "chakra : au lancement. chakra_par_seconde : pris tant que la traque dure.",
                        TO_BALANCE + "secondes et chakra_par_seconde.")
                .push("traque");
        traque = new Traque(builder.defineInRange("rayon", 100, 1, 100_000), builder.defineInRange("secondes", 60, 1, 86_400),
                builder.defineInRange("chakra_par_seconde", 5, 0, 1_000_000), Usage.define(builder, 20, 120));
        builder.pop();
        builder.pop();
    }

    /** @param stage from 1 to 3 */
    public Sonar sonar(int stage) {
        return sonars.get(stage - 1);
    }

    /** @param stage stage of the mark, from 1 to 3 */
    public Reperage reperage(int stage) {
        return reperages.get(stage - 1);
    }
}
