package io.hamlook.aetheria.utils.render;

import io.hamlook.aetheria.utils.compat.GlStateManagerCompat;
import io.hamlook.aetheria.utils.compat.MinecraftCompat;
import io.hamlook.aetheria.utils.compat.TessellatorCompat;
import io.hamlook.aetheria.utils.compat.VertexBuilder;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import io.hamlook.aetheria.utils.compat.DrawContextUtils;

import java.awt.*;

//#if MC >= 1.21
//$$ import net.minecraft.util.Identifier;
//#endif

public class NineSliceUtils {

    public static void draw(ResourceLocation texture, int x, int y, int w, int h, int cornerSize, int texSize) {
        //#if MC < 1.21
        MinecraftCompat.getMinecraft().getTextureManager().bindTexture(texture);
        GlStateManagerCompat.enableTexture2D();
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.color(1f, 1f, 1f, 1f);

        float c = cornerSize / (float) texSize;
        float m = 1f - c;

        int x2 = x + cornerSize, x3 = x + w - cornerSize;
        int y2 = y + cornerSize, y3 = y + h - cornerSize;

        VertexBuilder vb = TessellatorCompat.beginDraw(TessellatorCompat.QUADS, TessellatorCompat.POSITION_TEX);

        // top-left corner
        drawQuad(vb, x,  y,  x2,  y2,  0, 0, c, c);
        // top-right corner
        drawQuad(vb, x3, y,  x+w, y2,  m, 0, 1, c);
        // bottom-left corner
        drawQuad(vb, x,  y3, x2,  y+h, 0, m, c, 1);
        // bottom-right corner
        drawQuad(vb, x3, y3, x+w, y+h, m, m, 1, 1);
        // top edge
        drawQuad(vb, x2, y,  x3,  y2,  c, 0, m, c);
        // bottom edge
        drawQuad(vb, x2, y3, x3,  y+h, c, m, m, 1);
        // left edge
        drawQuad(vb, x,  y2, x2,  y3,  0, c, c, m);
        // right edge
        drawQuad(vb, x3, y2, x+w, y3,  m, c, 1, m);
        // center
        drawQuad(vb, x2, y2, x3,  y3,  c, c, m, m);

        vb.draw();
        GlStateManagerCompat.disableBlend();
        //#else
        //$$ drawNineRegions(texture, x, y, w, h, cornerSize, texSize);
        //#endif
    }

    public static void draw(ResourceLocation texture, int x, int y, int w, int h, int cornerSize, int texSize, Color tint) {
        //#if MC < 1.21
        MinecraftCompat.getMinecraft().getTextureManager().bindTexture(texture);
        GlStateManagerCompat.enableTexture2D();
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.color(
                tint.getRed() / 255f,
                tint.getGreen() / 255f,
                tint.getBlue() / 255f,
                tint.getAlpha() / 255f
        );

        float c = cornerSize / (float) texSize;
        float m = 1f - c;

        int x2 = x + cornerSize, x3 = x + w - cornerSize;
        int y2 = y + cornerSize, y3 = y + h - cornerSize;

        VertexBuilder vb = TessellatorCompat.beginDraw(TessellatorCompat.QUADS, TessellatorCompat.POSITION_TEX);

        // top-left corner
        drawQuad(vb, x,  y,  x2,  y2,  0, 0, c, c);
        // top-right corner
        drawQuad(vb, x3, y,  x+w, y2,  m, 0, 1, c);
        // bottom-left corner
        drawQuad(vb, x,  y3, x2,  y+h, 0, m, c, 1);
        // bottom-right corner
        drawQuad(vb, x3, y3, x+w, y+h, m, m, 1, 1);
        // top edge
        drawQuad(vb, x2, y,  x3,  y2,  c, 0, m, c);
        // bottom edge
        drawQuad(vb, x2, y3, x3,  y+h, c, m, m, 1);
        // left edge
        drawQuad(vb, x,  y2, x2,  y3,  0, c, c, m);
        // right edge
        drawQuad(vb, x3, y2, x+w, y3,  m, c, 1, m);
        // center
        drawQuad(vb, x2, y2, x3,  y3,  c, c, m, m);

        vb.draw();
        GlStateManagerCompat.color(1f, 1f, 1f, 1f);
        GlStateManagerCompat.disableBlend();
        //#else
        //$$ DrawContextUtils.flushIfPresent();
        //$$ GlStateManagerCompat.enableBlend();
        //$$ GlStateManagerCompat.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        //$$ GlStateManagerCompat.color(
        //$$         tint.getRed() / 255f, tint.getGreen() / 255f,
        //$$         tint.getBlue() / 255f, tint.getAlpha() / 255f);
        //$$ try {
        //$$     drawNineRegions(texture, x, y, w, h, cornerSize, texSize);
        //$$ } finally {
        //$$     GlStateManagerCompat.color(1f, 1f, 1f, 1f);
        //$$     GlStateManagerCompat.disableBlend();
        //$$ }
        //#endif
    }

    public static void drawHorizontalThreeSlice(
            ResourceLocation texture, int x, int y, int width, int height,
            int capWidth, int textureWidth, int textureHeight
    ) {
        drawHorizontalThreeSlice(texture, x, y, width, height, capWidth,
                textureWidth, textureHeight, Color.WHITE);
    }

    public static void drawHorizontalThreeSlice(
            ResourceLocation texture, int x, int y, int width, int height,
            int capWidth, int textureWidth, int textureHeight, Color tint
    ) {
        if (width <= 0 || height <= 0 || capWidth <= 0 || textureWidth <= 0 || textureHeight <= 0) return;
        if (tint == null) tint = Color.WHITE;

        int sourceCap = Math.min(capWidth, textureWidth / 2);
        int destinationCap = Math.min(sourceCap, width / 2);
        float capU = (float) sourceCap / textureWidth;
        float rightU = 1f - capU;
        float red = tint.getRed() / 255f;
        float green = tint.getGreen() / 255f;
        float blue = tint.getBlue() / 255f;
        float alpha = tint.getAlpha() / 255f;

        //#if MC < 1.21
        MinecraftCompat.getMinecraft().getTextureManager().bindTexture(texture);
        GlStateManagerCompat.enableTexture2D();
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.color(red, green, blue, alpha);

        VertexBuilder vb = TessellatorCompat.beginDraw(
                TessellatorCompat.QUADS, TessellatorCompat.POSITION_TEX
        );
        drawQuad(vb, x, y, x + destinationCap, y + height,
                0f, 0f, capU, 1f);
        drawQuad(vb, x + destinationCap, y, x + width - destinationCap, y + height,
                capU, 0f, rightU, 1f);
        drawQuad(vb, x + width - destinationCap, y, x + width, y + height,
                rightU, 0f, 1f, 1f);
        vb.draw();

        GlStateManagerCompat.color(1f, 1f, 1f, 1f);
        GlStateManagerCompat.disableBlend();
        //#else
        //$$ DrawContextUtils.flushIfPresent();
        //$$ GlStateManagerCompat.enableBlend();
        //$$ GlStateManagerCompat.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        //$$ GlStateManagerCompat.color(red, green, blue, alpha);
        //$$ try {
        //$$     drawHorizontalThreeSliceModern(texture, x, y, width, height, sourceCap, destinationCap, textureWidth, textureHeight);
        //$$ } finally {
        //$$     GlStateManagerCompat.color(1f, 1f, 1f, 1f);
        //$$     GlStateManagerCompat.disableBlend();
        //$$ }
        //#endif
    }

    //#if MC < 1.21
    //#else
    //$$ private static void drawHorizontalThreeSliceModern(Identifier texture, int x, int y, int width, int height, int sourceCap, int destinationCap, int textureWidth, int textureHeight) {
    //$$     int middleWidth = textureWidth - sourceCap * 2;
    //$$     DrawContextUtils.drawTexturedRegion(texture, x, y, destinationCap, height,
    //$$             0f, 0f, sourceCap, textureHeight,
    //$$             textureWidth, textureHeight);
    //$$     DrawContextUtils.drawTexturedRegion(texture, x + destinationCap, y, width - destinationCap * 2, height,
    //$$             sourceCap, 0f, middleWidth, textureHeight,
    //$$             textureWidth, textureHeight);
    //$$     DrawContextUtils.drawTexturedRegion(texture, x + width - destinationCap, y, destinationCap, height,
    //$$             textureWidth - sourceCap, 0f, sourceCap, textureHeight,
    //$$             textureWidth, textureHeight);
    //$$ }
    //#endif

    private static void drawQuad(VertexBuilder vb,
                                 int x1, int y1, int x2, int y2,
                                 float u1, float v1, float u2, float v2) {
        vb.pos(x1, y2, 0).tex(u1, v2).endVertex();
        vb.pos(x2, y2, 0).tex(u2, v2).endVertex();
        vb.pos(x2, y1, 0).tex(u2, v1).endVertex();
        vb.pos(x1, y1, 0).tex(u1, v1).endVertex();
    }
    private static void drawQuad(VertexBuilder vb,
                                 int x1, int y1, int x2, int y2,
                                 float u1, float v1, float u2, float v2,
                                 float r, float g, float b, float a) {
        vb.pos(x1, y2, 0).tex(u1, v2).color(r, g, b, a).endVertex();
        vb.pos(x2, y2, 0).tex(u2, v2).color(r, g, b, a).endVertex();
        vb.pos(x2, y1, 0).tex(u2, v1).color(r, g, b, a).endVertex();
        vb.pos(x1, y1, 0).tex(u1, v1).color(r, g, b, a).endVertex();
    }

    public static void draw(ResourceLocation texture, int x, int y, int w, int h, int cornerSize, int texSize, boolean hovered) {
        //#if MC < 1.21
        MinecraftCompat.getMinecraft().getTextureManager().bindTexture(texture);
        GlStateManagerCompat.enableTexture2D();
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, 1, 0);

        // Calculate hover color components
        float r = hovered ? 0.7f : 1.0f;
        float g = hovered ? 0.7f : 1.0f;
        float b = hovered ? 0.7f : 1.0f;
        float a = hovered ? 0.7f : 1.0f;

        GlStateManagerCompat.color(r, g, b, a);

        float c = cornerSize / (float) texSize;
        float m = 1f - c;

        int x2 = x + cornerSize, x3 = x + w - cornerSize;
        int y2 = y + cornerSize, y3 = y + h - cornerSize;

        VertexBuilder vb = TessellatorCompat.beginDraw(TessellatorCompat.QUADS, TessellatorCompat.POSITION_TEX_COLOR);

        // top-left corner
        drawQuad(vb, x,  y,  x2,  y2,  0, 0, c, c, r, g, b, a);
        // top-right corner
        drawQuad(vb, x3, y,  x+w, y2,  m, 0, 1, c, r, g, b, a);
        // bottom-left corner
        drawQuad(vb, x,  y3, x2,  y+h, 0, m, c, 1, r, g, b, a);
        // bottom-right corner
        drawQuad(vb, x3, y3, x+w, y+h, m, m, 1, 1, r, g, b, a);
        // top edge
        drawQuad(vb, x2, y,  x3,  y2,  c, 0, m, c, r, g, b, a);
        // bottom edge
        drawQuad(vb, x2, y3, x3,  y+h, c, m, m, 1, r, g, b, a);
        // left edge
        drawQuad(vb, x,  y2, x2,  y3,  0, c, c, m, r, g, b, a);
        // right edge
        drawQuad(vb, x3, y2, x+w, y3,  m, c, 1, m, r, g, b, a);
        // center
        drawQuad(vb, x2, y2, x3,  y3,  c, c, m, m, r, g, b, a);

        vb.draw();
        GlStateManagerCompat.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManagerCompat.disableBlend();
        //#else
        //$$ DrawContextUtils.flushIfPresent();
        //$$ float tint = hovered ? 0.7f : 1.0f;
        //$$ GlStateManagerCompat.enableBlend();
        //$$ GlStateManagerCompat.tryBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        //$$ GlStateManagerCompat.color(tint, tint, tint, tint);
        //$$ try {
        //$$     drawNineRegions(texture, x, y, w, h, cornerSize, texSize);
        //$$ } finally {
        //$$     GlStateManagerCompat.color(1.0f, 1.0f, 1.0f, 1.0f);
        //$$     GlStateManagerCompat.disableBlend();
        //$$ }
        //#endif
    }

    //#if MC < 1.21
    //#else
    //$$ private static void drawNineRegions(Identifier texture, int x, int y, int w, int h, int cornerSize, int texSize) {
    //$$     int c = cornerSize;
    //$$     int m = texSize - cornerSize;
    //$$     int x2 = x + cornerSize, x3 = x + w - cornerSize;
    //$$     int y2 = y + cornerSize, y3 = y + h - cornerSize;
    //$$     int t = texSize;
    //$$     drawRegion(texture, x, y, x2, y2, 0, 0, c, c, t);
    //$$     drawRegion(texture, x3, y, x + w, y2, m, 0, t, c, t);
    //$$     drawRegion(texture, x, y3, x2, y + h, 0, m, c, t, t);
    //$$     drawRegion(texture, x3, y3, x + w, y + h, m, m, t, t, t);
    //$$     drawRegion(texture, x2, y, x3, y2, c, 0, m, c, t);
    //$$     drawRegion(texture, x2, y3, x3, y + h, c, m, m, t, t);
    //$$     drawRegion(texture, x, y2, x2, y3, 0, c, c, m, t);
    //$$     drawRegion(texture, x3, y2, x + w, y3, m, c, t, m, t);
    //$$     drawRegion(texture, x2, y2, x3, y3, c, c, m, m, t);
    //$$ }
    //$$
    //$$ private static void drawRegion(Identifier texture, int x1, int y1, int x2, int y2, int u1, int v1, int u2, int v2, int texSize) {
    //$$     DrawContextUtils.drawTexturedRegion(texture, x1, y1, x2 - x1, y2 - y1, (float) u1, (float) v1, u2 - u1, v2 - v1, texSize, texSize);
    //$$ }
    //#endif
}
