package io.hamlook.aetheria.core.features.cosmetics;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.Category;
public class Cosmetics {

    @Expose
    @Category(name = "Capes", desc = "Settings for the Capes")
    public CapesConfig capes = new CapesConfig();

    @Expose
    @Category(name = "IconoGraphic", desc = "Settings for the custom tooltip system - iconographic")
    public IconoGraphicConfig iconoGraphicConfig = new IconoGraphicConfig();

    @Expose
    @Category(name = "Item Animations", desc = "Settings for the held item in first person")
    public ItemAnimationsConfig itemAnimations = new ItemAnimationsConfig();
}