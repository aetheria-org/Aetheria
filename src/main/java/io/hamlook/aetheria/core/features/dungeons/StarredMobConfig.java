package io.hamlook.aetheria.core.features.dungeons;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.Category;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigEditorBoolean;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigEditorColour;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigEditorDropdown;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigOption;

public class StarredMobConfig {

    public static final String DEFAULT_COLOR = "0:255:173:216:230";

    @Expose
    @ConfigOption(name = "Enabled", desc = "Enable the starred mob highlight")
    @ConfigEditorBoolean
    //#if MC < 1.21
    public boolean enabled = false;
    //#else
    //$$ public boolean enabled = true;
    //#endif

    @Expose
    @ConfigOption(name = "Highlight", desc = "Box = bounding box, Outline = body glow, Off = disabled")
    @ConfigEditorDropdown(values = {"Box", "Outline", "Off"})
    public int highlight = 0;

    @Expose
    @ConfigOption(name = "Color", desc = "Color used for starred mob box and outline highlight")
    @ConfigEditorColour
    public String color = DEFAULT_COLOR;

    @Expose
    @Category(name = "Colors", desc = "Per-mob colors overriding the default; all default to the same color")
    public StarredMobColors colors = new StarredMobColors();
}
