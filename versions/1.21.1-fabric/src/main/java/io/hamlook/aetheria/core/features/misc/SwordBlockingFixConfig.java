package io.hamlook.aetheria.core.features.misc;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigEditorBoolean;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigOption;

public class SwordBlockingFixConfig {

    @Expose
    @ConfigOption(name = "Enable", desc = "Fixes right-click handling on swords")
    @ConfigEditorBoolean
    public boolean enabled = true;

    @Expose
    @ConfigOption(name = "Only On SkyBlock", desc = "Apply the fix only while on SkyBlock")
    @ConfigEditorBoolean
    public boolean onlyOnSkyblock = true;

    @Expose
    @ConfigOption(name = "Hide Shield", desc = "Hides the offhand shield in first person while holding a sword")
    @ConfigEditorBoolean
    public boolean hideShield = true;

    @Expose
    @ConfigOption(name = "1.8 Block Animation", desc = "Adds the 1.8 sword block animation")
    @ConfigEditorBoolean
    public boolean blockAnimation = true;
}
