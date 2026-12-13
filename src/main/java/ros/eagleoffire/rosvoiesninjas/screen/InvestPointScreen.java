package ros.eagleoffire.rosvoiesninjas.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.client.ClientVoiesNinjasData;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.InvestPointC2SPacket;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

/** Asks for a confirmation before investing a point in a path, then goes back to the main menu. */
public class InvestPointScreen extends FullScreenMenu {
    private static final Component TITLE =
            Component.translatable("gui." + ROSVoiesNinjas.MODID + ".invest_point_screen");

    private static final int POPUP_X = 502;
    private static final int POPUP_Y = 342;
    private static final int POPUP_WIDTH = 916;
    private static final int POPUP_HEIGHT = 395;
    private static final int LEVEL_Y = 520;

    // The two answers, with the dark brush strokes around them.
    private static final int ANSWERS_Y = 562;
    private static final int ANSWERS_HEIGHT = 92;
    private static final int YES_X = 682;
    private static final int NO_X = 1045;
    private static final int ANSWER_WIDTH = 196;

    private final Screen parent;
    private final VoieNinja voie;

    public InvestPointScreen(Screen parent, VoieNinja voie) {
        super(TITLE);
        this.parent = parent;
        this.voie = voie;
    }

    @Override
    protected void renderImages(GuiGraphics graphics, double mouseX, double mouseY) {
        blitFullScreen(graphics, ScreensTextures.POPUP_BACKGROUND);
        blitResized(graphics, isOver(YES_X, mouseX, mouseY) ? ScreensTextures.POPUP_YES_SELECTED
                        : isOver(NO_X, mouseX, mouseY) ? ScreensTextures.POPUP_NO_SELECTED
                        : ScreensTextures.POPUP_NEUTRAL,
                POPUP_X, POPUP_Y, POPUP_WIDTH, POPUP_HEIGHT);
        VoiesNinjasScreen.renderPointCounter(graphics);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        int level = ClientVoiesNinjasData.get().getLevel(voie);
        Component change = Component.translatable("gui." + ROSVoiesNinjas.MODID + ".invest.level",
                voie.getDisplayName(), level, Math.min(level + 1, VoieNinja.MAX_LEVEL));
        graphics.drawCenteredString(this.font, change, this.width / 2, LEVEL_Y * this.height / IMAGE_HEIGHT, 0xFFFFFF);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            double imageX = toImageX(mouseX);
            double imageY = toImageY(mouseY);
            if (isOver(YES_X, imageX, imageY)) {
                ModMessages.sendToServer(new InvestPointC2SPacket(voie));
                this.onClose();
                return true;
            }
            if (isOver(NO_X, imageX, imageY)) {
                this.onClose();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private static boolean isOver(int answerX, double imageX, double imageY) {
        return imageX >= answerX && imageX < answerX + ANSWER_WIDTH && imageY >= ANSWERS_Y && imageY < ANSWERS_Y + ANSWERS_HEIGHT;
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
