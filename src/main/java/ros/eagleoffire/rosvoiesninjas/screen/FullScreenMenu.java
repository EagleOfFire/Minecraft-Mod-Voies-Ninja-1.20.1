package ros.eagleoffire.rosvoiesninjas.screen;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Base of the menus made of 1920x1080 images stretched to the whole window.
 * Positions are those of the images, whatever the window size and the GUI scale.
 */
public abstract class FullScreenMenu extends Screen {
    protected static final int IMAGE_WIDTH = 1920;
    protected static final int IMAGE_HEIGHT = 1080;

    protected FullScreenMenu(Component title) {
        super(title);
    }

    /** Draws the images of the menu. Everything is in image pixels, the mouse included. */
    protected abstract void renderImages(GuiGraphics graphics, double mouseX, double mouseY);

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.pose().pushPose();
        graphics.pose().scale((float) this.width / IMAGE_WIDTH, (float) this.height / IMAGE_HEIGHT, 1.0F);
        renderImages(graphics, toImageX(mouseX), toImageY(mouseY));
        graphics.pose().popPose();
        RenderSystem.disableBlend();
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    /** Draws a whole 1920x1080 image. */
    protected static void blitFullScreen(GuiGraphics graphics, ResourceLocation texture) {
        blitPart(graphics, texture, 0, 0, 0, 0, IMAGE_WIDTH, IMAGE_HEIGHT);
    }

    /** Draws a part of a 1920x1080 image, without resizing it. */
    protected static void blitPart(GuiGraphics graphics, ResourceLocation texture, int x, int y, int u, int v, int width, int height) {
        graphics.blit(texture, x, y, u, v, width, height, IMAGE_WIDTH, IMAGE_HEIGHT);
    }

    /** Draws a whole image of any size, resized to the given width and height. */
    protected static void blitResized(GuiGraphics graphics, ResourceLocation texture, int x, int y, int width, int height) {
        graphics.blit(texture, x, y, 0, 0, width, height, width, height);
    }

    protected double toImageX(double mouseX) {
        return mouseX * IMAGE_WIDTH / this.width;
    }

    protected double toImageY(double mouseY) {
        return mouseY * IMAGE_HEIGHT / this.height;
    }

    /** Index, from 0, of the column under the mouse when the menu is split into equal columns. */
    protected static int columnAt(double imageX, int columns) {
        return Math.max(0, Math.min(columns - 1, (int) (imageX * columns / IMAGE_WIDTH)));
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
