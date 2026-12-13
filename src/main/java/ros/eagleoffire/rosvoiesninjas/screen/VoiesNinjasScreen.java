package ros.eagleoffire.rosvoiesninjas.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.client.ClientVoiesNinjasData;
import ros.eagleoffire.rosvoiesninjas.voies.PlayerVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

/** Main menu: one column per path, with its level. A click on a column offers to invest a point in the path. */
public class VoiesNinjasScreen extends FullScreenMenu {
    private static final Component TITLE =
            Component.translatable("gui." + ROSVoiesNinjas.MODID + ".voies_ninjas_screen");
    private static final String INVEST = "gui." + ROSVoiesNinjas.MODID + ".invest";

    // The circles are already in the background: the filled ones are drawn over them, at the same size.
    private static final int CIRCLES_X = 87;
    private static final int CIRCLES_Y = 676;
    private static final int CIRCLES_WIDTH = 363;
    private static final int CIRCLES_HEIGHT = 109;
    private static final int COLUMN_SPACING = 347;

    private static final int FIRST_COLUMN_CENTER_X = 266;
    private static final int HINT_Y = 948;

    private static final int COUNTER_X = 886;
    private static final int COUNTER_Y = 1003;
    private static final int COUNTER_WIDTH = 148;
    private static final int COUNTER_HEIGHT = 67;
    private static final int NUMBER_CENTER_X = 993;
    private static final int NUMBER_Y = 1014;
    private static final int DIGIT_HEIGHT = 45;
    /** Width of the images of the digits 0 to 9, all about 428 pixels high. */
    private static final int[] DIGIT_IMAGE_WIDTHS = {341, 323, 350, 278, 309, 240, 315, 300, 257, 240};
    private static final int DIGIT_IMAGE_HEIGHT = 428;

    /** Waits half a second: the answers of the confirmation are above the columns, a few fast clicks would spend two points. */
    public VoiesNinjasScreen() {
        super(TITLE, 10);
    }

    @Override
    protected void renderImages(GuiGraphics graphics, double mouseX, double mouseY) {
        PlayerVoiesNinjas voies = ClientVoiesNinjasData.get();
        blitFullScreen(graphics, ScreensTextures.mainMenu(voieAt(mouseX)));
        for (VoieNinja voie : VoieNinja.values()) {
            int level = voies.getLevel(voie);
            if (level > 0) {
                blitResized(graphics, ScreensTextures.levelCircles(level),
                        CIRCLES_X + voie.ordinal() * COLUMN_SPACING, CIRCLES_Y, CIRCLES_WIDTH, CIRCLES_HEIGHT);
            }
        }
        renderPointCounter(graphics);
    }

    /** Number of points left to spend, at the bottom of the screen. */
    static void renderPointCounter(GuiGraphics graphics) {
        blitResized(graphics, ScreensTextures.TOKEN_COUNTER, COUNTER_X, COUNTER_Y, COUNTER_WIDTH, COUNTER_HEIGHT);
        int[] digits = String.valueOf(ClientVoiesNinjasData.get().getAvailablePoints()).chars().map(c -> c - '0').toArray();
        int x = NUMBER_CENTER_X;
        for (int digit : digits) x -= digitWidth(digit) / 2;
        for (int digit : digits) {
            blitResized(graphics, ScreensTextures.digit(digit), x, NUMBER_Y, digitWidth(digit), DIGIT_HEIGHT);
            x += digitWidth(digit);
        }
    }

    private static int digitWidth(int digit) {
        return DIGIT_IMAGE_WIDTHS[digit] * DIGIT_HEIGHT / DIGIT_IMAGE_HEIGHT;
    }

    /** What a click does, or why it does nothing, under the button of the path. */
    @Override
    protected void renderTexts(GuiGraphics graphics, double mouseX, double mouseY) {
        PlayerVoiesNinjas voies = ClientVoiesNinjasData.get();
        VoieNinja voie = voieAt(mouseX);
        boolean canInvest = voies.canInvest(voie);
        boolean maxLevel = voies.getLevel(voie) == VoieNinja.MAX_LEVEL;
        Component hint = Component.translatable(canInvest ? INVEST : maxLevel ? INVEST + ".max_level" : INVEST + ".no_point");
        drawText(graphics, hint, FIRST_COLUMN_CENTER_X + voie.ordinal() * COLUMN_SPACING, HINT_Y, canInvest ? YELLOW : GREY);
    }

    @Override
    protected void click(double imageX, double imageY) {
        VoieNinja voie = voieAt(imageX);
        if (ClientVoiesNinjasData.get().canInvest(voie)) {
            this.minecraft.setScreen(new InvestPointScreen(this, voie));
        }
    }

    private static VoieNinja voieAt(double imageX) {
        return VoieNinja.values()[columnAt(imageX, VoieNinja.values().length)];
    }
}
