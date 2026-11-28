package io.hamlook.aetheria.core.features.mining;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.*;
import io.hamlook.aetheria.utils.Position;

public class ForgeConfig {

    @Expose
    @ConfigOption(name = "Enable", desc = "Track Forge slots and their remaining times from the tab list")
    @ConfigEditorBoolean
    public boolean enabled = true;

    @Expose
    @ConfigOption(name = "Display Mode", desc = "Where Forge slot times are shown")
    @ConfigEditorDropdown(values = {"Scoreboard", "Scoreboard and Overlay"})
    public int displayMode = 0;

    @Expose
    @ConfigOption(name = "First Unit Only", desc = "Show only the largest time unit (2h instead of 2h 14m)")
    @ConfigEditorBoolean
    public boolean firstUnitOnly = true;

    @Expose
    @ConfigOption(name = "Chat Message", desc = "Send a chat message when a Forge slot finishes")
    @ConfigEditorBoolean
    public boolean chatMessage = true;

    @Expose
    @ConfigOption(name = "Sound", desc = "Play a sound when a Forge slot finishes")
    @ConfigEditorBoolean
    public boolean playSound = true;

    @Expose
    @ConfigOption(name = "Alert Sound", desc = "Which sound the alert plays")
    @ConfigEditorDropdown(values = {"Pling", "Dragon Roar", "Cat Meow", "Orb", "Level Up"})
    public int alertSound = 0;

    @Expose
    @ConfigOption(name = "Reset Slots", desc = "Clear all tracked Forge slots")
    @ConfigEditorButton(runnableId = "resetForge", buttonText = "Reset")
    public boolean resetDummy = false;

    @Expose
    @Category(name = "Overlay", desc = "Forge slot times shown on screen")
    public OverlayConfig overlay = new OverlayConfig();

    public static class OverlayConfig {

        @Expose
        @ConfigOption(name = "Edit Position", desc = "Drag to reposition the Forge overlay")
        @ConfigEditorButton(runnableId = "openForgeEditor", buttonText = "Edit")
        public boolean editPosDummy = false;

        @Expose
        public Position position = new Position(-11, 40);

        @Expose
        @ConfigOption(name = "Scale", desc = "Size of the Forge overlay")
        @ConfigEditorSliderAnnotation(minValue = 0.5f, maxValue = 2.5f, minStep = 0.1f)
        public float scale = 1f;

        @Expose
        @ConfigOption(name = "Background Color", desc = "Background color of the Forge overlay")
        @ConfigEditorColour
        public String bgColor = "0:0:0:0:0";

        @Expose
        @ConfigOption(name = "Corner Radius", desc = "Roundness of the Forge overlay corners")
        @ConfigEditorSliderAnnotation(minValue = 0f, maxValue = 20f, minStep = 1f)
        public float cornerRadius = 4f;

        @Expose
        @ConfigOption(name = "Sort By Time", desc = "Show ready and soonest slots first instead of slot order")
        @ConfigEditorBoolean
        public boolean sortByTime = false;
    }
}
