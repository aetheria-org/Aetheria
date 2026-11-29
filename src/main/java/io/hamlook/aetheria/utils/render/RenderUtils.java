package io.hamlook.aetheria.utils.render;

import io.hamlook.aetheria.Aetheria;
import io.hamlook.aetheria.Resources;
import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.core.moulconfig.editors.ChromaColour;
import io.hamlook.aetheria.core.moulconfig.editors.ChromaStyle;
import io.hamlook.aetheria.features.chat.emoji.CustomEmoji;
import io.hamlook.aetheria.features.chat.emoji.EmojiLinks;
import io.hamlook.aetheria.features.chat.emoji.EmojiManager;
import io.hamlook.aetheria.features.chat.emoji.SpritePos;
import io.hamlook.aetheria.utils.KeybindHelper;
import io.hamlook.aetheria.utils.LerpUtils;
import io.hamlook.aetheria.utils.compat.*;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiTextField;
//#if MC < 1.21
import net.minecraft.client.renderer.OpenGlHelper;
//#endif
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import io.hamlook.aetheria.utils.compat.GuiScreenUtils;

public final class RenderUtils {

    private static final ResourceLocation SEARCH_BAR_TEX = Resources.SEARCH_BAR_TEX;
    private static final ResourceLocation SEARCH_BAR_TEX_GOLD = Resources.SEARCH_BAR_TEX_GOLD;
    private static final Map<ResourceLocation, Boolean> RESOURCE_CACHE = new HashMap<>();

    private static final long ALERT_FADE_IN_MS = 250L;
    private static final long ALERT_FADE_OUT_MS = 450L;
    private static final long ALERT_PULSE_PERIOD_MS = 600L;
    private static final float ALERT_CENTER_Y_RATIO = 0.44f;
    private static final int ALERT_LINE_GAP = 4;

    private RenderUtils() {
    }

    public static void drawSearchBar(GuiTextField field, boolean useTexture) {
        drawSearchBar(field, useTexture, false);
    }

    public static void drawSearchBar(GuiTextField field, boolean useTexture, boolean useGoldTexture) {
        if (field == null) return;

        int x = GuiScreenUtils.getX(field);
        int y = GuiScreenUtils.getY(field);
        int w = GuiScreenUtils.getW(field);
        int h = GuiScreenUtils.getH(field);

        GlStateManagerCompat.color(1f, 1f, 1f, 1f);

        ResourceLocation texture = useGoldTexture ? SEARCH_BAR_TEX_GOLD : SEARCH_BAR_TEX;
        if (!useTexture || !drawSearchBarTexture(texture, x, y, w, h)) {
            DrawContextUtils.fill(x, y, x + w, y + h, 0xFF2C2C2C);
            DrawContextUtils.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF111111);
        }

        Minecraft mc = MinecraftCompat.getMinecraft();
        FontRenderer fr = MinecraftCompat.getFontRenderer();
        String text = field.getText();
        int textY = y - 4 + h / 2;
        int maxWidth = Math.max(8, w - 10);
        String display = fr.trimStringToWidth(text, maxWidth);

        String toDisplay = display.isEmpty() ? "§7Search..." : display;
        if (field.isFocused()) {
            DrawContextUtils.drawTextWithShadow(fr, toDisplay, x + 5, textY, display.isEmpty() ? 0x8F8F8F : 0xFFFFFFFF);

            int cursor = Math.min(GuiScreenUtils.getTextFieldCursor(field), text.length());
            if (System.currentTimeMillis() % 1000 > 500) {
                String beforeCursor = text.substring(0, cursor);
                int beforeWidth = DrawContextUtils.getStringWidth(fr, fr.trimStringToWidth(beforeCursor, maxWidth));
                DrawContextUtils.fill(x + 5 + beforeWidth, y - 5 + h / 2, x + 6 + beforeWidth, y + 4 + h / 2, 0xFFFFFFFF);
            }
        } else {
            DrawContextUtils.drawText(fr, toDisplay, x + 5, textY, 0x8F8F8F, false);
        }
    }

    private static boolean drawSearchBarTexture(ResourceLocation texture, int x, int y, int w, int h) {
        if (!resourceExists(texture)) return false;

        //#if MC < 1.21
        MinecraftCompat.getMinecraft().getTextureManager().bindTexture(texture);
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.tryBlendFuncSeparate(770, 771, 1, 0);
        //#endif

        for (int yi = 0; yi <= 2; yi++) {
            for (int xi = 0; xi <= 2; xi++) {
                float uMin = 0f, uMax = 4f / 20f;
                int px = x, pw = 4;
                if (xi == 1) {
                    px += 4;
                    uMin = 4f / 20f;
                    uMax = 16f / 20f;
                    pw = w - 8;
                } else if (xi == 2) {
                    px += w - 4;
                    uMin = 16f / 20f;
                    uMax = 1f;
                }

                float vMin = 0f, vMax = 4f / 20f;
                int py = y, ph = 4;
                if (yi == 1) {
                    py += 4;
                    vMin = 4f / 20f;
                    vMax = 16f / 20f;
                    ph = h - 8;
                } else if (yi == 2) {
                    py += h - 4;
                    vMin = 16f / 20f;
                    vMax = 1f;
                }

                drawSearchBarTexturedRect(texture, px, py, pw, ph, uMin, uMax, vMin, vMax);
            }
        }

        //#if MC < 1.21
        GlStateManagerCompat.disableBlend();
        //#endif
        return true;
    }

    private static void drawSearchBarTexturedRect(ResourceLocation texture, int x, int y, int w, int h, float uMin, float uMax, float vMin, float vMax) {
        //#if MC < 1.21
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);

        VertexBuilder vb = TessellatorCompat.beginDraw(TessellatorCompat.QUADS, TessellatorCompat.POSITION_TEX);
        vb.pos(x, y + h, 0).tex(uMin, vMax).endVertex();
        vb.pos(x + w, y + h, 0).tex(uMax, vMax).endVertex();
        vb.pos(x + w, y, 0).tex(uMax, vMin).endVertex();
        vb.pos(x, y, 0).tex(uMin, vMin).endVertex();
        vb.draw();
        //#else
        //$$ TextureCompat.drawBoundTextured(texture, x, y, w, h, uMin, vMin, uMax, vMax);
        //#endif
    }

    private static boolean resourceExists(ResourceLocation location) {
        return RESOURCE_CACHE.computeIfAbsent(location, loc -> ResourceCompat.openResource(loc) != null);
    }

    public static boolean drawButton(int x, int y, int w, int h, String tooltip, Runnable drawIcon) {
        NineSliceUtils.draw(Resources.storageBackground(1), x, y, w, h, 6, 18);

        int[] mouse = KeybindHelper.getMouseCoords(GuiScreenUtils.getScaledWindowWidth(), GuiScreenUtils.getScaledWindowHeight());
        boolean hovered = mouse[0] >= x && mouse[0] < x + w && mouse[1] >= y && mouse[1] < y + h;
        if (drawIcon != null) drawIcon.run();
        if (hovered) {
            DrawContextUtils.fill(x + 1, y + 1, x + w - 2, y + h - 1, 0x33FFFFFF);
            if (tooltip != null && !tooltip.isEmpty()) {
                TextRenderUtils.drawHoveringText(tooltip, mouse[0], mouse[1], MinecraftCompat.getFontRenderer());
            }
        }
        return hovered;
    }

    public static void drawFilledCylinder(double radius, double height, int steps, float r, float g, float b, float a) {
        //#if MC < 1.21
        boolean lightingWasOn = GL11.glIsEnabled(GL11.GL_LIGHTING);
        //#endif
        // Unlit draw: caller lighting would replace the flat color with the material ambient.
        GlStateManagerCompat.disableLighting();
        GlStateManagerCompat.disableTexture2D();
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManagerCompat.disableDepth();
        boolean cull = GL11.glIsEnabled(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GlStateManagerCompat.color(r, g, b, a);

        VertexBuilder vb = TessellatorCompat.beginDraw(TessellatorCompat.QUADS, TessellatorCompat.POSITION_COLOR);
        for (int i = 0; i < steps; i++) {
            double a0 = (Math.PI * 2) * i / steps;
            double a1 = (Math.PI * 2) * (i + 1) / steps;
            float x0 = (float) (Math.cos(a0) * radius), z0 = (float) (Math.sin(a0) * radius);
            float x1 = (float) (Math.cos(a1) * radius), z1 = (float) (Math.sin(a1) * radius);
            float h = (float) height;
            vb.pos(x0, 0f, z0).color(r, g, b, a).endVertex();
            vb.pos(x1, 0f, z1).color(r, g, b, a).endVertex();
            vb.pos(x1, h, z1).color(r, g, b, a).endVertex();
            vb.pos(x0, h, z0).color(r, g, b, a).endVertex();
        }
        vb.draw();

        if (cull) GL11.glEnable(GL11.GL_CULL_FACE);
        GlStateManagerCompat.color(1f, 1f, 1f, 1f);
        //#if MC < 1.21
        if (lightingWasOn) GlStateManagerCompat.enableLighting();
        //#endif
        GlStateManagerCompat.enableDepth();
        GlStateManagerCompat.disableBlend();
        GlStateManagerCompat.enableTexture2D();
    }

    public static void drawWorldCircle(double radius, int steps, float lineWidth, float r, float g, float b, float a) {
        //#if MC < 1.21
        boolean lightingWasOn = GL11.glIsEnabled(GL11.GL_LIGHTING);
        //#endif
        // Unlit draw: caller lighting would replace the flat color with the material ambient.
        GlStateManagerCompat.disableLighting();
        GlStateManagerCompat.disableTexture2D();
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManagerCompat.disableDepth();
        GL11.glLineWidth(lineWidth);
        GlStateManagerCompat.color(r, g, b, a);

        VertexBuilder vb = TessellatorCompat.beginDraw(TessellatorCompat.LINE_STRIP, TessellatorCompat.POSITION);
        for (int i = 0; i <= steps; i++) {
            double angle = (Math.PI * 2) * i / steps;
            vb.pos(Math.cos(angle) * radius, 0, Math.sin(angle) * radius).endVertex();
        }
        vb.draw();

        GlStateManagerCompat.color(1f, 1f, 1f, 1f);
        //#if MC < 1.21
        if (lightingWasOn) GlStateManagerCompat.enableLighting();
        //#endif
        GlStateManagerCompat.enableDepth();
        GlStateManagerCompat.disableBlend();
        GlStateManagerCompat.enableTexture2D();
    }

    public static void drawFloatingRectDark(int x, int y, int width, int height) {
        drawFloatingRectDark(x, y, width, height, true);
    }

    public static void drawFloatingRectDark(int x, int y, int width, int height, boolean shadow) {
        //#if MC < 1.21
        int alpha = OpenGlHelper.isFramebufferEnabled() ? 0xf0000000 : 0xff000000;
        //#else
        //$$ int alpha = 0xf0000000;
        //#endif
        int main = alpha | 0x202020;
        int light = 0xff2e2e2e;
        int dark = 0xff101010;
        DrawContextUtils.fill(x, y, x + 1, y + height, light);
        DrawContextUtils.fill(x + 1, y, x + width, y + 1, light);
        DrawContextUtils.fill(x + width - 1, y + 1, x + width, y + height, dark);
        DrawContextUtils.fill(x + 1, y + height - 1, x + width - 1, y + height, dark);
        DrawContextUtils.fill(x + 1, y + 1, x + width - 1, y + height - 1, main);
        if (shadow) {
            DrawContextUtils.fill(x + width, y + 2, x + width + 2, y + height + 2, 0x70000000);
            DrawContextUtils.fill(x + 2, y + height, x + width, y + height + 2, 0x70000000);
        }
    }

    public static void drawTexturedRect(float x, float y, float width, float height) {
        drawTexturedRect(x, y, width, height, 0, 1, 0, 1);
    }

    public static void drawTexturedRect(float x, float y, float width, float height, int filter) {
        drawTexturedRect(x, y, width, height, 0, 1, 0, 1, filter);
    }

    public static void drawTexturedRect(float x, float y, float width, float height, float uMin, float uMax, float vMin, float vMax) {
        drawTexturedRect(x, y, width, height, uMin, uMax, vMin, vMax, GL11.GL_NEAREST);
    }

    public static void drawTexturedRect(float x, float y, float width, float height, float uMin, float uMax, float vMin, float vMax, int filter) {
        GlStateManagerCompat.enableBlend();
        GL14.glBlendFuncSeparate(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ONE_MINUS_SRC_ALPHA);
        drawTexturedRectNoBlend(x, y, width, height, uMin, uMax, vMin, vMax, filter);
        GlStateManagerCompat.disableBlend();
    }

    public static void drawTexturedRectNoBlend(float x, float y, float width, float height, float uMin, float uMax, float vMin, float vMax, int filter) {
        GlStateManagerCompat.enableTexture2D();
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, filter);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, filter);

        VertexBuilder vb = TessellatorCompat.beginDraw(TessellatorCompat.QUADS, TessellatorCompat.POSITION_TEX);
        vb.pos(x, y + height, 0).tex(uMin, vMax).endVertex();
        vb.pos(x + width, y + height, 0).tex(uMax, vMax).endVertex();
        vb.pos(x + width, y, 0).tex(uMax, vMin).endVertex();
        vb.pos(x, y, 0).tex(uMin, vMin).endVertex();
        vb.draw();

        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
    }

    public static void drawGradientRect(int zLevel, int left, int top, int right, int bottom, int startColor, int endColor) {
        float sA = (startColor >> 24 & 255) / 255f, sR = (startColor >> 16 & 255) / 255f;
        float sG = (startColor >> 8 & 255) / 255f, sB = (startColor & 255) / 255f;
        float eA = (endColor >> 24 & 255) / 255f, eR = (endColor >> 16 & 255) / 255f;
        float eG = (endColor >> 8 & 255) / 255f, eB = (endColor & 255) / 255f;

        GlStateManagerCompat.disableTexture2D();
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.disableAlpha();
        GlStateManagerCompat.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManagerCompat.shadeModel(7425);

        VertexBuilder vb = TessellatorCompat.beginDraw(TessellatorCompat.QUADS, TessellatorCompat.POSITION_COLOR);
        vb.pos(right, top, zLevel).color(sR, sG, sB, sA).endVertex();
        vb.pos(left, top, zLevel).color(sR, sG, sB, sA).endVertex();
        vb.pos(left, bottom, zLevel).color(eR, eG, eB, eA).endVertex();
        vb.pos(right, bottom, zLevel).color(eR, eG, eB, eA).endVertex();
        vb.draw();

        GlStateManagerCompat.shadeModel(7424);
        GlStateManagerCompat.disableBlend();
        GlStateManagerCompat.enableAlpha();
        GlStateManagerCompat.enableTexture2D();
    }

    public static void drawAlertText(int scaledWidth, int scaledHeight, String main, String sub,
                                     long activeUntilMs, long displayMs, float scale, boolean animate) {
        String mainText = main == null ? "" : main;
        String subText = sub == null ? "" : sub;
        float mainScale = Math.max(1f, scale);
        float subScale = Math.max(0.75f, mainScale * 0.5f);

        long windowMs = Math.max(1L, displayMs);
        long remainingMs = Math.max(0L, activeUntilMs - System.currentTimeMillis());
        float elapsed = windowMs - Math.min(windowMs, remainingMs);
        float envelope = Math.min(1f, elapsed / ALERT_FADE_IN_MS)
                * Math.min(1f, (float) remainingMs / ALERT_FADE_OUT_MS);
        double phase = (elapsed % ALERT_PULSE_PERIOD_MS) / (double) ALERT_PULSE_PERIOD_MS;
        float pulse = 0.4f + 0.6f * (float) Math.abs(Math.sin(phase * Math.PI));
        float mainAlpha = animate ? clamp01(envelope * pulse) : 1f;
        float subAlpha = animate ? clamp01(envelope) : 1f;

        FontRenderer fr = MinecraftCompat.getFontRenderer();
        float blockH = fr.FONT_HEIGHT * mainScale + ALERT_LINE_GAP + fr.FONT_HEIGHT * subScale;
        float yMain = scaledHeight * ALERT_CENTER_Y_RATIO - blockH / 2f;
        float xMain = (scaledWidth - fr.getStringWidth(mainText) * mainScale) / 2f;
        float xSub = (scaledWidth - fr.getStringWidth(subText) * subScale) / 2f;

        boolean blended = mainAlpha < 1f || subAlpha < 1f;
        if (blended) {
            GlStateManagerCompat.enableBlend();
            GlStateManagerCompat.tryBlendFuncSeparate(770, 771, 1, 0);
        }

        GlStateManagerCompat.pushMatrix();
        GlStateManagerCompat.translate(xMain, yMain, 0);
        GlStateManagerCompat.scale(mainScale, mainScale, 1);
        DrawContextUtils.drawTextWithShadow(fr, mainText, 0, 0, alphaArgb(mainAlpha));
        GlStateManagerCompat.popMatrix();

        GlStateManagerCompat.pushMatrix();
        GlStateManagerCompat.translate(xSub, yMain + fr.FONT_HEIGHT * mainScale + ALERT_LINE_GAP, 0);
        GlStateManagerCompat.scale(subScale, subScale, 1);
        DrawContextUtils.drawTextWithShadow(fr, subText, 0, 0, alphaArgb(subAlpha));
        GlStateManagerCompat.popMatrix();

        if (blended) {
            GlStateManagerCompat.disableBlend();
        }
    }

    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    private static int alphaArgb(float value) {
        return ((int) (clamp01(value) * 255f)) << 24 | 0xFFFFFF;
    }

    public static void drawLine(int x1, int y1, int x2, int y2, int color, float lineWidth) {
        float a = (color >> 24 & 0xFF) / 255f;
        float r = (color >> 16 & 0xFF) / 255f;
        float g = (color >> 8 & 0xFF) / 255f;
        float b = (color & 0xFF) / 255f;

        GlStateManagerCompat.pushMatrix();
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.disableTexture2D();
        GlStateManagerCompat.tryBlendFuncSeparate(770, 771, 1, 0);
        GL11.glEnable(GL11.GL_LINE_SMOOTH);
        GL11.glLineWidth(lineWidth);

        VertexBuilder vb = TessellatorCompat.beginDraw(TessellatorCompat.LINES, TessellatorCompat.POSITION_COLOR);
        vb.pos(x1, y1, 0).color(r, g, b, a).endVertex();
        vb.pos(x2, y2, 0).color(r, g, b, a).endVertex();
        vb.draw();

        GL11.glLineWidth(1f);
        GL11.glDisable(GL11.GL_LINE_SMOOTH);
        GlStateManagerCompat.enableTexture2D();
        GlStateManagerCompat.disableBlend();
        GlStateManagerCompat.popMatrix();
    }

    // Binds and draws the texture for a :name:/alias emoji token at (x, y) as a
    // size x size square. Returns false (drawing nothing) if the emoji isn't
    // known/loaded yet, so callers can fall back to rendering the raw text.
    public static boolean drawEmoji(String nameOrAlias, float x, float y, float size) {
        if (!EmojiManager.canRender(nameOrAlias)) return false;
        EmojiManager.Emoji emoji = EmojiManager.getEmoji(nameOrAlias);
        if (emoji != null) {
            String sheetName = EmojiManager.themeSheet();
            if (sheetName == null) return false;
            int sheetW = EmojiManager.getSheetWidth(sheetName);
            if (sheetW <= 0) return false;
            ResourceLocation texture = EmojiLinks.getSpriteResource(sheetName);

            GlStateManagerCompat.pushMatrix();
            GlStateManagerCompat.color(1f, 1f, 1f, 1f);

            float uMin = (float) emoji.sheetX / sheetW;
            float uMax = (float) (emoji.sheetX + EmojiLinks.SHEET_RESOLUTION) / sheetW;
            float vMin = (float) emoji.sheetY / sheetW;
            float vMax = (float) (emoji.sheetY + EmojiLinks.SHEET_RESOLUTION) / sheetW;
            TextureCompat.drawBoundTextured(texture, x, y, size, size, uMin, vMin, uMax, vMax);
            GlStateManagerCompat.popMatrix();
            return true;
        }

        CustomEmoji customEmoji = EmojiManager.getCustomEmoji(nameOrAlias);
        if (customEmoji != null) {
            int sheetW = EmojiManager.getSheetWidth(EmojiLinks.CUSTOM_SHEET);
            if (sheetW <= 0 || customEmoji.sprites.isEmpty()) return false;

            int frameIndex = 0;
            if (customEmoji.animated && customEmoji.frametime > 0) {
                int elapsed = EmojiManager.getAnimationTime();
                frameIndex = Math.floorDiv(elapsed, customEmoji.frametime) % customEmoji.sprites.size();
            }
            SpritePos pos = customEmoji.sprites.get(frameIndex);

            float uMin = (float) pos.x / sheetW;
            float uMax = (float) (pos.x + customEmoji.width) / sheetW;
            float vMin = (float) pos.y / sheetW;
            float vMax = (float) (pos.y + customEmoji.height) / sheetW;
            if (uMax > 1f || vMax > 1f) {
                Aetheria.logger.info("[EMOJI] UV OOB for :" + nameOrAlias + ": sheetW=" + sheetW + " pos=(" + pos.x + "," + pos.y + ") size=" + customEmoji.width + "x" + customEmoji.height + " uMax=" + uMax + " vMax=" + vMax);
                return false;
            }

            ResourceLocation texture = EmojiLinks.getSpriteResource(EmojiLinks.CUSTOM_SHEET);
            GlStateManagerCompat.pushMatrix();
            GlStateManagerCompat.color(1f, 1f, 1f, 1f);

            TextureCompat.drawBoundTextured(texture, x, y, size, size, uMin, vMin, uMax, vMax);
            GlStateManagerCompat.popMatrix();
            return true;
        }
        return false;
    }

    public static void renderPlayerName(float pixelX, float pixelZ, int color, float headScale, float scale, String name, boolean centered) {
        if (name == null || name.isEmpty()) return;

        Minecraft mc = MinecraftCompat.getMinecraft();
        float stringWidth = DrawContextUtils.getStringWidth(MinecraftCompat.getFontRenderer(), name);

        GlStateManagerCompat.pushMatrix();
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.enableAlpha();
        GlStateManagerCompat.enableTexture2D();
        GlStateManagerCompat.tryBlendFuncSeparate(770, 771, 1, 0);

        int alpha = (color >> 24) & 0xFF;
        float nameAlpha = (alpha == 0) ? 1.0f : alpha / 255f;
        GlStateManagerCompat.color(1.0f, 1.0f, 1.0f, nameAlpha);

        if (centered) {
            GlStateManagerCompat.translate(pixelX, pixelZ, 0f);
            GlStateManagerCompat.scale(scale, scale, 1.0f);

            float paddingX = 3f;
            float paddingY = 2f;
            float x1 = -stringWidth / 2f - paddingX;
            float y1 = -DrawContextUtils.getFontHeight(MinecraftCompat.getFontRenderer()) / 2f - paddingY;
            float x2 = stringWidth / 2f + paddingX;
            float y2 = DrawContextUtils.getFontHeight(MinecraftCompat.getFontRenderer()) / 2f + paddingY;

            DrawContextUtils.fill((int) x1, (int) y1, (int) x2, (int) y2, 0x60000000);
            GlStateManagerCompat.enableTexture2D();
            DrawContextUtils.drawText(MinecraftCompat.getFontRenderer(), name, (int) (-stringWidth / 2f), (int) (-DrawContextUtils.getFontHeight(MinecraftCompat.getFontRenderer()) / 2f), 0xFFFFFFFF, false);
        } else {
            float headSize = headScale * 8f;
            float half = headSize / 2f;
            float cx = pixelX + half;
            float mapScale = Math.max(ATHRConfig.feature.dungeons.dungeonMapConfig.appearance.scale, 0.01f);
            float cy = (pixelZ - headSize) + ATHRConfig.feature.dungeons.dungeonMapConfig.players.nameOffset / mapScale;

            float nameWidth = stringWidth * scale;
            float nameX = cx - nameWidth / 2f;

            GlStateManagerCompat.translate(nameX, cy, 0f);
            GlStateManagerCompat.scale(scale, scale, scale);
            DrawContextUtils.drawText(MinecraftCompat.getFontRenderer(), name, 0, 0, 0xFFFFFFFF, false);
        }

        GlStateManagerCompat.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManagerCompat.popMatrix();
    }

    public static void drawTip(String tip, int x, int y) {
        drawTip(tip, x, y, 0, 0, 0xFFFFFF);
    }

    public static void drawTip(String tip, int x, int y, int color) {
        drawTip(tip, x, y, 0, 0, color);
    }

    public static void drawTip(String tip, int x, int y, int offsetX, int offsetY, int color) {
        FontRenderer fr = MinecraftCompat.getFontRenderer();
        GlStateManagerCompat.pushMatrix();
        GlStateManagerCompat.translate(0, 0, 200);
        GlStateManagerCompat.disableDepth();
        GlStateManagerCompat.disableBlend();
        DrawContextUtils.drawTextWithShadow(fr, tip, x + 17 + offsetX - DrawContextUtils.getStringWidth(fr, tip), y + 9 + offsetY, color);
        GlStateManagerCompat.enableDepth();
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.popMatrix();
    }

    public static void renderRoomName(float pixelX, float pixelZ, float scale, String name, int color) {
        if (name == null || name.isEmpty()) return;
        String[] words = name.split(" ");
        if (words.length == 0) return;
        int fontHeight = DrawContextUtils.getFontHeight(MinecraftCompat.getFontRenderer()) + 1;

        GlStateManagerCompat.pushMatrix();
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.enableAlpha();
        GlStateManagerCompat.enableTexture2D();
        GlStateManagerCompat.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManagerCompat.translate(pixelX, pixelZ, 0f);
        GlStateManagerCompat.scale(scale, scale, 1.0f);
        float yTextOffset = words.length * fontHeight / -2f;
        for (int i = 0; i < words.length; i++) {
            String word = words[i];
            DrawContextUtils.drawText(MinecraftCompat.getFontRenderer(), word, (int) (-DrawContextUtils.getStringWidth(MinecraftCompat.getFontRenderer(), word) / 2f), (int) (yTextOffset + i * fontHeight), color, true);
        }
        GlStateManagerCompat.popMatrix();
    }

    public static void renderPlayerHead(float x, float y, int color, float scale, ResourceLocation skin, float rotation) {
        if (skin == null) {
            skin = DefaultPlayerSkin.getDefaultSkinLegacy();
        }
        int alpha = (color >> 24) & 0xFF;
        float headAlpha = (alpha == 0) ? 1.0f : alpha / 255f;
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.enableAlpha();
        GlStateManagerCompat.enableTexture2D();
        GlStateManagerCompat.pushMatrix();
        float half = (scale * 8f) / 2f;
        float cx = x + half;
        float cy = (y - 1f) + half;
        GlStateManagerCompat.translate(cx, cy, 0f);
        GlStateManagerCompat.rotate(rotation, 0f, 0f, 1f);
        GlStateManagerCompat.translate(-cx, -cy, 0f);
        TextureCompat.bindShaderTexture(skin);
        GlStateManagerCompat.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManagerCompat.color(1.0f, 1.0f, 1.0f, headAlpha);
        drawSkinRegion(x, y - 1f, scale * 8f, 8f);
        drawSkinRegion(x, y - 1f, scale * 8f, 40f);
        GlStateManagerCompat.popMatrix();
        GlStateManagerCompat.color(1.0f, 1.0f, 1.0f, 1.0f);
    }

    public static void renderPlayerArrow(float x, float y, float scale, float rotation, int rgbColor, boolean isSelf) {
        float size = scale * 8f;
        float half = size / 2f;
        float cx = x + half;
        float cy = (y - 1f) + half;

        GlStateManagerCompat.pushMatrix();
        GlStateManagerCompat.enableTexture2D();
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.enableAlpha();
        GlStateManagerCompat.tryBlendFuncSeparate(770, 771, 1, 0);

        GlStateManagerCompat.translate(cx, cy, 0f);
        GlStateManagerCompat.rotate(rotation, 0f, 0f, 1f);
        GlStateManagerCompat.translate(-half * 0.125f, half * 0.125f, 0f);

        TextureCompat.bindShaderTexture(Resources.DEFAULT_MAP_ICONS);

        int iconType = isSelf ? 1 : 0;
        // map_icons.png is a 32x32 atlas with a 4x4 grid of 8x8 icons.
        // Row coordinate must use INTEGER division first: float division
        // (iconType / 4f / 4f) shifts sampling 2px down, bleeding the row below.
        // iconType is 0 or 1, so both sprites live in atlas row 0 (v = 0..0.25).
        float u0 = (iconType % 4) / 4f;
        float u1 = u0 + 1 / 4f;
        float v0 = 0f;
        float v1 = 0.25f;

        int alphaByte = (rgbColor >>> 24) & 0xFF;
        float a = (alphaByte == 0) ? 1.0f : alphaByte / 255f;
        float r = ((rgbColor >> 16) & 0xFF) / 255f;
        float g = ((rgbColor >> 8) & 0xFF) / 255f;
        float b = (rgbColor & 0xFF) / 255f;
        GlStateManagerCompat.color(r, g, b, a);

        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
        GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);

        VertexBuilder vb = TessellatorCompat.beginDraw(TessellatorCompat.QUADS, TessellatorCompat.POSITION_TEX);
        vb.pos(-half, half, 0.0D).tex(u0, v1).endVertex();
        vb.pos(half, half, 0.0D).tex(u1, v1).endVertex();
        vb.pos(half, -half, 0.0D).tex(u1, v0).endVertex();
        vb.pos(-half, -half, 0.0D).tex(u0, v0).endVertex();
        vb.draw();

        GlStateManagerCompat.color(1.0f, 1.0f, 1.0f, 1.0f);
        GlStateManagerCompat.popMatrix();
    }

    public static void renderFramedHead(float cx, float cy, float yaw, float frameSize, String frameColorStr, ResourceLocation skin, boolean flowChroma) {
        float headAlpha = 1f;
        if (frameColorStr == null || frameColorStr.isEmpty()) frameColorStr = "0:255:85:255:85";
        if (skin == null) skin = DefaultPlayerSkin.getDefaultSkinLegacy();

        // Flow requires both the feature toggle and a chroma speed above 0 in
        // the color string; otherwise the solid picked color is rendered.
        boolean flow = flowChroma && ChromaColour.getSpeed(frameColorStr) > 0;
        int solidArgb = 0;
        int chromaBase = 0;
        int chromaMode = 0;
        float chromaSize = 0f;
        if (flow) {
            ChromaStyle style = ChromaStyle.of(frameColorStr);
            chromaBase = style.toArgb();
            chromaMode = style.getMode();
            chromaSize = style.getSize();
        } else {
            solidArgb = ChromaColour.specialToChromaRGB(frameColorStr);
        }

        GlStateManagerCompat.pushMatrix();
        GlStateManagerCompat.translate(cx, cy, 0f);
        GlStateManagerCompat.rotate(yaw, 0f, 0f, 1f);

        float half = frameSize / 2f;
        float headHalf = half * 0.72f;

        GlStateManagerCompat.disableLighting();
        GlStateManagerCompat.enableBlend();
        GlStateManagerCompat.enableAlpha();

        GlStateManagerCompat.disableCull();
        GlStateManagerCompat.tryBlendFuncSeparate(770, 771, 1, 0);

        VertexBuilder vb;

        GlStateManagerCompat.disableTexture2D();
        vb = TessellatorCompat.beginDraw(TessellatorCompat.QUADS, TessellatorCompat.POSITION_COLOR);
        if (flow) {
            int strips = Math.max(4, (int) Math.ceil(frameSize));
            float stripW = frameSize / strips;
            for (int i = 0; i < strips; i++) {
                float sx = -half + i * stripW;
                float ex = (i == strips - 1) ? half : sx + stripW;
                int argb = ChromaColour.applyChromaShift(chromaBase, cx + sx, cy, chromaMode, chromaSize);
                float a = ((argb >>> 24) & 0xFF) / 255f;
                float r = argbR(argb), g = argbG(argb), b = argbB(argb);
                vb.pos(sx, -half, 0d).color(r, g, b, a).endVertex();
                vb.pos(sx, half, 0d).color(r, g, b, a).endVertex();
                vb.pos(ex, half, 0d).color(r, g, b, a).endVertex();
                vb.pos(ex, -half, 0d).color(r, g, b, a).endVertex();
            }
        } else {
            float a = ((solidArgb >>> 24) & 0xFF) / 255f;
            float r = argbR(solidArgb), g = argbG(solidArgb), b = argbB(solidArgb);
            vb.pos(-half, -half, 0d).color(r, g, b, a).endVertex();
            vb.pos(-half, half, 0d).color(r, g, b, a).endVertex();
            vb.pos(half, half, 0d).color(r, g, b, a).endVertex();
            vb.pos(half, -half, 0d).color(r, g, b, a).endVertex();
        }
        vb.draw();

        GlStateManagerCompat.enableTexture2D();
        TextureCompat.bindShaderTexture(skin);
        GlStateManagerCompat.tryBlendFuncSeparate(770, 771, 1, 0);
        GlStateManagerCompat.color(1f, 1f, 1f, headAlpha);
        drawSkinRegion(-headHalf, -headHalf, headHalf * 2f, 8f);
        drawSkinRegion(-headHalf, -headHalf, headHalf * 2f, 40f);

        GlStateManagerCompat.disableTexture2D();
        float tw = frameSize / 3f;
        float th = frameSize / 3.5f;
        int cApex, cBaseL, cBaseR;
        if (flow) {
            cApex = ChromaColour.applyChromaShift(chromaBase, cx, cy - half - th, chromaMode, chromaSize);
            cBaseL = ChromaColour.applyChromaShift(chromaBase, cx - tw / 2f, cy - half, chromaMode, chromaSize);
            cBaseR = ChromaColour.applyChromaShift(chromaBase, cx + tw / 2f, cy - half, chromaMode, chromaSize);
        } else {
            cApex = solidArgb;
            cBaseL = solidArgb;
            cBaseR = solidArgb;
        }
        vb = TessellatorCompat.beginDraw(TessellatorCompat.TRIANGLES, TessellatorCompat.POSITION_COLOR);
        vb.pos(-tw / 2f, -half, 0d).color(argbR(cBaseL), argbG(cBaseL), argbB(cBaseL),
                ((cBaseL >>> 24) & 0xFF) / 255f).endVertex();
        vb.pos(tw / 2f, -half, 0d).color(argbR(cBaseR), argbG(cBaseR), argbB(cBaseR),
                ((cBaseR >>> 24) & 0xFF) / 255f).endVertex();
        vb.pos(0f, -half - th, 0d).color(argbR(cApex), argbG(cApex), argbB(cApex),
                ((cApex >>> 24) & 0xFF) / 255f).endVertex();
        vb.draw();

        GlStateManagerCompat.enableTexture2D();
        GlStateManagerCompat.color(1f, 1f, 1f, 1f);
        GlStateManagerCompat.popMatrix();
    }

    /** One textured layer of a skinhead quad at float coords (POSITION_TEX). Both face and hat layers share texture row y=8. */
    private static void drawSkinRegion(float x, float y, float size, float texU) {
        VertexBuilder vb = TessellatorCompat.beginDraw(TessellatorCompat.QUADS, TessellatorCompat.POSITION_TEX);
        float u0 = texU / 64f, v0 = 8f / 64f, u1 = (texU + 8f) / 64f, v1 = 16f / 64f;
        vb.pos(x, y + size, 0d).tex(u0, v1).endVertex();
        vb.pos(x + size, y + size, 0d).tex(u1, v1).endVertex();
        vb.pos(x + size, y, 0d).tex(u1, v0).endVertex();
        vb.pos(x, y, 0d).tex(u0, v0).endVertex();
        vb.draw();
    }

    private static float argbR(int argb) {
        return ((argb >> 16) & 0xFF) / 255f;
    }

    private static float argbG(int argb) {
        return ((argb >> 8) & 0xFF) / 255f;
    }

    private static float argbB(int argb) {
        return (argb & 0xFF) / 255f;
    }

    public static void renderMapCheckmark(ResourceLocation texture, float x, float y, float size) {
        GlStateManagerCompat.color(1f, 1f, 1f, 1f);
        TextureCompat.drawBoundTextured(texture, x, y, size, size, 0, 0, 1, 1);
    }

    public static void drawRoundedButton(ResourceLocation texture, int x, int y, int w, int h, int r, int cornerSize, int texSize,boolean hovered) {
        if (texture == null) return;
        r = Math.min(r, Math.min(w, h) / 2);

        if (r <= 0) {
            NineSliceUtils.draw(texture, x, y, w, h, cornerSize, texSize,hovered);
            return;
        }

        GL11.glEnable(GL11.GL_STENCIL_TEST);
        GL11.glClear(GL11.GL_STENCIL_BUFFER_BIT);
        GL11.glStencilMask(0xFF);

        GL11.glStencilFunc(GL11.GL_ALWAYS, 1, 0xFF);
        GL11.glStencilOp(GL11.GL_KEEP, GL11.GL_KEEP, GL11.GL_REPLACE);

        GlStateManagerCompat.colorMask(false, false, false, false);
        GlStateManagerCompat.depthMask(false);

        drawRoundedRect(x, y, w, h, r, 0xFFFFFFFF);

        GlStateManagerCompat.colorMask(true, true, true, true);
        GlStateManagerCompat.depthMask(true);
        GL11.glStencilMask(0x00);

        GL11.glStencilFunc(GL11.GL_EQUAL, 1, 0xFF);

        NineSliceUtils.draw(texture, x, y, w, h, cornerSize, texSize,hovered);

        GL11.glDisable(GL11.GL_STENCIL_TEST);
    }

    public static void drawRoundedRect(int x,int y, int w, int h, int r , int color){
        int x1 = x + w;
        int y1 = y + h;
        r = Math.min(r,Math.min(x1-x,y1-y)/2);
        if (r <= 0) {
            DrawContextUtils.fill(x,y,x1,y1,color);
            return;
        }
        DrawContextUtils.fill(x + r, y, x1 - r, y1, color);
        DrawContextUtils.fill(x, y + r, x + r, y1 - r, color);
        DrawContextUtils.fill(x1 - r, y + r, x1, y1 - r, color);

        drawCornerArc(x, y, r, color, false, false);
        drawCornerArc(x1 - r, y, r, color, true, false);
        drawCornerArc(x, y1 - r, r, color, false, true);
        drawCornerArc(x1 - r, y1 - r, r, color, true, true);
    }
    public static void drawRoundedBorder(int x, int y, int x2, int y2, int r, int color) {
        r = Math.min(r, Math.min(x2 - x, y2 - y) / 2);
        if (r <= 0) {
            DrawContextUtils.fill(x, y, x2, y + 1, color);
            DrawContextUtils.fill(x, y2 - 1, x2, y2, color);
            DrawContextUtils.fill(x, y + 1, x + 1, y2 - 1, color);
            DrawContextUtils.fill(x2 - 1, y + 1, x2, y2 - 1, color);
            return;
        }
        DrawContextUtils.fill(x + r, y, x2 - r, y + 1, color);
        DrawContextUtils.fill(x + r, y2 - 1, x2 - r, y2, color);
        DrawContextUtils.fill(x, y + r, x + 1, y2 - r, color);
        DrawContextUtils.fill(x2 - 1, y + r, x2, y2 - r, color);

        drawCornerArc(x, y, r, color, false, false);
        drawCornerArc(x2 - r, y, r, color, true, false);
        drawCornerArc(x, y2 - r, r, color, false, true);
        drawCornerArc(x2 - r, y2 - r, r, color, true, true);
    }

    private static int cornerCut(int i, int r) {
        return (int) Math.round(r - Math.sqrt(Math.max(0.0, (double) r * r - (double) (r - i - 1) * (r - i - 1))));
    }

    private static void drawCornerArc(int cx, int cy, int r, int color, boolean flipX, boolean flipY) {
        for (int i = 0; i < r; i++) {
            drawArcPixel(cx, cy, r, color, flipX, flipY, i, cornerCut(i, r));
        }
        for (int j = 0; j < r; j++) {
            int left = 0;
            while (left < r && cornerCut(left, r) > j) left++;
            if (left < r) drawArcPixel(cx, cy, r, color, flipX, flipY, left, j);
        }
    }

    private static void drawArcPixel(int cx, int cy, int r, int color, boolean flipX, boolean flipY, int u, int v) {
        int px = flipX ? cx + (r - 1 - u) : cx + u;
        int py = flipY ? cy + (r - 1 - v) : cy + v;
        DrawContextUtils.fill(px, py, px + 1, py + 1, color);
    }

    // TODO: migrate other lerped/animated text fields (WaypointField, Config search) to CollapsingField
    public static final class CollapsingField {

        private static final int ICON = 12;
        private static final int MIN_EXPANDED_W = 96;

        private final GuiTextField field;
        private final String placeholder;
        private final LerpUtils.LerpingFloat progress = new LerpUtils.LerpingFloat(0f, 150);
        private final int collapsedW;
        private int x, y, w, h;
        private int scrollX;
        private int drawnW;
        @Getter
        private boolean active;
        private Consumer<String> onChange;

        public CollapsingField(String placeholder, int collapsedW) {
            this.field = GuiScreenUtils.createTextField(MinecraftCompat.getFontRenderer(), 0, 0, 0, 0);
            GuiScreenUtils.setTextFieldBackground(field, false);
            GuiScreenUtils.setTextFieldCanLoseFocus(field, true);
            GuiScreenUtils.setTextFieldMaxLength(field, 64);
            this.placeholder = placeholder;
            this.collapsedW = Math.max(ICON + 4, collapsedW);
        }

        public CollapsingField bounds(int x, int y, int w, int h) {
            this.x = x;
            this.y = y;
            this.w = Math.max(collapsedW, w);
            this.h = h;
            return this;
        }

        public CollapsingField onChange(Consumer<String> handler) {
            this.onChange = handler;
            return this;
        }

        public String value() {
            String text = field.getText();
            return text == null ? "" : text;
        }

        public void activate() {
            field.setFocused(true);
            GuiScreenUtils.cursorTextFieldToEnd(field);
            scrollX = 0;
            active = true;
        }

        public void deactivate() {
            field.setFocused(false);
            active = false;
        }

        public void render(int border, int mutedColor) {
            boolean expanded = active || !value().isEmpty();
            float target = expanded ? 1f : 0f;
            if (progress.getTarget() != target) {
                progress.resetTimer();
                progress.setTarget(target);
            }
            progress.tick();

            float amount = progress.getValue();
            float eased = 1f - (float) Math.pow(1f - amount, 3);
            FontRenderer font = MinecraftCompat.getFontRenderer();
            int textW = font.getStringWidth(value()) + 14;
            int openW = Math.min(w, Math.max(MIN_EXPANDED_W, textW));
            drawnW = Math.round(collapsedW + (openW - collapsedW) * eased);

            GuiScreenUtils.setX(field, x);
            GuiScreenUtils.setY(field, y);
            GuiScreenUtils.setW(field, drawnW);
            GuiScreenUtils.setH(field, h);
            DrawContextUtils.fill(x, y, x + drawnW, y + h, 0x66000000);
            DrawContextUtils.fill(x, y, x + drawnW, y + 1, border);
            DrawContextUtils.fill(x, y + h - 1, x + drawnW, y + h, border);
            DrawContextUtils.fill(x, y, x + 1, y + h, border);
            DrawContextUtils.fill(x + drawnW - 1, y, x + drawnW, y + h, border);
            TextureCompat.drawBoundTextured(Resources.SEARCH_ICON, x + 2, y + (h - ICON) / 2f, ICON, ICON, 0f, 0f, 1f, 1f);

            int textX = x + ICON + 4;
            int inputW = drawnW - ICON - 8;
            if (inputW <= 0) return;
            scrollX = TextFieldUtils.computeScrollX(font, value(), GuiScreenUtils.getTextFieldCursor(field), inputW, scrollX);
            DrawContextUtils.enableScissor(textX, y, inputW, h);
            try {
                TextFieldUtils.renderInput(font, field, textX, y, inputW, h, scrollX);
                if (value().isEmpty()) {
                    DrawContextUtils.drawText(font, placeholder, textX + 4, y + (h - 8) / 2, mutedColor, false);
                }
            } finally {
                DrawContextUtils.disableScissor();
            }
        }

        public boolean mouseClicked(int mouseX, int mouseY, int button) {
            if (button != 0) return false;
            boolean inside = mouseX >= x && mouseX < x + drawnW && mouseY >= y && mouseY < y + h;
            if (active && !inside) {
                deactivate();
                return false;
            }
            if (!inside) return false;
            if (!active) activate();
            GuiScreenUtils.focusTextFieldOnClick(field, mouseX, mouseY);
            field.mouseClicked(mouseX, mouseY, button);
            return true;
        }

        public boolean consumeBeforeVanilla(int keyCode) {
            if (!active || (!KeybindHelper.isEscapeKey(keyCode) && !KeybindHelper.isEnterKey(keyCode))) return false;
            deactivate();
            return true;
        }

        public boolean keyTyped(char typedChar, int keyCode) {
            if (!active) return false;
            boolean used = GuiScreenUtils.typeTextField(field, typedChar, keyCode);
            if (used && onChange != null) onChange.accept(value());
            return true;
        }
    }
}