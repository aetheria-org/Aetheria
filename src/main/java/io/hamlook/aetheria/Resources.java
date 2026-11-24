package io.hamlook.aetheria;

import io.hamlook.aetheria.utils.compat.TextCompat;
import net.minecraft.util.ResourceLocation;


public final class Resources {


    public static final ResourceLocation DISCORD = TextCompat.createResourceLocation("aetheria:discord.png");
    public static final ResourceLocation GITHUB = TextCompat.createResourceLocation("aetheria:github.png");
    public static final ResourceLocation MODRINTH = TextCompat.createResourceLocation("aetheria:modrinth.png");
    public static final ResourceLocation SKYATLAS = TextCompat.createResourceLocation("aetheria:skyatlas.png");
    public static final ResourceLocation button_tex = TextCompat.createResourceLocation("aetheria:button.png");
    public static final ResourceLocation button_white = TextCompat.createResourceLocation("aetheria:button_white.png");
    public static final ResourceLocation BAR = TextCompat.createResourceLocation("aetheria:core/bar.png");
    public static final ResourceLocation OFF = TextCompat.createResourceLocation("aetheria:core/toggle_off.png");
    public static final ResourceLocation ONE = TextCompat.createResourceLocation("aetheria:core/toggle_1.png");
    public static final ResourceLocation TWO = TextCompat.createResourceLocation("aetheria:core/toggle_2.png");
    public static final ResourceLocation THREE = TextCompat.createResourceLocation("aetheria:core/toggle_3.png");
    public static final ResourceLocation ON = TextCompat.createResourceLocation("aetheria:core/toggle_on.png");
    public static final ResourceLocation DELETE = TextCompat.createResourceLocation("aetheria:core/delete.png");
    public static final ResourceLocation RESET = TextCompat.createResourceLocation("aetheria:core/reset.png");
    public static final ResourceLocation SEARCH_ICON = TextCompat.createResourceLocation("aetheria:search.png");
    public static final ResourceLocation THEME_SHADOW = TextCompat.createResourceLocation("aetheria:dynamic/theme_shadow");
    public static final ResourceLocation CAPE_TRANSPARENT_SKIN = TextCompat.createResourceLocation("aetheria:dynamic/cape_transparent_skin");

    public static ResourceLocation themeRounded(int radius) {
        return TextCompat.createResourceLocation("aetheria:dynamic/theme_rounded_" + radius);
    }

    public static ResourceLocation themeRing(int radius) {
        return TextCompat.createResourceLocation("aetheria:dynamic/theme_ring_" + radius);
    }
    public static final ResourceLocation slider_off_cap = TextCompat.createResourceLocation("aetheria:core/slider/slider_off_cap.png");
    public static final ResourceLocation slider_off_notch = TextCompat.createResourceLocation("aetheria:core/slider/slider_off_notch.png");
    public static final ResourceLocation slider_off_segment = TextCompat.createResourceLocation("aetheria:core/slider/slider_off_segment.png");
    public static final ResourceLocation slider_on_cap = TextCompat.createResourceLocation("aetheria:core/slider/slider_on_cap.png");
    public static final ResourceLocation slider_on_notch = TextCompat.createResourceLocation("aetheria:core/slider/slider_on_notch.png");
    public static final ResourceLocation slider_on_segment = TextCompat.createResourceLocation("aetheria:core/slider/slider_on_segment.png");
    public static final ResourceLocation slider_button_new = TextCompat.createResourceLocation("aetheria:core/slider/slider_button.png");
    public static final ResourceLocation colour_selector_dot = TextCompat.createResourceLocation("aetheria:core/colour_selector_dot.png");
    public static final ResourceLocation colour_selector_bar = TextCompat.createResourceLocation("aetheria:core/colour_selector_bar.png");
    public static final ResourceLocation colour_selector_bar_alpha = TextCompat.createResourceLocation("aetheria:core/colour_selector_bar_alpha.png");
    public static final ResourceLocation colour_selector_chroma = TextCompat.createResourceLocation("aetheria:core/colour_selector_chroma.png");
    public static final ResourceLocation colourPickerLocation = TextCompat.createResourceLocation("mbcore:dynamic/colourpicker");
    public static final ResourceLocation colourPickerBarValueLocation = TextCompat.createResourceLocation("mbcore:dynamic/colourpickervalue");
    public static final ResourceLocation colourPickerBarOpacityLocation = TextCompat.createResourceLocation("mbcore:dynamic/colourpickeropacity");
    public static final ResourceLocation SEARCH_BAR_TEX = TextCompat.createResourceLocation("aetheria", "textures/gui/search_bar.png");
    public static final ResourceLocation SEARCH_BAR_TEX_GOLD = TextCompat.createResourceLocation("aetheria", "textures/gui/search_bar_gold.png");
    public static final ResourceLocation INVENTORY_TEX = TextCompat.createResourceLocation("minecraft:textures/gui/container/inventory.png");
    public static final ResourceLocation BEACON_BEAM = TextCompat.createResourceLocation("textures/entity/beacon_beam.png");
    public static final ResourceLocation INV_EDITOR_TEX = TextCompat.createResourceLocation("aetheria", "invbuttons/editor.png");
    public static final ResourceLocation CASE_FADE_SIDE = TextCompat.createResourceLocation("aetheria", "textures/dungeons/caseopening/gui/fade_side.png");
    public static final ResourceLocation CASE_BLUR_SHADER = TextCompat.createResourceLocation("aetheria", "shaders/post/blur.json");
    public static final ResourceLocation PROTECT_ITEM_STAR = TextCompat.createResourceLocation("aetheria", "textures/gui/protect_star.png");
    public static final ResourceLocation CAPES_UI = TextCompat.createResourceLocation("aetheria", "textures/gui/capesui.png");
    public static final ResourceLocation DVD_LOGO = TextCompat.createResourceLocation("aetheria", "textures/dvd.png");
    public static final ResourceLocation ASM_LOGO = TextCompat.createResourceLocation("aetheria", "logo.png");
    public static final ResourceLocation CMM_DEFAULT_BG = TextCompat.createResourceLocation("aetheria","cmm/default_bg.png");
    public static final ResourceLocation GHOSTTRACKER_KILLS = TextCompat.createResourceLocation("aetheria", "ghosttracker/kills.png");
    public static final ResourceLocation GHOSTTRACKER_SORROW = TextCompat.createResourceLocation("aetheria", "ghosttracker/sorrow.png");
    public static final ResourceLocation GHOSTTRACKER_VOLTA = TextCompat.createResourceLocation("aetheria", "ghosttracker/volta.png");
    public static final ResourceLocation GHOSTTRACKER_PLASMA = TextCompat.createResourceLocation("aetheria", "ghosttracker/plasma.png");
    public static final ResourceLocation GHOSTTRACKER_BOOTS = TextCompat.createResourceLocation("aetheria", "ghosttracker/ghostly_boots.png");
    public static final ResourceLocation GHOSTTRACKER_COINS = TextCompat.createResourceLocation("aetheria", "ghosttracker/coin-drop.png");
    public static final ResourceLocation GHOSTTRACKER_MAGIC_FIND = TextCompat.createResourceLocation("aetheria", "ghosttracker/magic_find.png");
    public static final ResourceLocation GHOSTTRACKER_MONEY = TextCompat.createResourceLocation("aetheria", "ghosttracker/money.png");
    public static final ResourceLocation GHOSTTRACKER_TIME = TextCompat.createResourceLocation("aetheria", "ghosttracker/time.png");

    public static final ResourceLocation LOCK_CURSOR = TextCompat.createResourceLocation("aetheria:lock.png");

    public static final ResourceLocation DEFAULT_MAP_ICONS = TextCompat.createResourceLocation("aetheria", "textures/map/map_icons.png");

    public static final ResourceLocation DUNGEON_MAP_CHECK_GREEN = TextCompat.createResourceLocation("aetheria", "dungeons/map/default/green_check.png");
    public static final ResourceLocation DUNGEON_MAP_CHECK_WHITE = TextCompat.createResourceLocation("aetheria", "dungeons/map/default/white_check.png");
    public static final ResourceLocation DUNGEON_MAP_CHECK_CROSS = TextCompat.createResourceLocation("aetheria", "dungeons/map/default/cross.png");
    public static final ResourceLocation DUNGEON_MAP_CHECK_QUESTION = TextCompat.createResourceLocation("aetheria", "dungeons/map/default/question.png");
    public static final ResourceLocation DUNGEON_MAP_CHECK_NEU_GREEN = TextCompat.createResourceLocation("aetheria", "dungeons/map/neu/green_check.png");
    public static final ResourceLocation DUNGEON_MAP_CHECK_NEU_WHITE = TextCompat.createResourceLocation("aetheria", "dungeons/map/neu/white_check.png");
    public static final ResourceLocation DUNGEON_MAP_CHECK_NEU_CROSS = TextCompat.createResourceLocation("aetheria", "dungeons/map/neu/cross.png");
    public static final ResourceLocation DUNGEON_MAP_CHECK_NEU_QUESTION = TextCompat.createResourceLocation("aetheria", "dungeons/map/neu/question.png");

    public static final ResourceLocation CMM_CUSTOMISE_ICON = TextCompat.createResourceLocation("aetheria","cmm/customise.png");
    public static final int BETTER_CONTAINERS_STYLE_COUNT = 7;
    public static final ResourceLocation BETTER_CONTAINERS_DYNAMIC = TextCompat.createResourceLocation("aetheria", "dynamic/better_containers");
    public static final int STORAGE_STYLE_COUNT = 5;
    private static final ResourceLocation[] BC_BG = new ResourceLocation[BETTER_CONTAINERS_STYLE_COUNT];
    private static final ResourceLocation[] BC_SLOT = new ResourceLocation[BETTER_CONTAINERS_STYLE_COUNT];
    private static final ResourceLocation[] BC_NINE_SLICE = new ResourceLocation[BETTER_CONTAINERS_STYLE_COUNT];
    private static final ResourceLocation[] STORAGE_BG_TEXTURES = new ResourceLocation[STORAGE_STYLE_COUNT];
    private static final ResourceLocation[] STORAGE_SLOT_TEXTURES = new ResourceLocation[STORAGE_STYLE_COUNT];

    static {
        for (int i = 0; i < BETTER_CONTAINERS_STYLE_COUNT; i++) {
            int s = i + 1;
            BC_BG[i] = TextCompat.createResourceLocation("aetheria", "dynamic_54/style" + s + "/dynamic_54.png");
            BC_SLOT[i] = TextCompat.createResourceLocation("aetheria", "dynamic_54/style" + s + "/dynamic_54_slot_ctm.png");
            BC_NINE_SLICE[i] = TextCompat.createResourceLocation("aetheria", "dynamic_54/style" + s + "/nine_slice.png");
        }
        for (int i = 0; i < STORAGE_STYLE_COUNT; i++) {
            STORAGE_BG_TEXTURES[i] = TextCompat.createResourceLocation("aetheria", "textures/gui/containers/style" + i + "_bg.png");
            STORAGE_SLOT_TEXTURES[i] = TextCompat.createResourceLocation("aetheria", "textures/gui/containers/style" + i + "_slot.png");
        }
    }
    private Resources() {
    }

    public static ResourceLocation betterContainersBg(int styleIndex) {
        return BC_BG[Math.max(0, Math.min(styleIndex, BETTER_CONTAINERS_STYLE_COUNT - 1))];
    }

    public static ResourceLocation betterContainersSlot(int styleIndex) {
        return BC_SLOT[Math.max(0, Math.min(styleIndex, BETTER_CONTAINERS_STYLE_COUNT - 1))];
    }

    public static ResourceLocation betterContainerNineSlice(int styleIndex) {
        return BC_NINE_SLICE[Math.max(0, Math.min(styleIndex, BETTER_CONTAINERS_STYLE_COUNT - 1))];
    }

    /**
     * Returns the background texture for the given storage overlay style index.
     */
    public static ResourceLocation storageBackground(int style) {
        return STORAGE_BG_TEXTURES[Math.max(0, Math.min(style, STORAGE_STYLE_COUNT - 1))];
    }

    /**
     * Returns the slot texture for the given storage overlay style index.
     */
    public static ResourceLocation storageSlot(int style) {
        return STORAGE_SLOT_TEXTURES[Math.max(0, Math.min(style, STORAGE_STYLE_COUNT - 1))];
    }
}