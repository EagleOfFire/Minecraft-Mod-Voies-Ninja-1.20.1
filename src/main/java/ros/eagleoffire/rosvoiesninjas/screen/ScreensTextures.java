package ros.eagleoffire.rosvoiesninjas.screen;

import net.minecraft.resources.ResourceLocation;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

/** Images of the menus, all in textures/gui. */
public class ScreensTextures {
    public static final ResourceLocation TOKEN_COUNTER = gui("tokenvoieninjas");
    public static final ResourceLocation POPUP_BACKGROUND = gui("popup/popup_mainmenu_shadowed");
    public static final ResourceLocation POPUP_NEUTRAL = gui("popup/popup_neutral");
    public static final ResourceLocation POPUP_YES_SELECTED = gui("popup/popup_yes_selected");
    public static final ResourceLocation POPUP_NO_SELECTED = gui("popup/popup_no_selected");
    public static final ResourceLocation PROGRESS_BAR_EMPTY = gui("menuaddition/barre_interface");
    public static final ResourceLocation PROGRESS_BAR_FULL = gui("menuaddition/barre_interface_remplie");

    private static ResourceLocation gui(String name) {
        return new ResourceLocation(ROSVoiesNinjas.MODID, "textures/gui/" + name + ".png");
    }

    /** Main menu with one path highlighted. */
    public static ResourceLocation mainMenu(VoieNinja selected) {
        return gui("voiesninjasmenuprincipal/voie_ninja_main_menu_" + selected.getId() + "_selected");
    }

    /** The five circles below a path, filled up to the level (1 to 5). */
    public static ResourceLocation levelCircles(int level) {
        return gui("voiesninjasmenuprincipal/voie_ninja_container_elipse_" + level + "_5");
    }

    public static ResourceLocation digit(int digit) {
        return gui("number/number" + digit);
    }

    /** Fuinjutsu menu with one seal highlighted. */
    public static ResourceLocation fuinjutsuMenu(SceauType selected) {
        String name = switch (selected) {
            case CHAKRA -> "stockage_chakra";
            case MINE_CHAKRA -> "mine_chakraique";
            default -> selected.getId();
        };
        return gui("fuinjutsumenu/fuinjutsu_menu_" + name + "_selected");
    }

    /** Choice of the rank of a seal, with the ranks above the Fuinjutsu level locked (0: all of them). */
    public static ResourceLocation rankChoice(SceauType type, int level) {
        String folder = sceauFolder(type);
        return level == 0
                ? gui(folder + "/transition/" + folder + "_niv0")
                : gui(folder + "/screen_choix_niveau_sceau_" + type.getId() + "_niv" + level);
    }

    public static ResourceLocation rankSelected(SceauRank rank) {
        return gui("menuaddition/" + rank.getLevel() + "_selected");
    }

    /** The seal at one stage of its drawing, from 1 to 6. */
    public static ResourceLocation sceauDrawing(SceauType type, int stage) {
        String folder = sceauFolder(type);
        return gui(folder + "/transition/" + folder + "_niv" + stage + "_sceau");
    }

    private static String sceauFolder(SceauType type) {
        return switch (type) {
            case EXPLOSIF -> "explosion";
            case MINE_CHAKRA -> "minechakra";
            default -> type.getId();
        };
    }
}
