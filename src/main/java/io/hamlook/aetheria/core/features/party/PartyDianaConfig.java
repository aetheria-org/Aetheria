package io.hamlook.aetheria.core.features.party;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.*;

public class PartyDianaConfig {

    @Expose
    @ConfigOption(name = "Burrows", desc = "Respond to !burrows")
    @ConfigEditorBoolean
    public boolean burrows = true;

    @Expose
    @ConfigOption(name = "Inquisitors", desc = "Respond to !inq")
    @ConfigEditorBoolean
    public boolean inq = true;

    @Expose
    @ConfigOption(name = "Mobs", desc = "Respond to !mobs")
    @ConfigEditorBoolean
    public boolean mobs = true;

    @Expose
    @ConfigOption(name = "Time", desc = "Respond to !time")
    @ConfigEditorBoolean
    public boolean time = true;

    @Expose
    @ConfigOption(name = "Chimera", desc = "Respond to !chim")
    @ConfigEditorBoolean
    public boolean chim = true;

    @Expose
    @ConfigOption(name = "Stick", desc = "Respond to !stick")
    @ConfigEditorBoolean
    public boolean stick = true;

    @Expose
    @ConfigOption(name = "Relic", desc = "Respond to !relic")
    @ConfigEditorBoolean
    public boolean relic = true;

    @Expose
    @ConfigOption(name = "Loot", desc = "Respond to !loot")
    @ConfigEditorBoolean
    public boolean loot = true;

    @Expose
    @ConfigOption(name = "Help", desc = "Respond to !help with the list of Diana commands")
    @ConfigEditorBoolean
    public boolean help = true;
}
