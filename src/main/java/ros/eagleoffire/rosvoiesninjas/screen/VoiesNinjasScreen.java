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
    private static final int DIGIT_CENTER_X = 993;
    private static final int DIGIT_Y = 1014;
    private static final int DIGIT_HEIGHT = 45;
    /** Width of the images of the digits 0 to 9, all about 428 pixels high. One digit is enough for 8 points at most. */
    private static final int[] DIGIT_IMAGE_WIDTHS = {341, 323, 350, 278, 309, 240, 315, 300, 257, 240};
    private static final int DIGIT_IMAGE_HEIGHT = 428;

    /** Half a second. */
    private static final int CLICK_DELAY = 10;
    private int ticksShown;

    public VoiesNinjasScreen() {
        super(TITLE);
    }

    @Override
    protected void init() {
        super.init();
        this.ticksShown = 0;
    }

    @Override
    public void tick() {
        this.ticksShown++;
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
        int points = ClientVoiesNinjasData.get().getAvailablePoints();
        int width = DIGIT_IMAGE_WIDTHS[points] * DIGIT_HEIGHT / DIGIT_IMAGE_HEIGHT;
        blitResized(graphics, ScreensTextures.digit(points), DIGIT_CENTER_X - width / 2, DIGIT_Y, width, DIGIT_HEIGHT);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);

        // What a click does, or why it does nothing, under the button of the path.
        PlayerVoiesNinjas voies = ClientVoiesNinjasData.get();
        VoieNinja voie = voieAt(toImageX(mouseX));
        boolean maxLevel = voies.getLevel(voie) == VoieNinja.MAX_LEVEL;
        Component hint = Component.translatable(voies.canInvest(voie) ? INVEST : maxLevel ? INVEST + ".max_level" : INVEST + ".no_point");
        int centerX = (FIRST_COLUMN_CENTER_X + voie.ordinal() * COLUMN_SPACING) * this.width / IMAGE_WIDTH;
        graphics.drawCenteredString(this.font, hint, centerX, HINT_Y * this.height / IMAGE_HEIGHT, voies.canInvest(voie) ? 0xFFE81F : 0x9A93A8);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // The answers of the confirmation are above the columns: without a delay, a double click on "OUI"
        // would open it again for another path, and one more click would spend another point.
        if (this.ticksShown < CLICK_DELAY) return true;

        VoieNinja voie = voieAt(toImageX(mouseX));
        if (button == 0 && ClientVoiesNinjasData.get().canInvest(voie)) {
            this.minecraft.setScreen(new InvestPointScreen(this, voie));
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private static VoieNinja voieAt(double imageX) {
        return VoieNinja.values()[columnAt(imageX, VoieNinja.values().length)];
    }
}
