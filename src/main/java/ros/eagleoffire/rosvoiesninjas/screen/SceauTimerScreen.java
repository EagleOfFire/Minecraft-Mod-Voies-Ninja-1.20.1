package ros.eagleoffire.rosvoiesninjas.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.gui.widget.ForgeSlider;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.client.ClientVoiesNinjasData;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.SetTimerC2SPacket;

/** Sets the timer of the explosive seal in the main hand. */
public class SceauTimerScreen extends FullScreenMenu {
    private static final String KEY = "gui." + ROSVoiesNinjas.MODID + ".sceau.";

    private final int seconds;
    private ForgeSlider slider;

    public SceauTimerScreen(int seconds) {
        super(Component.translatable(KEY + "timer_screen"));
        this.seconds = seconds;
    }

    @Override
    protected void init() {
        super.init();
        double value = this.slider == null ? this.seconds : this.slider.getValue();
        this.slider = this.addRenderableWidget(new ForgeSlider(this.width / 2 - 150, this.height / 2 - 10, 300, 20,
                Component.translatable(KEY + "timer_prefix"), Component.translatable(KEY + "timer_suffix"),
                0, ClientVoiesNinjasData.getMaxTimer(), value, 1, 0, true));
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            ModMessages.sendToServer(new SetTimerC2SPacket(this.slider.getValueInt()));
            this.onClose();
        }).bounds(this.width / 2 - 50, this.height / 2 + 20, 100, 20).build());
    }

    @Override
    protected void renderImages(GuiGraphics graphics, double mouseX, double mouseY) {
        blitFullScreen(graphics, ScreensTextures.POPUP_BACKGROUND);
    }

    @Override
    protected void renderTexts(GuiGraphics graphics, double mouseX, double mouseY) {
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 45, YELLOW);
        graphics.drawCenteredString(this.font, Component.translatable(KEY + "timer_hint"), this.width / 2, this.height / 2 - 28, GREY);
    }
}
