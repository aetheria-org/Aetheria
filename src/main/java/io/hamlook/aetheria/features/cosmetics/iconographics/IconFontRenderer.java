package io.hamlook.aetheria.features.cosmetics.iconographics;

import io.hamlook.aetheria.utils.compat.MinecraftCompat;
import io.hamlook.aetheria.utils.compat.TextureCompat;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.settings.GameSettings;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.awt.*;

/**
 * Uses the iconographic ASCII atlas for glyphs it contains and vanilla's
 * ascii.png font for every other character. Minecraft's FontRenderer handles
 * formatting codes, shadows, bidi text, and the width calculations.
 */
public final class IconFontRenderer extends FontRenderer {

    private static final ResourceLocation VANILLA_ASCII =
            new ResourceLocation("textures/font/ascii.png");
    private static final ResourceLocation ICON_ATLAS = IconoGraphic.FONT_RESOURCE;
    private static final int ATLAS_SIZE = 80;
    private static final int CELL_SIZE = 5;
    private static final int CELL_COUNT = ATLAS_SIZE / CELL_SIZE;
    public static final int ICON_ADVANCE = 6;
    private static final int ICON_TOP_OFFSET = 2;
    private static final float FALLBACK_SCALE = CELL_SIZE / 8f;

    public IconFontRenderer() {
        this(MinecraftCompat.getMinecraft().gameSettings,
                MinecraftCompat.getMinecraft().getTextureManager());
    }

    public IconFontRenderer(GameSettings gameSettings, TextureManager textureManager) {
        // Keep the normal atlas as the superclass texture so fallback glyphs
        // continue to use Minecraft's regular font data and rendering path.
        super(gameSettings, VANILLA_ASCII, textureManager, false);
    }

    @Override
    protected float renderDefaultChar(int character, boolean italic) {
        if (!hasIconGlyph(character)) {
            return renderScaledFallback(character, italic, false);
        }

        TextureCompat.bindTexture(ICON_ATLAS);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);

        int cellX = character & (CELL_COUNT - 1);
        int cellY = character / CELL_COUNT;
        float u0 = (float) (cellX * CELL_SIZE) / ATLAS_SIZE;
        float u1 = (float) ((cellX + 1) * CELL_SIZE) / ATLAS_SIZE;
        float v0 = (float) (cellY * CELL_SIZE) / ATLAS_SIZE;
        float v1 = (float) ((cellY + 1) * CELL_SIZE) / ATLAS_SIZE;

        float shear = italic ? 1f : 0f;
        float left = this.posX;
        float right = left + CELL_SIZE;
        float top = this.posY + ICON_TOP_OFFSET;
        float bottom = top + CELL_SIZE;

        // FontRenderer has already applied the current color (including the
        // shadow pass) and italic state before calling this hook.
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2f(u0, v0);
        GL11.glVertex3f(left + shear, top, 0f);
        GL11.glTexCoord2f(u0, v1);
        GL11.glVertex3f(left - shear, bottom, 0f);
        GL11.glTexCoord2f(u1, v1);
        GL11.glVertex3f(right - shear, bottom, 0f);
        GL11.glTexCoord2f(u1, v0);
        GL11.glVertex3f(right + shear, top, 0f);
        GL11.glEnd();

        return ICON_ADVANCE;
    }

    @Override
    protected float renderUnicodeChar(char character, boolean italic) {
        return renderScaledFallback(character, italic, true);
    }

    private float renderScaledFallback(int character, boolean italic, boolean unicode) {
        GL11.glPushMatrix();
        GL11.glTranslatef(this.posX, this.posY + ICON_TOP_OFFSET, 0f);
        GL11.glScalef(FALLBACK_SCALE, FALLBACK_SCALE, 1f);
        GL11.glTranslatef(-this.posX, -this.posY, 0f);

        float advance = unicode
                ? super.renderUnicodeChar((char) character, italic)
                : super.renderDefaultChar(character, italic);

        GL11.glPopMatrix();
        return advance * FALLBACK_SCALE;
    }

    @Override
    public int getCharWidth(char character) {
        if (hasIconGlyph(character)) return ICON_ADVANCE;
        int width = super.getCharWidth(character);
        return width <= 0 ? width : Math.round(width * FALLBACK_SCALE);
    }

    /** Compatibility helper used by the iconographic tooltip. */
    public int drawCenteredString(String text, int xCenter, int yCenter) {
        int width = getStringWidth(text);
        return drawString(text, xCenter - width / 2, yCenter - this.FONT_HEIGHT / 2, 0xFFFFFFFF);
    }

    public int drawCenteredString(String text, int xCenter, int yCenter, Color color) {
        int width = getStringWidth(text);
        return drawString(text, xCenter - width / 2, yCenter - this.FONT_HEIGHT / 2, color.getRGB());
    }

    /** Retains the previous custom-renderer width helper for existing callers. */
    public int getTextWidth(String text) {
        return getStringWidth(text);
    }

    /** The atlas contains '%', '.', '/', '(', ')', ASCII '0'..'z', plus '{', '|', '}', and '~'. */
    private static boolean hasIconGlyph(int character) {
        return character == '.'
                || character == '%'
                || character == '/'
                || (character >= '0' && character <= 'z')
                || (character >= '{' && character <= '~')
                || character == '(' || character == ')';
    }
}
