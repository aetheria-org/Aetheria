package io.hamlook.aetheria;

import io.hamlook.aetheria.core.moulconfig.editors.ChromaColour;

import io.hamlook.aetheria.utils.compat.DrawContextUtils;
import io.hamlook.aetheria.utils.compat.GlStateManagerCompat;
import io.hamlook.aetheria.utils.compat.TextureCompat;
import io.hamlook.aetheria.utils.LerpUtils;
import io.hamlook.aetheria.utils.render.NineSliceUtils;
import io.hamlook.aetheria.utils.render.RectBatch;
import io.hamlook.aetheria.utils.render.RenderUtils;
import io.hamlook.aetheria.utils.render.TextRenderUtils;
import io.hamlook.aetheria.utils.render.ThemeTextures;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.util.ResourceLocation;

import java.awt.Color;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;
import java.util.function.DoubleConsumer;

public final class ThemeContext {

    public static final int DIM = 0xCC000000;
    public static final int PANEL = 0xFF202020;
    public static final int INSET = 0xFF171717;
    public static final int LINE = 0xFF2D2D2D;
    public static final int EDGE = 0xFF101010;
    public static final int BTN = 0xFF2D2D2D;
    public static final int BTN_BORDER = 0xFF3F3F3F;
    public static final int BTN_HOVER = 0xFF383838;
    public static final int ACCENT = 0xFF02AEAE;
    public static final int ACCENT_HOVER = 0xFF19C2C2;
    public static final int ACCENT_ON = 0xFF031A1A;
    public static final int SUCCESS = 0xFF55FF55;
    public static final int DANGER = 0xFFFF5555;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int MUTED = 0xFF8D8D8D;
    public static final int OVERLAY = 0x66000000;
    public static final int SURFACE_WINDOW = 0xFF141414;
    public static final int SURFACE_PANEL = 0xFF1C1C1C;
    public static final int SURFACE_ROW = 0xFF262626;
    public static final int SURFACE_ROW_HOVER = 0xFF303030;
    public static final int SURFACE_LIFT = 0xFF1B2126;
    public static final int SURFACE_DEEP = 0xFF11161B;
    public static final int SURFACE_DIVIDER = 0x10FFFFFF;
    public static final int POP_MS = 180;
    private static final float POP_FADE_PART = 0.45f;
    public static final int CORNER_RADIUS = 3;

    public static final int PAD = 8;
    public static final int SIDE_PAD = 12;
    public static final int HEADER_H = 26;
    public static final int ACTIVE_H = 44;
    public static final int TAB_H = 22;
    public static final int TOOLBAR_H = 28;
    public static final int ROW_H = 34;
    public static final int TABLE_H = 22;
    public static final int FOOT_H = 22;
    public static final int BTN_H = 16;
    public static final int SMALL_H = 14;
    public static final int FIELD_H = 24;
    public static final int LINE_H = 10;

    public static final int TEXTURED_BUTTON_W = 48;
    public static final int TEXTURED_BUTTON_H = 16;
    public static final int TEXTURED_TOGGLE_W = 48;
    public static final int TEXTURED_TOGGLE_H = 14;
    private static final int TEXTURED_SLIDER_H = 16;

    private ThemeContext() {
    }

    public static int width(FontRenderer fr, String text) {
        return DrawContextUtils.getStringWidth(fr, text == null ? "" : text);
    }

    public static void text(FontRenderer fr, String s, int x, int y, int color) {
        DrawContextUtils.drawText(fr, s == null ? "" : s, x, y, color, false);
    }

    public static void textCenter(FontRenderer fr, String s, int cx, int y, int color) {
        DrawContextUtils.drawText(fr, s == null ? "" : s, cx - width(fr, s) / 2, y, color, false);
    }

    public static void textRight(FontRenderer fr, String s, int right, int y, int color) {
        DrawContextUtils.drawText(fr, s == null ? "" : s, right - width(fr, s), y, color, false);
    }

    public static String fit(FontRenderer fr, String text, int maxWidth) {
        if (text == null) return "";
        if (maxWidth <= 0) return "";
        if (width(fr, text) <= maxWidth) return text;
        int lo = 0, hi = text.length();
        while (lo < hi) {
            int mid = (lo + hi + 1) / 2;
            if (width(fr, text.substring(0, mid) + "...") <= maxWidth) lo = mid;
            else hi = mid - 1;
        }
        return lo == 0 ? "" : text.substring(0, lo) + "...";
    }

    private static boolean batching;

    private static void batch(Runnable draw) {
        //#if MC < 1.16
        RectBatch.begin();
        batching = true;
        try {
            draw.run();
        } finally {
            batching = false;
            RectBatch.end();
        }
        //#else
        //$$ draw.run();
        //#endif
    }

    public static void rect(int x, int y, int w, int h, int color) {
        if (w <= 0 || h <= 0) return;
        //#if MC < 1.16
        if (batching) {
            RectBatch.rect(x, y, x + w, y + h, color);
            return;
        }
        //#endif
        DrawContextUtils.fill(x, y, x + w, y + h, color);
    }

    public static void rounded(int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (r == 0) {
            rect(x, y, w, h, color);
            return;
        }
        rect(x + r, y, w - 2 * r, h, color);
        rect(x, y + r, w, h - 2 * r, color);
        for (int i = 0; i < r; i++) {
            int cut = cornerCut(r, i);
            rect(x + cut, y + i, w - 2 * cut, 1, color);
            rect(x + cut, y + h - 1 - i, w - 2 * cut, 1, color);
        }
    }

    public static int cornerCut(int r, int d) {
        if (d >= r) return 0;
        return (int) Math.round(r - Math.sqrt(Math.max(0.0, (double) r * r - (double) (r - d - 1) * (r - d - 1))));
    }

    public static void outline(int x, int y, int w, int h, int thickness, int color) {
        rect(x, y, w, thickness, color);
        rect(x, y + h - thickness, w, thickness, color);
        rect(x, y + thickness, thickness, h - 2 * thickness, color);
        rect(x + w - thickness, y + thickness, thickness, h - 2 * thickness, color);
    }

    public static void border(int x, int y, int w, int h, int color) {
        if (w <= 0 || h <= 0) return;
        batch(() -> {
            rect(x, y, w, 1, color);
            rect(x, y + h - 1, w, 1, color);
            rect(x, y, 1, h, color);
            rect(x + w - 1, y, 1, h, color);
        });
    }

    public static void bevel(int x, int y, int w, int h, int light, int dark) {
        bevel(x, y, w, h, 0, light, dark);
    }

    public static void bevel(int x, int y, int w, int h, int r, int light, int dark) {
        if (w <= 0 || h <= 0) return;
        r = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        rect(x + r, y, w - 2 * r, 1, light);
        rect(x, y + r, 1, h - 2 * r, light);
        rect(x + r, y + h - 1, w - 2 * r, 1, dark);
        rect(x + w - 1, y + r, 1, h - 2 * r, dark);
    }

    public static void recess(int x, int y, int w, int h, int light, int dark) {
        recess(x, y, w, h, 0, light, dark);
    }

    public static void recess(int x, int y, int w, int h, int r, int light, int dark) {
        bevel(x, y, w, h, r, dark, light);
    }

    /** Draws the shared raised surface used by cards and grouped controls. */
    public static void panel(int x, int y, int w, int h) {
        panel(x, y, w, h, PANEL);
    }

    public static void panel(int x, int y, int w, int h, int fill) {
        batch(() -> {
            rounded(x, y, w, h, CORNER_RADIUS, fill);
            bevel(x, y, w, h, CORNER_RADIUS, mixArgb(fill, TEXT, 0.10f), mixArgb(fill, EDGE, 0.35f));
        });
    }

    public static void panel(int x, int y, int w, int h, float alpha) {
        panel(x, y, w, h, PANEL, alpha);
    }

    public static void panel(int x, int y, int w, int h, int fill, float alpha) {
        batch(() -> {
            rounded(x, y, w, h, CORNER_RADIUS, withAlpha(fill, alpha));
            bevel(x, y, w, h, CORNER_RADIUS, withAlpha(mixArgb(fill, TEXT, 0.10f), alpha), withAlpha(mixArgb(fill, EDGE, 0.35f), alpha));
        });
    }

    /** Draws the inset surface used for lists, text fields and preview areas. */
    public static void inset(int x, int y, int w, int h) {
        batch(() -> {
            rounded(x, y, w, h, CORNER_RADIUS, INSET);
            recess(x, y, w, h, CORNER_RADIUS, mixArgb(INSET, TEXT, 0.06f), mixArgb(INSET, EDGE, 0.45f));
        });
    }

    public static void inset(int x, int y, int w, int h, float alpha) {
        batch(() -> {
            rounded(x, y, w, h, CORNER_RADIUS, withAlpha(INSET, alpha));
            recess(x, y, w, h, CORNER_RADIUS, withAlpha(mixArgb(INSET, TEXT, 0.06f), alpha), withAlpha(mixArgb(INSET, EDGE, 0.45f), alpha));
        });
    }

    public static void shadow(int x, int y, int w, int h, int r, float alpha) {
        if (alpha <= 0f) return;
        batch(() -> {
            float[] strength = {0.04f, 0.06f, 0.08f};
            for (int i = 0; i < strength.length; i++) {
                int spread = strength.length - i;
                rounded(x - spread, y - spread, w + spread * 2, h + spread * 2, r + spread,
                        withAlpha(0xFF000000, strength[i] * alpha));
            }
        });
    }

    public static void gradient(int x, int y, int w, int h, int top, int bottom, int bands) {
        if (w <= 0 || h <= 0) return;
        batch(() -> {
            int count = Math.max(1, bands);
            int start = h / count;
            int used = 0;
            for (int i = 0; i < count; i++) {
                int bh = i == count - 1 ? h - used : start;
                rect(x, y + used, w, bh, mixArgb(top, bottom, i / (float) Math.max(1, count - 1)));
                used += bh;
            }
        });
    }

    public static void gradientRounded(int x, int y, int w, int h, int r, int top, int bottom, int bands) {
        if (w <= 0 || h <= 0) return;
        int radius = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        batch(() -> {
            rounded(x, y, w, h, radius, bottom);
            int count = Math.max(1, bands);
            int step = Math.max(1, h / count);
            int used = 0;
            for (int i = 0; i < count; i++) {
                int bh = Math.min(step, h - used);
                int color = mixArgb(top, bottom, i / (float) Math.max(1, count - 1));
                if (i == 0 && radius > 0) rounded(x, y, w, bh, Math.min(radius, bh / 2), color);
                else rect(x, y + used, w, bh, color);
                used += bh;
            }
        });
    }

    public static void scrollFade(int x, int y, int w, int h, boolean fromTop) {
        if (w <= 0 || h <= 0) return;
        batch(() -> {
            int bands = 3;
            int bh = Math.max(1, h / bands);
            for (int i = 0; i < bands; i++) {
                float a = (fromTop ? bands - i : i + 1) / (float) (bands + 1) * 0.14f;
                int by = fromTop ? y + i * bh : y + h - (i + 1) * bh;
                rect(x, by, w, bh, withAlpha(0xFF000000, a));
            }
        });
    }

    public static void fillGradientV(int x, int y, int w, int h, int top, int bottom) {
        if (w <= 0 || h <= 0) return;
        //#if MC < 1.21
        //#else
        //$$ DrawContextUtils.flushIfPresent();
        //#endif
        RenderUtils.drawGradientRect(0, x, y, x + w, y + h, top, bottom);
    }

    public static void roundedGradientV(int x, int y, int w, int h, int r, int top, int bottom) {
        if (w <= 0 || h <= 0) return;
        int radius = Math.max(0, Math.min(r, Math.min(w, h) / 2));
        if (radius == 0) {
            fillGradientV(x, y, w, h, top, bottom);
            return;
        }
        fillGradientV(x, y + radius, w, h - 2 * radius,
                mixArgb(top, bottom, radius / (float) h),
                mixArgb(top, bottom, (h - radius) / (float) h));
        batch(() -> {
            for (int i = 0; i < radius; i++) {
                int cut = cornerCut(radius, i);
                rect(x + cut, y + i, w - 2 * cut, 1, mixArgb(top, bottom, (i + 0.5f) / h));
                rect(x + cut, y + h - 1 - i, w - 2 * cut, 1, mixArgb(top, bottom, (h - 1 - i + 0.5f) / h));
            }
        });
    }

    public static void fadeRule(int centerX, int y, int width, int color) {
        int segments = Math.max(1, width / 4);
        int startX = centerX - width / 2;
        batch(() -> {
            for (int i = 0; i < segments; i++) {
                float u = (i + 0.5f) / segments;
                rect(startX + i * 4, y, 4, 1, withAlpha(color, (float) Math.sin(Math.PI * u)));
            }
        });
    }

    public static void shimmer(int x, int y, int w, int h, int color) {
        float phase = (System.currentTimeMillis() % 1400) / 1400f;
        float bandW = w * 0.5f;
        float bandX = x - bandW + phase * (w + bandW);
        batch(() -> {
            for (int k = 0; k < 12; k++) {
                float u = (k + 0.5f) / 12;
                float a = 0.10f * (float) Math.sin(Math.PI * u);
                rect(Math.round(bandX + k * bandW / 12), y, (int) Math.ceil(bandW / 12) + 1, h, withAlpha(color, a));
            }
        });
    }

    public static void pill(FontRenderer fr, String label, int x, int y, int fill, int textColor) {
        int w = width(fr, label) + 10;
        smoothRounded(x, y, w, 12, 3, fill);
        textCenter(fr, label, x + w / 2, y + 2, textColor);
    }

    public static void segmented(FontRenderer fr, HitList hits, int x, int y, int w, int h,
                                 String first, String second, int selected, float slide,
                                 Runnable firstAction, Runnable secondAction) {
        int half = w / 2;
        smoothRounded(x, y, w, h, 5, INSET);
        smoothRounded(x + 2 + (int) (slide * half), y + 2, half - 4, h - 4, 4, ACCENT);
        int textY = y + (h - 8) / 2;
        textCenter(fr, fit(fr, first, half - 10), x + half / 2, textY, selected == 0 ? ACCENT_ON : MUTED);
        textCenter(fr, fit(fr, second, half - 10), x + half + half / 2, textY, selected == 1 ? ACCENT_ON : MUTED);
        hits.add(x, y, half, h, null, firstAction);
        hits.add(x + half, y, w - half, h, null, secondAction);
    }

    public static void accentButton(FontRenderer fr, HitList hits, String label, int x, int y, int w, int h,
                                    Runnable action) {
        boolean hover = hits.hover(x, y, w, h);
        smoothRounded(x, y, w, h, 5, hover ? ACCENT_HOVER : ACCENT);
        textCenter(fr, fit(fr, label, w - 8), x + w / 2, y + (h - 8) / 2, ACCENT_ON);
        hits.add(x, y, w, h, null, action);
    }

    public static void outlineButton(FontRenderer fr, HitList hits, String label, int x, int y, int w, int h,
                                     int color, Runnable action) {
        boolean hover = hits.hover(x, y, w, h);
        smoothRing(x, y, w, h, 5, hover ? mixArgb(color, TEXT, 0.18f) : color);
        textCenter(fr, fit(fr, label, w - 8), x + w / 2, y + (h - 8) / 2, hover ? TEXT : color);
        hits.add(x, y, w, h, null, action);
    }

    public static void ghostButton(FontRenderer fr, HitList hits, String label, int x, int y, int w, int h,
                                   int textColor, Runnable action) {
        boolean hover = hits.hover(x, y, w, h);
        smoothRounded(x, y, w, h, 5, withAlpha(TEXT, hover ? 0.14f : 0.08f));
        textCenter(fr, fit(fr, label, w - 8), x + w / 2, y + (h - 8) / 2, textColor);
        hits.add(x, y, w, h, null, action);
    }

    public static void textScaled(FontRenderer fr, String s, float x, float y, float scale, int color) {
        GlStateManagerCompat.pushMatrix();
        try {
            GlStateManagerCompat.translate(x, y, 0.0);
            GlStateManagerCompat.scale(scale, scale, 1f);
            text(fr, s, 0, 0, color);
        } finally {
            GlStateManagerCompat.popMatrix();
        }
    }

    public static void smoothRounded(int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        NineSliceUtils.draw(ThemeTextures.panel(r), x, y, w, h, r, 64, new Color(color, true));
    }

    public static void smoothRing(int x, int y, int w, int h, int r, int color) {
        if (w <= 0 || h <= 0) return;
        NineSliceUtils.draw(ThemeTextures.ring(r), x, y, w, h, r, 64, new Color(color, true));
    }

    public static void softShadow(int centerX, int centerY, int w, int h) {
        TextureCompat.drawBoundTextured(ThemeTextures.shadow(),
                centerX - w / 2f, centerY - h / 2f, w, h, 0f, 0f, 1f, 1f);
    }

    public static void scrollbar(int x, int y, int h, int thumbY, int thumbH) {
        rect(x, y, 3, h, withAlpha(TEXT, 0.08f));
        rounded(x, thumbY, 3, thumbH, 1, ACCENT);
    }

    public static void divider(int x, int y, int w) {
        rect(x, y, w, 1, LINE);
    }

    public static int argbOf(String chroma) {
        try {
            return ChromaColour.specialToChromaRGB(chroma);
        } catch (Exception e) {
            return 0xFFFFFFFF;
        }
    }

    public static int withAlpha(int argb, float alpha) {
        int a = (int) (((argb >>> 24) & 0xff) * LerpUtils.clampZeroOne(alpha));
        return (a << 24) | (argb & 0x00FFFFFF);
    }

    public static float popAlpha(float progress) {
        return LerpUtils.clampZeroOne(progress / POP_FADE_PART);
    }

    public static float popScale(float progress, float minScale) {
        float t = LerpUtils.clampZeroOne((progress - POP_FADE_PART) / (1f - POP_FADE_PART));
        return minScale + (1f - minScale) * t * (2f - t);
    }

    public static float popOffset(float progress, float distance) {
        float t = LerpUtils.clampZeroOne((progress - POP_FADE_PART) / 0.25f);
        return distance * (1f - t * (2f - t));
    }

    public static int mixArgb(int from, int to, float t) {
        t = LerpUtils.clampZeroOne(t);
        int r = interpolate(from, to, t, 16);
        int g = interpolate(from, to, t, 8);
        int b = interpolate(from, to, t, 0);
        int a = interpolate(from, to, t, 24);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    private static int interpolate(int from, int to, float t, int shift) {
        int a = (from >>> shift) & 0xff;
        int b = (to >>> shift) & 0xff;
        return Math.round(a + (b - a) * t);
    }

    public static int buttonWidth(FontRenderer fr, String label) {
        return Math.max(28, width(fr, label) + 12);
    }

    public static int button(HitList hits, FontRenderer fr, String label, int x, int y, int w, int h, boolean primary, boolean danger, Runnable action, String tooltip) {
        boolean hover = hits.hover(x, y, w, h);
        buttonVisual(fr, label, x, y, w, h, primary, danger, hover);
        hits.add(x, y, w, h, tooltip, action);
        return w;
    }

    /** Draws a themed button when the owning UI handles its own input. */
    public static void buttonVisual(FontRenderer fr, String label, int x, int y, int w, int h,
                                    boolean primary, boolean danger, boolean hover) {
        batch(() -> {
            if (primary) {
                rounded(x, y, w, h, CORNER_RADIUS, hover ? ACCENT_HOVER : ACCENT);
                bevel(x, y, w, h, CORNER_RADIUS, mixArgb(ACCENT_HOVER, TEXT, 0.12f), mixArgb(ACCENT_HOVER, EDGE, 0.40f));
            } else {
                int fill = hover ? BTN_HOVER : BTN;
                rounded(x, y, w, h, CORNER_RADIUS, fill);
                bevel(x, y, w, h, CORNER_RADIUS, mixArgb(fill, TEXT, 0.12f), mixArgb(fill, EDGE, 0.40f));
            }
        });
        int color = primary ? ACCENT_ON : danger ? DANGER : TEXT;
        textCenter(fr, fit(fr, label, w - 8), x + w / 2, y + (h - 8) / 2, color);
    }

    public static void buttonDisabled(FontRenderer fr, String label, int x, int y, int w, int h) {
        smoothRounded(x, y, w, h, CORNER_RADIUS, INSET);
        textCenter(fr, fit(fr, label, w - 8), x + w / 2, y + (h - 8) / 2, MUTED);
    }

    public static void texturedButton(FontRenderer fr, String label, int x, int y, int maxTextWidth) {
        GlStateManagerCompat.color(1, 1, 1, 1);
        TextureCompat.drawBoundTextured(Resources.button_tex, x, y, TEXTURED_BUTTON_W, TEXTURED_BUTTON_H, 0, 0, 1, 1);
        if (label != null) {
            TextRenderUtils.drawStringCenteredScaledMaxWidth(label, fr, x + TEXTURED_BUTTON_W / 2f, y + 8, false, maxTextWidth, 0xFF303030);
        }
    }

    public static void texturedToggle(int x, int y, float fraction) {
        GlStateManagerCompat.color(1, 1, 1, 1);
        TextureCompat.drawBoundTextured(Resources.BAR, x, y, TEXTURED_TOGGLE_W, TEXTURED_TOGGLE_H, 0, 0, 1, 1);
        int frame = (int) (LerpUtils.sigmoidZeroOne(fraction) * 36);
        ResourceLocation knob = Resources.ON;
        if (frame < 3) knob = Resources.OFF;
        else if (frame < 13) knob = Resources.ONE;
        else if (frame < 23) knob = Resources.TWO;
        else if (frame < 33) knob = Resources.THREE;
        TextureCompat.drawBoundTextured(knob, x + frame, y, 12, TEXTURED_TOGGLE_H, 0, 0, 1, 1);
    }

    public static void texturedSlider(int x, int y, int w, float v, float min, float max) {
        float amount = max <= min ? 0 : LerpUtils.clampZeroOne((v - min) / (max - min));
        int filled = (int) (w * amount);

        GlStateManagerCompat.color(1, 1, 1, 1);
        TextureCompat.drawBoundTextured(Resources.slider_on_cap, x, y, 4, TEXTURED_SLIDER_H, 0, 0, 1, 1);
        TextureCompat.drawBoundTextured(Resources.slider_off_cap, x + w - 4, y, 4, TEXTURED_SLIDER_H, 0, 0, 1, 1);

        if (filled > 5) {
            TextureCompat.drawBoundTextured(Resources.slider_on_segment, x + 4, y, filled - 4, TEXTURED_SLIDER_H, 0, 0, 1, 1);
        }
        if (filled < w - 5) {
            TextureCompat.drawBoundTextured(Resources.slider_off_segment, x + filled, y, w - 4 - filled, TEXTURED_SLIDER_H, 0, 0, 1, 1);
        }

        for (int i = 1; i < 4; i++) {
            int notchX = x + w * i / 4 - 1;
            TextureCompat.drawBoundTextured(
                    notchX > x + filled ? Resources.slider_off_notch : Resources.slider_on_notch,
                    notchX, y + (TEXTURED_SLIDER_H - 4f) / 2, 2, 4, 0, 0, 1, 1);
        }

        TextureCompat.drawBoundTextured(Resources.slider_button_new, x + filled - 4, y, 8, TEXTURED_SLIDER_H, 0, 0, 1, 1);
    }

    public static void toggle(HitList hits, int x, int y, float frac, Runnable action, String tooltip) {
        int w = 30, h = 16;
        int trackOn = mixArgb(INSET, ACCENT, 0.35f);
        int knobX = x + 2 + Math.round(LerpUtils.clampZeroOne(frac) * (w - 2 - 12 - 2));
        batch(() -> {
            rounded(x, y, w, h, CORNER_RADIUS, mixArgb(INSET, trackOn, frac));
            bevel(x, y, w, h, CORNER_RADIUS, mixArgb(INSET, TEXT, 0.06f), mixArgb(INSET, EDGE, 0.45f));
            rounded(knobX, y + 3, 12, 10, 2, mixArgb(MUTED, ACCENT, frac));
        });
        hits.add(x, y, w, h, tooltip, action);
    }

    public static void slider(int x, int y, int w, double value, double min, double max) {
        int trackY = y + 8;
        double frac = max <= min ? 0 : (value - min) / (max - min);
        frac = Math.max(0, Math.min(1, frac));
        int filled = (int) Math.round(w * frac);
        int knobX = x + filled - 2;
        batch(() -> {
            rounded(x, trackY, w, 4, 2, LINE);
            rounded(x, trackY, filled, 4, 2, ACCENT);
            rounded(Math.max(x - 2, Math.min(x + w - 2, knobX)), trackY - 3, 4, 10, 2, TEXT);
        });
    }

    public static final class SliderDrag {
        private final int x, w;
        private final double min, max, step;
        private final DoubleConsumer apply;

        public SliderDrag(int x, int w, double min, double max, double step, DoubleConsumer apply) {
            this.x = x;
            this.w = w;
            this.min = min;
            this.max = max;
            this.step = step;
            this.apply = apply;
        }

        public void applyAt(int mouseX) {
            double frac = w <= 0 ? 0 : (mouseX - x) / (double) w;
            frac = Math.max(0, Math.min(1, frac));
            double v = min + frac * (max - min);
            v = Math.round(v / step) * step;
            v = Math.max(min, Math.min(max, v));
            apply.accept(v);
        }
    }

    public static String valueLabel(double v) {
        if (v == Math.floor(v)) return String.valueOf((long) v);
        return String.valueOf(Math.round(v * 10.0) / 10.0);
    }

    public static final class Hit {
        public final int x, y, w, h;
        public final String tooltip;
        public final Runnable action;

        Hit(int x, int y, int w, int h, String tooltip, Runnable action) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
            this.tooltip = tooltip;
            this.action = action;
        }

        public boolean inside(int mx, int my) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }
    }

    public static final class HitList {
        private final List<Hit> hits = new ArrayList<>();
        private final Deque<int[]> clips = new ArrayDeque<>();
        private int cx0, cy0, cx1, cy1;
        private int mouseX = -1, mouseY = -1;

        public void clear(int mouseX, int mouseY) {
            hits.clear();
            clips.clear();
            this.mouseX = mouseX;
            this.mouseY = mouseY;
            cx0 = 0;
            cy0 = 0;
            cx1 = Integer.MAX_VALUE / 2;
            cy1 = Integer.MAX_VALUE / 2;
        }

        public int mouseX() {
            return mouseX;
        }

        public int mouseY() {
            return mouseY;
        }

        public void setMouse(int mouseX, int mouseY) {
            this.mouseX = mouseX;
            this.mouseY = mouseY;
        }

        public void clip(int x, int y, int w, int h) {
            clips.push(new int[]{cx0, cy0, cx1, cy1});
            cx0 = Math.max(cx0, x);
            cy0 = Math.max(cy0, y);
            cx1 = Math.min(cx1, x + w);
            cy1 = Math.min(cy1, y + h);
        }

        public void unclip() {
            if (clips.isEmpty()) return;
            int[] c = clips.pop();
            cx0 = c[0];
            cy0 = c[1];
            cx1 = c[2];
            cy1 = c[3];
        }

        public void add(int x, int y, int w, int h, String tooltip, Runnable action) {
            int x0 = Math.max(x, cx0);
            int y0 = Math.max(y, cy0);
            int x1 = Math.min(x + w, cx1);
            int y1 = Math.min(y + h, cy1);
            if (x1 <= x0 || y1 <= y0) return;
            hits.add(new Hit(x0, y0, x1 - x0, y1 - y0, tooltip, action));
        }

        public boolean hover(int x, int y, int w, int h) {
            if (mouseX < 0) return false;
            if (mouseX < cx0 || mouseX >= cx1 || mouseY < cy0 || mouseY >= cy1) return false;
            return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
        }

        public Hit topAt(int mx, int my) {
            if (mx < cx0 || mx >= cx1 || my < cy0 || my >= cy1) return null;
            for (int i = hits.size() - 1; i >= 0; i--) {
                Hit hit = hits.get(i);
                if (hit.inside(mx, my)) return hit;
            }
            return null;
        }

        public boolean click(int mx, int my) {
            Hit hit = topAt(mx, my);
            if (hit == null) return false;
            if (hit.action != null) hit.action.run();
            return true;
        }
    }
}
