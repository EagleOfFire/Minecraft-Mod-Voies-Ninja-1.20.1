package ros.eagleoffire.rosvoiesninjas.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

/** Fuinjutsu menu: one column per type of seal. */
public class FuinjutsuScreen extends FullScreenMenu {
    private static final Component TITLE =
            Component.translatable("gui." + ROSVoiesNinjas.MODID + ".fuinjutsu_screen");

    /** The seals from left to right, as in the images. */
    private static final SceauType[] COLUMNS =
            {SceauType.CHAKRA, SceauType.MINE_CHAKRA, SceauType.EXPLOSIF, SceauType.FUMIGENE, SceauType.BARRIERE};

    public FuinjutsuScreen() {
        super(TITLE);
    }

    @Override
    protected void renderImages(GuiGraphics graphics, double mouseX, double mouseY) {
        blitFullScreen(graphics, ScreensTextures.fuinjutsuMenu(typeAt(mouseX)));
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        this.minecraft.setScreen(new SceauScreen(typeAt(toImageX(mouseX))));
        return true;
    }

    private static SceauType typeAt(double imageX) {
        return COLUMNS[columnAt(imageX, COLUMNS.length)];
    }
}
