package ros.eagleoffire.rosvoiesninjas.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.ChooseSceauC2SPacket;
import ros.eagleoffire.rosvoiesninjas.sceau.SceauType;

/** Asks for a confirmation before choosing, for good, a type of seal to create. */
public class ChooseSceauScreen extends FullScreenMenu {
    private static final String KEY = "gui." + ROSVoiesNinjas.MODID + ".sceau.";

    private final Screen parent;
    private final SceauType type;

    public ChooseSceauScreen(Screen parent, SceauType type) {
        super(Component.translatable(KEY + "choose_screen", type.getDisplayName()));
        this.parent = parent;
        this.type = type;
    }

    @Override
    protected void init() {
        super.init();
        int y = this.height / 2 + 15;
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_YES, button -> {
            ModMessages.sendToServer(new ChooseSceauC2SPacket(type));
            this.onClose();
        }).bounds(this.width / 2 - 105, y, 100, 20).build());
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_NO, button -> this.onClose()).bounds(this.width / 2 + 5, y, 100, 20).build());
    }

    @Override
    protected void renderImages(GuiGraphics graphics, double mouseX, double mouseY) {
        blitFullScreen(graphics, ScreensTextures.POPUP_BACKGROUND);
    }

    @Override
    protected void renderTexts(GuiGraphics graphics, double mouseX, double mouseY) {
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 30, YELLOW);
        graphics.drawCenteredString(this.font, Component.translatable(KEY + "choose_final"), this.width / 2, this.height / 2 - 12, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
