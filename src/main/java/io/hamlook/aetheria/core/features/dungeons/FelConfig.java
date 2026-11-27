package io.hamlook.aetheria.core.features.dungeons;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigEditorBoolean;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigEditorColour;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigEditorDropdown;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigOption;

public class FelConfig {

    @Expose
    @ConfigOption(name = "Enabled", desc = "Enable the Fel skull highlight")
    @ConfigEditorBoolean
    public boolean enabled = true;

    @Expose
    @ConfigOption(name = "Highlight", desc = "Box = wireframe box, Solid = filled cube, Off = disabled")
    @ConfigEditorDropdown(values = {"Box", "Solid", "Off"})
    public int mode = 0;

    @Expose
    @ConfigOption(name = "Color", desc = "Color used for Fel skull highlights")
    @ConfigEditorColour
    public String color = "0:255:160:80:255";

    @Expose
    @ConfigOption(name = "Through Walls", desc = "Draw the skull highlight through blocks")
    @ConfigEditorBoolean
    public boolean throughWalls = true;

    @Expose
    @ConfigOption(name = "Highlight Predicted Starred Fels", desc = "Only highlight skulls predicted to spawn a starred Fel")
    @ConfigEditorBoolean
    public boolean starredOnly = false;
}
