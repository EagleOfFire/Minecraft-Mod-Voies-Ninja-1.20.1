package ros.eagleoffire.rosvoiesninjas.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.client.ClientVoiesNinjasData;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.StartDrawingC2SPacket;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauRank;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;
import ros.eagleoffire.rosvoiesninjas.voies.VoieNinja;

/** Choice of the rank of the seal to create: the ranks above the player's Fuinjutsu level are locked. */
public class SceauScreen extends FullScreenMenu {
    /** Top left corner of the highlight of each rank, from D to S. */
    private static final int[][] HIGHLIGHTS = {{1216, 366}, {1067, 707}, {564, 707}, {410, 371}, {814, 27}};
    private static final int HIGHLIGHT_SIZE = 300;
    private static final int HINT_Y = 28;

    private final SceauType type;

    public SceauScreen(SceauType type) {
        super(type.getDisplayName());
        this.type = type;
    }

    private static boolean isUnlocked(SceauRank rank) {
        return rank.getLevel() <= ClientVoiesNinjasData.get().getLevel(VoieNinja.FUINJUTSU);
    }

    @Override
    protected void renderImages(GuiGraphics graphics, double mouseX, double mouseY) {
        blitFullScreen(graphics, ScreensTextures.rankChoice(type, ClientVoiesNinjasData.get().getLevel(VoieNinja.FUINJUTSU)));
        SceauRank rank = rankAt(mouseX, mouseY);
        if (isUnlocked(rank)) {
            int[] corner = HIGHLIGHTS[rank.ordinal()];
            blitPart(graphics, ScreensTextures.rankSelected(rank), corner[0], corner[1], 0, 0, HIGHLIGHT_SIZE, HIGHLIGHT_SIZE);
        }
    }

    @Override
    protected void renderTexts(GuiGraphics graphics, double mouseX, double mouseY) {
        drawText(graphics, Component.translatable("gui." + ROSVoiesNinjas.MODID + ".sceau.where"), IMAGE_WIDTH / 2, HINT_Y, YELLOW);
    }

    /** The server answers by opening the drawing screen, or says above the hotbar why it cannot. */
    @Override
    protected void click(double imageX, double imageY) {
        SceauRank rank = rankAt(imageX, imageY);
        if (isUnlocked(rank)) {
            ModMessages.sendToServer(new StartDrawingC2SPacket(type, rank));
            this.onClose();
        }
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
