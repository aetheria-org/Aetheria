package io.hamlook.aetheria.core.features.storage;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.*;

public class Storage {

    @Expose
    @ConfigOption(name = "Enable", desc = "Enable Custom Storage Overlay")
    @ConfigEditorBoolean
    public boolean enabled = true;

    @Expose
    @Category(name = "Overlay", desc = "Storage overlay appearance and navigation")
    public OverlayConfig overlay = new OverlayConfig();

    @Expose
    @Category(name = "Tips", desc = "Number tips in the Storage menu")
    public Tips tips = new Tips();

    public static class OverlayConfig {

        @Expose
        @ConfigOption(name = "Scroll Speed", desc = "Change how fast or slow the scrolling is")
        @ConfigEditorSliderAnnotation(minValue = 0.1f, maxValue = 3, minStep = 0.01f)
        public float scrollSpeed = 1f;

        @Expose
        @ConfigOption(name = "Overlay Style", desc = "Choose the visual style of the storage overlay panels and slots")
        @ConfigEditorDropdown(values = {"Default", "Dark", "Wooden", "Ender", "Parchment"})
        public int overlayStyle = 0;

        @Expose
        @ConfigOption(name = "Active Container Highlight", desc = "How inactive backpacks are visually de-emphasised when one is selected")
        @ConfigEditorDropdown(values = {"Dim", "Classic"})
        public int activeContainerStyle = 0;

        @Expose
        @ConfigOption(name = "AutoJump to Active", desc = "Automatically scroll to the active container")
        @ConfigEditorBoolean
        public boolean autoScrollToActive = true;
    }

    public static class Tips {

        @Expose
        @Category(name = "Ender Chest", desc = "Number tips on Ender Chest pages")
        public EnderChestTips enderChest = new EnderChestTips();

        @Expose
        @Category(name = "Backpacks", desc = "Number tips on backpacks")
        public BackpackTips backpacks = new BackpackTips();

        public static class EnderChestTips {

            @Expose
            @ConfigOption(name = "Show Tips", desc = "Shows the Ender Chest page number on items in the Storage menu")
            @ConfigEditorBoolean
            public boolean enabled = true;

            @Expose
            @ConfigOption(name = "Hide Locked", desc = "Hides the number on locked Ender Chest pages")
            @ConfigEditorBoolean
            public boolean hideLocked = true;

            @Expose
            @ConfigOption(name = "Text Color", desc = "Color of the Ender Chest page number")
            @ConfigEditorColour
            public String color = "0:255:255:255:255";

            @Expose
            @ConfigOption(name = "Chroma Mode", desc = "All Same: one color. Fade: color shifts across the menu.")
            @ConfigEditorDropdown(values = {"All Same", "Fade"})
            public int chromaMode = 1;

            @Expose
            @ConfigOption(name = "Chroma Size", desc = "Width of the Fade gradient in pixels.")
            @ConfigEditorSliderAnnotation(minValue = 20f, maxValue = 400f, minStep = 5f)
            public float chromaSize = 110f;
        }

        public static class BackpackTips {

            @Expose
            @ConfigOption(name = "Show Tips", desc = "Shows the backpack number on items in the Storage menu")
            @ConfigEditorBoolean
            public boolean enabled = true;

            @Expose
            @ConfigOption(name = "Text Color", desc = "Color of the backpack number")
            @ConfigEditorColour
            public String color = "0:255:255:255:255";

            @Expose
            @ConfigOption(name = "Chroma Mode", desc = "All Same: one color. Fade: color shifts across the menu.")
            @ConfigEditorDropdown(values = {"All Same", "Fade"})
            public int chromaMode = 1;

            @Expose
            @ConfigOption(name = "Chroma Size", desc = "Width of the Fade gradient in pixels.")
            @ConfigEditorSliderAnnotation(minValue = 20f, maxValue = 400f, minStep = 5f)
            public float chromaSize = 110f;
        }
    }
}
