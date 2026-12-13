package ros.eagleoffire.rosvoiesninjas.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.client.ClientVoiesNinjasData;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

/** Choice of the rank of a seal: the ranks above the player's Fuinjutsu level are locked. */
public class SceauScreen extends FullScreenMenu {
    /** Top left corner of the highlight of each rank, from D to S. */
    private static final int[][] HIGHLIGHTS = {{1216, 366}, {1067, 707}, {564, 707}, {410, 371}, {814, 27}};
    private static final int HIGHLIGHT_SIZE = 300;

    private static final int SCEAU_X = 853;
    private static final int SCEAU_Y = 314;
    private static final int SCEAU_WIDTH = 229;
    private static final int SCEAU_HEIGHT = 443;
    private static final int BAR_X = 660;
    private static final int BAR_Y = 996;
    private static final int BAR_WIDTH = 602;
    private static final int BAR_HEIGHT = 25;

    /** A seal is drawn in stages of 5 seconds: two for rank D, up to six for rank S. */
    private static final int STAGE_TICKS = 100;

    private final SceauType type;
    /** Rank of the seal being drawn, null while the player chooses. */
    @Nullable
    private SceauRank drawnRank;
    private int drawingTicks;

    public SceauScreen(SceauType type) {
        super(Component.translatable("gui." + ROSVoiesNinjas.MODID + ".sceau_" + type.getId() + "_screen"));
        this.type = type;
    }

    /**
     * Plays the drawing of a seal, then closes the screen.
     * Nothing calls it yet: clicks on the ranks stay disabled until the server has the rules of seal creation
     * (two types per player, three seals at most).
     */
    public void startDrawing(SceauRank rank) {
        if (this.drawnRank != null) return;
        this.drawnRank = rank;
        this.drawingTicks = 0;
    }

    private static int drawingDuration(SceauRank rank) {
        return (rank.getLevel() + 1) * STAGE_TICKS;
    }

    @Override
    public void tick() {
        if (this.drawnRank != null && ++this.drawingTicks >= drawingDuration(this.drawnRank)) {
            this.onClose();
        }
    }

    @Override
    protected void renderImages(GuiGraphics graphics, double mouseX, double mouseY) {
        if (this.drawnRank != null) {
            renderDrawing(graphics, this.drawnRank);
            return;
        }
        int level = ClientVoiesNinjasData.get().getLevel(VoieNinja.FUINJUTSU);
        blitFullScreen(graphics, ScreensTextures.rankChoice(type, level));
        SceauRank rank = rankAt(mouseX, mouseY);
        if (rank.getLevel() <= level) {
            int[] corner = HIGHLIGHTS[rank.ordinal()];
            blitPart(graphics, ScreensTextures.rankSelected(rank), corner[0], corner[1], 0, 0, HIGHLIGHT_SIZE, HIGHLIGHT_SIZE);
        }
    }

    /** The current stage appears from top to bottom over the previous one, while the bar fills up. */
    private void renderDrawing(GuiGraphics graphics, SceauRank rank) {
        int stage = this.drawingTicks / STAGE_TICKS;
        int revealed = SCEAU_HEIGHT * (this.drawingTicks % STAGE_TICKS) / STAGE_TICKS;
        blitFullScreen(graphics, ScreensTextures.rankChoice(type, 0));
        if (stage > 0) {
            blitPart(graphics, ScreensTextures.sceauDrawing(type, stage), SCEAU_X, SCEAU_Y, SCEAU_X, SCEAU_Y, SCEAU_WIDTH, SCEAU_HEIGHT);
        }
        blitPart(graphics, ScreensTextures.sceauDrawing(type, stage + 1), SCEAU_X, SCEAU_Y, SCEAU_X, SCEAU_Y, SCEAU_WIDTH, revealed);
        blitPart(graphics, ScreensTextures.PROGRESS_BAR_EMPTY, BAR_X, BAR_Y, 0, 0, BAR_WIDTH, BAR_HEIGHT);
        blitPart(graphics, ScreensTextures.PROGRESS_BAR_FULL, BAR_X, BAR_Y, 0, 0, BAR_WIDTH * this.drawingTicks / drawingDuration(rank), BAR_HEIGHT);
    }

    /** The rank whose medallion is the closest to the mouse. */
    private static SceauRank rankAt(double imageX, double imageY) {
        SceauRank closest = SceauRank.D;
        double closestDistance = Double.MAX_VALUE;
        for (SceauRank rank : SceauRank.values()) {
            int[] corner = HIGHLIGHTS[rank.ordinal()];
            double distance = Math.hypot(corner[0] + HIGHLIGHT_SIZE / 2.0 - imageX, corner[1] + HIGHLIGHT_SIZE / 2.0 - imageY);
            if (distance < closestDistance) {
                closest = rank;
                closestDistance = distance;
            }
        }
        return closest;
    }
}
