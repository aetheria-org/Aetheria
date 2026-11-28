package io.hamlook.aetheria.core.features.party;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.*;

import java.util.HashSet;
import java.util.Set;

public class PartyConfig {

    @Expose
    @ConfigOption(name = "Enable", desc = "Respond to party chat commands")
    @ConfigEditorBoolean
    public boolean enabled = true;

    @Expose
    @ConfigOption(name = "ASM Version", desc = "Respond to !asm with the Aetheria version")
    @ConfigEditorBoolean
    public boolean asmCommand = true;

    @Expose
    @ConfigOption(name = "Warp Command", desc = "Allow !warp and !w")
    @ConfigEditorBoolean
    public boolean warpCommand = true;

    @Expose
    @ConfigOption(name = "Transfer Command", desc = "Allow !pt, !ptme and !transfer")
    @ConfigEditorBoolean
    public boolean transferCommand = true;

    @Expose
    @ConfigOption(name = "Kick Command", desc = "Allow !kick and !k")
    @ConfigEditorBoolean
    public boolean kickCommand = true;

    @Expose
    @ConfigOption(name = "Dungeon Command", desc = "Allow !f1 to !f7 and !m1 to !m7")
    @ConfigEditorBoolean
    public boolean joinDungeonCommand = true;

    @Expose
    @ConfigOption(name = "Invite Command", desc = "Allow !invite <player>")
    @ConfigEditorBoolean
    public boolean inviteCommand = true;

    @Expose
    @ConfigOption(name = "Require Confirmation", desc = "Ask for confirmation before running a command from a player who is not whitelisted")
    @ConfigEditorBoolean
    public boolean requireConfirmation = true;

    @Expose
    @ConfigOption(name = "Announce Actions", desc = "Show a local [ASM] message when a command runs")
    @ConfigEditorBoolean
    public boolean announceActions = true;

    @Expose
    @ConfigOption(name = "Confirmation Timeout (s)", desc = "How long a confirmation message stays valid")
    @ConfigEditorSliderAnnotation(minValue = 5f, maxValue = 120f, minStep = 5f)
    public int confirmTimeoutSec = 30;

    @Expose
    @ConfigOption(name = "Whitelist", desc = "Comma-separated players whose commands run without confirmation")
    @ConfigEditorText
    public String whitelistText = "";

    @Expose
    @ConfigOption(name = "Blacklist", desc = "Comma-separated players whose commands are ignored")
    @ConfigEditorText
    public String blacklistText = "";

    @Expose
    public Set<String> whitelist = new HashSet<>();

    @Expose
    public Set<String> blacklist = new HashSet<>();

    @Expose
    @Category(name = "Diana", desc = "Diana event party commands")
    public PartyDianaConfig diana = new PartyDianaConfig();

    @Expose
    @Category(name = "PB", desc = "Dungeon personal best party commands")
    public PartyPbConfig pb = new PartyPbConfig();
}
