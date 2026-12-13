package ros.eagleoffire.rosvoiesninjas.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;
import ros.eagleoffire.rosvoiesninjas.ROSVoiesNinjas;
import ros.eagleoffire.rosvoiesninjas.networking.ModMessages;
import ros.eagleoffire.rosvoiesninjas.networking.packet.NameSignatureC2SPacket;
import ros.eagleoffire.rosvoiesninjas.sensoriel.Signature;

/** Asks for the name of somebody detected: it replaces their bar code from then on. Left empty, the bar code comes back. */
public class NameSignatureScreen extends FullScreenMenu {
    private static final String KEY = "gui." + ROSVoiesNinjas.MODID + ".signature_screen";

    private final int signature;
    private EditBox name;

    public NameSignatureScreen(int signature) {
        super(Component.translatable(KEY));
        this.signature = signature;
    }

    @Override
    protected void init() {
        super.init();
        String typed = this.name == null ? "" : this.name.getValue();
        this.name = this.addRenderableWidget(new EditBox(this.font, this.width / 2 - 100, this.height / 2 - 5, 200, 20, this.title));
        this.name.setMaxLength(NameSignatureC2SPacket.MAX_LENGTH);
        this.name.setValue(typed);
        this.setInitialFocus(this.name);
        this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> this.validate())
                .bounds(this.width / 2 - 50, this.height / 2 + 25, 100, 20).build());
    }

    private void validate() {
        ModMessages.sendToServer(new NameSignatureC2SPacket(signature, this.name.getValue()));
        this.onClose();
    }

    @Override
    public void tick() {
        super.tick();
        this.name.tick();
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ENTER || keyCode == GLFW.GLFW_KEY_KP_ENTER) {
            this.validate();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    protected void renderImages(GuiGraphics graphics, double mouseX, double mouseY) {
        blitFullScreen(graphics, ScreensTextures.POPUP_BACKGROUND);
    }

    @Override
    protected void renderTexts(GuiGraphics graphics, double mouseX, double mouseY) {
        graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 50, YELLOW);
        graphics.drawCenteredString(this.font, Signature.barCode(signature), this.width / 2, this.height / 2 - 35, 0x55FFFF);
        graphics.drawCenteredString(this.font, Component.translatable(KEY + ".hint"), this.width / 2, this.height / 2 - 20, GREY);
    }
}
