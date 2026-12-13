package ros.eagleoffire.rosvoiesninjas.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.entity.custom.SceauDessinEntity;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.StopDrawingC2SPacket;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

/** Shows the drawing of a seal. The seal progresses on the server as long as this screen is open, for one player or more. */
public class DrawSceauScreen extends FullScreenMenu {
    private static final String KEY = "gui." + ROSVoiesNinjas.MODID + ".sceau.";

    private static final int SCEAU_X = 853;
    private static final int SCEAU_Y = 314;
    private static final int SCEAU_WIDTH = 229;
    private static final int SCEAU_HEIGHT = 443;
    private static final int BAR_X = 660;
    private static final int BAR_Y = 996;
    private static final int BAR_WIDTH = 602;
    private static final int BAR_HEIGHT = 25;
    private static final int HINT_Y = 1036;

    /** On a slow server, the seal can reach the client after the order to open this screen. */
    private static final int MAX_WAIT_TICKS = 60;

    private final int sceauId;
    private boolean sceauSeen;
    private int ticksWaited;

    public DrawSceauScreen(int sceauId) {
        super(Component.translatable(KEY + "drawing_screen"));
        this.sceauId = sceauId;
    }

    @Nullable
    private SceauDessinEntity sceau() {
        return this.minecraft.level != null && this.minecraft.level.getEntity(sceauId) instanceof SceauDessinEntity sceau ? sceau : null;
    }

    /** Closes once the seal is finished, broken or out of sight. */
    @Override
    public void tick() {
        super.tick();
        if (sceau() != null) {
            this.sceauSeen = true;
        } else if (this.sceauSeen || ++this.ticksWaited > MAX_WAIT_TICKS) {
            this.onClose();
        }
    }

    /** One stage per level of the rank, plus one: each appears from top to bottom over the previous one. */
    @Override
    protected void renderImages(GuiGraphics graphics, double mouseX, double mouseY) {
        SceauDessinEntity sceau = sceau();
        if (sceau == null) return;

        SceauType type = sceau.getSceauType();
        double drawn = sceau.getProgress() * (sceau.getRank().getLevel() + 1);
        int stage = (int) drawn;
        blitFullScreen(graphics, ScreensTextures.rankChoice(type, 0));
        if (stage > 0) {
            blitPart(graphics, ScreensTextures.sceauDrawing(type, stage), SCEAU_X, SCEAU_Y, SCEAU_X, SCEAU_Y, SCEAU_WIDTH, SCEAU_HEIGHT);
        }
        blitPart(graphics, ScreensTextures.sceauDrawing(type, stage + 1), SCEAU_X, SCEAU_Y, SCEAU_X, SCEAU_Y, SCEAU_WIDTH, (int) (SCEAU_HEIGHT * (drawn - stage)));
        blitPart(graphics, ScreensTextures.PROGRESS_BAR_EMPTY, BAR_X, BAR_Y, 0, 0, BAR_WIDTH, BAR_HEIGHT);
        blitPart(graphics, ScreensTextures.PROGRESS_BAR_FULL, BAR_X, BAR_Y, 0, 0, (int) (BAR_WIDTH * sceau.getProgress()), BAR_HEIGHT);
    }

    @Override
    protected void renderTexts(GuiGraphics graphics, double mouseX, double mouseY) {
        SceauDessinEntity sceau = sceau();
        if (sceau == null) return;
        Component hint = sceau.getDrawers() > 1
                ? Component.translatable(KEY + "drawing_together", sceau.getDrawers())
                : Component.translatable(KEY + "drawing_alone");
        drawText(graphics, hint, IMAGE_WIDTH / 2, HINT_Y, YELLOW);
    }

    @Override
    public void removed() {
        ModMessages.sendToServer(new StopDrawingC2SPacket(sceauId));
    }
}
