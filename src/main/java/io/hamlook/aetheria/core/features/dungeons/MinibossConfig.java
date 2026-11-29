package io.hamlook.aetheria.core.features.dungeons;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigEditorBoolean;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigEditorColour;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigEditorDropdown;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigOption;

public class MinibossConfig {

    @Expose
    @ConfigOption(name = "Enabled", desc = "Enable the miniboss highlight")
    @ConfigEditorBoolean
    //#if MC < 1.21
    public boolean enabled = false;
    //#else
    //$$ public boolean enabled = true;
    //#endif

    @Expose
    @ConfigOption(name = "Highlight", desc = "Box = bounding box, Outline = body glow, Off = disabled")
    @ConfigEditorDropdown(values = {"Box", "Outline", "Off"})
    public int mode = 0;

    @Expose
    @ConfigOption(name = "Shadow Assassin Color", desc = "Color used for Shadow Assassins")
    @ConfigEditorColour
    public String shadowAssassinColor = "0:255:200:0:200";

    @Expose
    @ConfigOption(name = "Lost Adventurer Color", desc = "Color used for Lost Adventurers")
    @ConfigEditorColour
    public String lostAdventurerColor = "0:255:255:170:0";

    @Expose
    @ConfigOption(name = "King Midas Color", desc = "Color used for King Midas")
    @ConfigEditorColour
    public String kingMidasColor = "0:255:255:215:0";

    @Expose
    @ConfigOption(name = "Angry Archeologist Color", desc = "Color used for Angry Archeologists")
    @ConfigEditorColour
    public String angryArcheologistColor = "0:255:255:80:80";

    @Expose
    @ConfigOption(name = "Frozen Adventurer Color", desc = "Color used for Frozen Adventurers")
    @ConfigEditorColour
    public String frozenAdventurerColor = "0:255:100:200:255";
}
