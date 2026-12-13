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

    /** Colors of the texts: something a click does, and something it does not do. */
    protected static final int YELLOW = 0xFFE81F;
    protected static final int GREY = 0x9A93A8;

    private final int clickDelay;
    private int ticksShown;

    protected FullScreenMenu(Component title) {
        this(title, 5);
    }

    /** @param clickDelay ticks during which clicks are ignored: those of a double click on the previous screen must not count here */
    protected FullScreenMenu(Component title, int clickDelay) {
        super(title);
        this.clickDelay = clickDelay;
    }

    /** Draws the images of the menu. Everything is in image pixels, the mouse included. */
    protected abstract void renderImages(GuiGraphics graphics, double mouseX, double mouseY);

    /** Writes the texts of the menu, over the images. The position of the mouse is in image pixels. */
    protected void renderTexts(GuiGraphics graphics, double mouseX, double mouseY) {
    }

    /** Handles a left click, at a position in image pixels. */
    protected void click(double imageX, double imageY) {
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
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        double imageX = toImageX(mouseX);
        double imageY = toImageY(mouseY);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        graphics.pose().pushPose();
        graphics.pose().scale((float) this.width / IMAGE_WIDTH, (float) this.height / IMAGE_HEIGHT, 1.0F);
        renderImages(graphics, imageX, imageY);
        graphics.pose().popPose();
        RenderSystem.disableBlend();
        renderTexts(graphics, imageX, imageY);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.ticksShown < this.clickDelay || super.mouseClicked(mouseX, mouseY, button)) return true;
        if (button != 0) return false;
        click(toImageX(mouseX), toImageY(mouseY));
        return true;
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

    /** Writes a centered line. Its position is in image pixels, its size is that of the other texts of the game. */
    protected void drawText(GuiGraphics graphics, Component text, int imageX, int imageY, int color) {
        graphics.drawCenteredString(this.font, text, imageX * this.width / IMAGE_WIDTH, imageY * this.height / IMAGE_HEIGHT, color);
    }

    private double toImageX(double mouseX) {
        return mouseX * IMAGE_WIDTH / this.width;
    }

    private double toImageY(double mouseY) {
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
