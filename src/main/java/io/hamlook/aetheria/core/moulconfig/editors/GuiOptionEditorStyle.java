// SPDX-License-Identifier: LGPL-3.0-only
// Derived from MoulConfig (https://github.com/NotEnoughUpdates/MoulConfig)

package io.hamlook.aetheria.core.moulconfig.editors;

import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigProcessor;
import io.hamlook.aetheria.utils.compat.MouseCompat;

import java.util.stream.Collectors;

public class GuiOptionEditorStyle extends GuiOptionEditorDropdown {

    public GuiOptionEditorStyle(ConfigProcessor.ProcessedOption option, int selected) {
        super(option, Textures.styles.stream().map(t -> t.displayName).collect(Collectors.toList()).toArray(new String[]{}), selected, true);
    }

    @Override
    public boolean mouseInputOverlay(int x, int y, int width, int mouseX, int mouseY) {
        return mouseInputOverlay(x, y, width, mouseX, mouseY, MouseCompat.getEventButton(), MouseCompat.getEventButtonState());
    }

    @Override
    public boolean mouseInputOverlay(int x, int y, int width, int mouseX, int mouseY, int button, boolean pressed) {
        if (!pressed || button != 0 || !overlayActive() || isOverHeader(x, y, width, mouseX, mouseY)) {
            return false;
        }

        boolean wasOpen = open;
        closeOverlay();
        if (!wasOpen) return true;

        int ordinal = overlayOrdinalAt(x, y, width, mouseX, mouseY, overlayShownHeight());
        if (ordinal < 0) return true;

        selected = ordinal;
        option.set(selected);
        Textures.setTexture(selected);
        return true;
    }
}
