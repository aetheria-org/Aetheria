package io.hamlook.aetheria.features.capes.ui;

import io.hamlook.aetheria.Resources;
import io.hamlook.aetheria.utils.compat.TextureCompat;
import io.hamlook.aetheria.utils.render.ThemeTextures;

import java.awt.image.BufferedImage;

public final class CapeTextures {

    public static final int SKIN_SIZE = 64;

    private static boolean loaded;

    private CapeTextures() {
    }

    public static void ensure() {
        ThemeTextures.ensure();
        if (loaded) return;
        loaded = true;
        TextureCompat.uploadTexture(Resources.CAPE_TRANSPARENT_SKIN, transparentSkin(), true);
    }

    private static BufferedImage transparentSkin() {
        return new BufferedImage(SKIN_SIZE, SKIN_SIZE, BufferedImage.TYPE_INT_ARGB);
    }
}
