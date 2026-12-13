package ros.eagleoffire.rosvoiesninjas.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.client.ClientVoiesNinjasData;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.ChooseSceauC2SPacket;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

/**
 * Fuinjutsu menu: one column per type of seal. A click on a type the player can create leads to the choice of the rank.
 * A fuin first chooses the types they will be able to create.
 */
public class FuinjutsuScreen extends FullScreenMenu {
    private static final Component TITLE =
            Component.translatable("gui." + ROSVoiesNinjas.MODID + ".fuinjutsu_screen");
    private static final String SCEAU = "gui." + ROSVoiesNinjas.MODID + ".sceau.";

    /** The seals from left to right, as in the images, and the middle of each one. */
    private static final SceauType[] COLUMNS =
            {SceauType.CHAKRA, SceauType.MINE_CHAKRA, SceauType.EXPLOSIF, SceauType.FUMIGENE, SceauType.BARRIERE};
    private static final int[] CENTERS = {262, 613, 964, 1307, 1652};
    private static final int HINT_Y = 890;
    private static final int CHOICES_Y = 255;

    public FuinjutsuScreen() {
        super(TITLE);
    }

    @Override
    protected void renderImages(GuiGraphics graphics, double mouseX, double mouseY) {
        blitFullScreen(graphics, ScreensTextures.fuinjutsuMenu(COLUMNS[columnAt(mouseX, COLUMNS.length)]));
    }

    @Override
    protected void renderTexts(GuiGraphics graphics, double mouseX, double mouseY) {
        int choicesLeft = ClientVoiesNinjasData.getSceauChoicesLeft();
        if (choicesLeft > 0) {
            drawText(graphics, Component.translatable(SCEAU + "choices_left", choicesLeft), IMAGE_WIDTH / 2, CHOICES_Y, YELLOW);
        }

        int column = columnAt(mouseX, COLUMNS.length);
        boolean fuin = ClientVoiesNinjasData.get().getLevel(VoieNinja.FUINJUTSU) > 0;
        boolean creatable = ClientVoiesNinjasData.getCreatableSceaux().contains(COLUMNS[column]);
        String hint = !fuin ? "not_fuin" : creatable ? "create" : choicesLeft > 0 ? "choose" : "not_chosen";
        drawText(graphics, Component.translatable(SCEAU + hint), CENTERS[column], HINT_Y, creatable || choicesLeft > 0 ? YELLOW : GREY);
    }

    @Override
    protected void click(double imageX, double imageY) {
        SceauType type = COLUMNS[columnAt(imageX, COLUMNS.length)];
        if (ClientVoiesNinjasData.getCreatableSceaux().contains(type)) {
            this.minecraft.setScreen(new SceauScreen(type));
        } else if (ClientVoiesNinjasData.getSceauChoicesLeft() > 0) {
            this.minecraft.setScreen(new ConfirmChoiceScreen(this, type.getDisplayName(),
                    () -> ModMessages.sendToServer(new ChooseSceauC2SPacket(type))));
        }
    }
}
