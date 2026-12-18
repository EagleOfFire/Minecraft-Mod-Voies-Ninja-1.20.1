package ros.eagleoffire.rosvoiesninjas.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.ParsingException;
import com.mojang.logging.LogUtils;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.EnumValue;
import net.minecraftforge.fml.config.ConfigTracker;
import org.slf4j.Logger;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;

/** Display settings of each player, in config/rosvoiesninjas/rosvoiesninjas-client.toml. The comments of the file are in French. */
public class ModClientConfigs {
    public static final String FILE = ROSVoiesNinjas.MODID + "/" + ROSVoiesNinjas.MODID + "-client.toml";

    /** How the dome of a barrier seal is drawn. */
    public enum DomeStyle { AUTO, SIMPLE, BLOCS }

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final EnumValue<DomeStyle> DOME_STYLE;

    static {
        BUILDER.comment("Affichage du dôme des sceaux de barrière. Chaque joueur règle le sien, rien ne change pour les autres.",
                        "Après une modification : F3 + T dans le jeu, ou relancer le jeu.")
                .push("barriere");
        DOME_STYLE = BUILDER.comment(
                        "AUTO : sphère lisse avec tous ses effets. Pendant qu'un pack de shaders d'Oculus est actif, c'est la version SIMPLE.",
                        "SIMPLE : sphère sans shader, plus légère : ni éclairs, ni disparition par plaques.",
                        "BLOCS : les blocs qui arrêtent les joueurs et les projectiles, pour le débogage.")
                .defineEnum("rendu", DomeStyle.AUTO);
        BUILDER.pop();
    }

    public static final ForgeConfigSpec SPEC = BUILDER.build();

    /** Reads the file again. Forge watches it, but misses most changes: those that the system reports several at a time. */
    public static void reload() {
        if (!(ConfigTracker.INSTANCE.fileMap().get(FILE).getConfigData() instanceof CommentedFileConfig file)) return;
        try {
            file.load();
            SPEC.setConfig(file);
        } catch (ParsingException e) {
            LOGGER.error("{} is not valid: the previous settings stay", FILE, e);
        }
    }

    /** A dedicated server never loads this file: for it, the blocks are invisible. */
    public static boolean showsDomeBlocks() {
        return SPEC.isLoaded() && DOME_STYLE.get() == DomeStyle.BLOCS;
    }
}
