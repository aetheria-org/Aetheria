package io.hamlook.aetheria.core.features.cosmetics;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations;

public class IconoGraphicConfig {

    @Expose
    @ConfigAnnotations.ConfigOption(name = "Enable", desc = "Enable/Disable whether your tooltip is replaced with an IconoGraphic tooltip")
    @ConfigAnnotations.ConfigEditorBoolean
    public boolean iconographicEnabled = false;


    @Expose
    @ConfigAnnotations.ConfigOption(name = "Compact Stars", desc = "Show a Number for Dungeon Stars/Master Stars instead.")
    @ConfigAnnotations.ConfigEditorBoolean
    public boolean compactStars = true;

}
