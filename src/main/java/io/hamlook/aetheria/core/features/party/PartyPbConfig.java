package io.hamlook.aetheria.core.features.party;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.*;

public class PartyPbConfig {

    @Expose
    @ConfigOption(name = "Personal Best", desc = "Respond to !pb <floor> with run, blood rush and phase times")
    @ConfigEditorBoolean
    public boolean pb = true;
}
