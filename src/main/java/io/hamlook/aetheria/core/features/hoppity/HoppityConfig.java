package io.hamlook.aetheria.core.features.hoppity;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.ATHRConfig;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.*;

public class HoppityConfig {

    @Expose
    @ConfigOption(name = "Enabled", desc = "Master switch for Hoppity features")
    @ConfigEditorBoolean
    public boolean enabled = true;

    @Expose
    @Category(name = "Waypoints", desc = "Egg waypoint rendering")
    public Waypoints waypoints = new Waypoints();

    @Expose
    @Category(name = "Highlight", desc = "New rabbit highlights in Hoppity menus")
    public Highlight highlight = new Highlight();

    @Expose
    @Category(name = "Alert", desc = "Early warning before an egg spawns")
    public Alert alert = new Alert();

    public static HoppityConfig get() {
        return ATHRConfig.feature == null ? null : ATHRConfig.feature.hoppity;
    }

    public static class Waypoints {

        @Expose
        @ConfigOption(name = "Enabled", desc = "Draw a solid highlight and a beam on active eggs")
        @ConfigEditorBoolean
        //#if MC < 1.21
        public boolean enabled = false;
        //#else
        //$$ public boolean enabled = true;
        //#endif

        @Expose
        @ConfigOption(name = "Beam Color", desc = "Color of the beam above an egg")
        @ConfigEditorColour
        public String beamColor = "0:255:205:90:255";

        @Expose
        @ConfigOption(name = "Egg Highlight Color", desc = "Color of the solid cube around the egg head")
        @ConfigEditorColour
        public String highlightColor = "0:255:120:255:120";

        @Expose
        @ConfigOption(name = "Hide Beam Near Egg", desc = "Hide the beam when the player is close to the egg")
        @ConfigEditorBoolean
        public boolean hideBeamNear = true;

        @Expose
        @ConfigOption(name = "Hide Distance", desc = "Hide the beam within this many blocks")
        @ConfigEditorSliderAnnotation(minValue = 2f, maxValue = 32f, minStep = 1f)
        public float hideBeamDistance = 6f;

        @Expose
        @ConfigOption(name = "Show Waypoint Text", desc = "Show floating text above an egg")
        @ConfigEditorBoolean
        public boolean showWaypointText = true;

        @Expose
        @ConfigOption(name = "Waypoint Text", desc = "Text above an egg. Use {meal} for the meal name")
        @ConfigEditorText
        public String waypointText = "Egg";

        @Expose
        @ConfigOption(name = "Hide Highlight Far", desc = "Only draw the solid highlight within Highlight Distance")
        @ConfigEditorBoolean
        public boolean hideHighlightFar = true;

        @Expose
        @ConfigOption(name = "Highlight Hide Distance", desc = "Hide the highlight beyond this many blocks")
        @ConfigEditorSliderAnnotation(minValue = 10f, maxValue = 64f, minStep = 1f)
        public float hideHighlightDistance = 20f;
    }

    public static class Highlight {

        @Expose
        @ConfigOption(name = "Enabled", desc = "Highlight NEW RABBIT items in Hoppity menus")
        @ConfigEditorBoolean
        public boolean enabled = true;

        @Expose
        @ConfigOption(name = "Color", desc = "Color of the rabbit highlight")
        @ConfigEditorColour
        public String color = "0:255:0:255:0";
    }

    public static class Alert {

        @Expose
        @ConfigOption(name = "Enabled", desc = "Master toggle for egg alerts")
        @ConfigEditorBoolean
        public boolean enabled = true;

        @Expose
        @ConfigOption(name = "Seconds Before", desc = "How many seconds before the egg spawns to alert")
        @ConfigEditorSliderAnnotation(minValue = 1f, maxValue = 120f, minStep = 1f)
        public int secondsBefore = 10;

        @Expose
        @ConfigOption(name = "Scoreboard Line", desc = "Show the next egg line in the custom scoreboard")
        @ConfigEditorBoolean
        public boolean scoreboardLine = true;

        @Expose
        @ConfigOption(name = "Chat Message", desc = "Send a chat message when the alert fires")
        @ConfigEditorBoolean
        public boolean chatMessage = true;

        @Expose
        @ConfigOption(name = "Sound", desc = "Play a sound when the alert fires")
        @ConfigEditorBoolean
        public boolean playSound = true;

        @Expose
        @ConfigOption(name = "Alert Sound", desc = "Sound played for the alert")
        @ConfigEditorDropdown(values = {"Pling", "Dragon Roar", "Cat Meow", "Orb", "Level Up"})
        public int alertSound = 0;

        @Expose
        @ConfigOption(name = "Flash Text", desc = "Scoreboard flash text. Use {meal} for the meal name and {time} for the countdown")
        @ConfigEditorText
        public String flashText = "§a{meal} spawning in {time}";
    }
}
