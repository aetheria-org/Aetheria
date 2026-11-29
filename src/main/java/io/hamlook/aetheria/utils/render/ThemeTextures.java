package io.hamlook.aetheria.utils.render;

import io.hamlook.aetheria.Resources;
import io.hamlook.aetheria.utils.compat.TextureCompat;
import net.minecraft.util.ResourceLocation;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.util.concurrent.ConcurrentHashMap;

public final class ThemeTextures {

    public static final int PANEL_SIZE = 64;
    public static final int SHADOW_W = 64;
    public static final int SHADOW_H = 16;

    private static final int SUPERSAMPLE = 8;
    private static final int[] PREWARM_RADII = {3, 4, 5, 6};
    private static final ConcurrentHashMap<Integer, ResourceLocation> PANELS = new ConcurrentHashMap<>();
    private static final ConcurrentHashMap<Integer, ResourceLocation> RINGS = new ConcurrentHashMap<>();
    private static boolean loaded;

    private ThemeTextures() {
    }

    public static void ensure() {
        if (loaded) return;
        loaded = true;
        TextureCompat.uploadTexture(Resources.THEME_SHADOW, softShadow(), true);
        for (int radius : PREWARM_RADII) {
            panel(radius);
            ring(radius);
        }
    }

    public static ResourceLocation panel(int radius) {
        return PANELS.computeIfAbsent(radius, value -> {
            ResourceLocation location = Resources.themeRounded(value);
            TextureCompat.uploadTexture(location, roundedPanel(value), true);
            return location;
        });
    }

    public static ResourceLocation ring(int radius) {
        return RINGS.computeIfAbsent(radius, value -> {
            ResourceLocation location = Resources.themeRing(value);
            TextureCompat.uploadTexture(location, roundedRing(value), true);
            return location;
        });
    }

    public static ResourceLocation shadow() {
        ensure();
        return Resources.THEME_SHADOW;
    }

    private static BufferedImage roundedPanel(int radius) {
        int scale = SUPERSAMPLE;
        BufferedImage large = new BufferedImage(PANEL_SIZE * scale, PANEL_SIZE * scale, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = large.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setColor(new Color(0xFFFFFFFF, true));
        graphics.fillRoundRect(0, 0, PANEL_SIZE * scale, PANEL_SIZE * scale,
                radius * scale * 2, radius * scale * 2);
        graphics.dispose();
        return downscale(large);
    }

    private static BufferedImage roundedRing(int radius) {
        int scale = SUPERSAMPLE;
        int inner = Math.max(1, radius - 2);
        int inset = (radius - inner) * scale;
        int innerSize = (PANEL_SIZE - 2 * (radius - inner)) * scale;
        BufferedImage large = new BufferedImage(PANEL_SIZE * scale, PANEL_SIZE * scale, BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = large.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        graphics.setColor(new Color(0xFFFFFFFF, true));
        graphics.fillRoundRect(0, 0, PANEL_SIZE * scale, PANEL_SIZE * scale,
                radius * scale * 2, radius * scale * 2);
        graphics.setComposite(AlphaComposite.Clear);
        graphics.fillRoundRect(inset, inset, innerSize, innerSize, inner * scale * 2, inner * scale * 2);
        graphics.dispose();
        return downscale(large);
    }

    private static BufferedImage downscale(BufferedImage large) {
        BufferedImage result = new BufferedImage(PANEL_SIZE, PANEL_SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D target = result.createGraphics();
        target.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        target.drawImage(large, 0, 0, PANEL_SIZE, PANEL_SIZE, null);
        target.dispose();
        return result;
    }

    private static BufferedImage softShadow() {
        BufferedImage result = new BufferedImage(SHADOW_W, SHADOW_H, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < SHADOW_H; y++) {
            for (int x = 0; x < SHADOW_W; x++) {
                double dx = (x + 0.5 - SHADOW_W / 2.0) / (SHADOW_W / 2.0);
                double dy = (y + 0.5 - SHADOW_H / 2.0) / (SHADOW_H / 2.0);
                double distance = Math.sqrt(dx * dx + dy * dy);
                double falloff = Math.max(0.0, 1.0 - distance);
                falloff = falloff * falloff * (3.0 - 2.0 * falloff);
                result.setRGB(x, y, ((int) Math.round(falloff * 110.0)) << 24);
            }
        }
        return result;
    }
}
