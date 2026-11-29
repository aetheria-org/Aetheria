package io.hamlook.aetheria.features.cosmetics.iconographics.modules;

import io.hamlook.aetheria.features.cosmetics.iconographics.IconographicContext;

/** A section that draws part of an iconographic tooltip. */
public interface IconographicModule {
    /** Draw this section and return the vertical space it consumed. */
    int render(IconographicContext context);
}
