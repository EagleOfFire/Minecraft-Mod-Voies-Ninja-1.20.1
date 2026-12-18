package ros.eagleoffire.rosvoiesninjas.client.renderer.dome;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import net.minecraft.client.renderer.texture.SimpleTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.Mth;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;

import java.io.IOException;

/** A texture that comes with smaller copies of itself: without them, the thin lines of the glyphs sparkle from a distance. */
class SmoothTexture extends SimpleTexture {
    SmoothTexture(ResourceLocation location) {
        super(location);
    }

    @Override
    public void load(ResourceManager resources) throws IOException {
        NativeImage image = this.getTextureImage(resources).getImage();
        int width = image.getWidth(), height = image.getHeight();
        TextureUtil.prepareImage(this.getId(), Mth.log2(Math.min(width, height)), width, height);
        image.upload(0, 0, 0, 0, 0, width, height, true, true, true, true);
        GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
    }

    /** The render types of the game ask for sharp pixels. */
    @Override
    public void setFilter(boolean blur, boolean mipmap) {
        super.setFilter(true, true);
    }
}
