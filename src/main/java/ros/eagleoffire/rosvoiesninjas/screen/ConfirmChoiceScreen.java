package ros.eagleoffire.rosvoiesninjas.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;

/** Asks for a confirmation before a choice that the player cannot take back, then returns to the previous screen. */
public class ConfirmChoiceScreen extends FullScreenMenu {
    private static final Component FINAL = Component.translatable("gui." + ROSVoiesNinjas.MODID + ".choice_final");

    private final Screen parent;
    private final Runnable onYes;

    /** @param choice name of what the player chooses */
    public ConfirmChoiceScreen(Screen parent, Component choice, Runnable onYes) {
        super(Component.translatable("gui." + ROSVoiesNinjas.MODID + ".choice_screen", choice));
        this.parent = parent;
        this.onYes = onYes;
    }

    @Override
    protected void init() {
        super.init();
        int y = this.height / 2 + 15;
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_YES, button -> {
            onYes.run();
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
        graphics.drawCenteredString(this.font, FINAL, this.width / 2, this.height / 2 - 12, 0xFFFFFF);
    }

    @Override
    public void onClose() {
        this.minecraft.setScreen(parent);
    }
}
