package io.hamlook.aetheria.core.features.misc;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.Category;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigEditorBoolean;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigOption;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class Misc {

    @Expose
    @Category(name = "Performance HUD", desc = "Settings for the performance HUD")
    public PerformanceHudConfig performanceHudConfig = new PerformanceHudConfig();

    @Expose
    @Category(name = "Search Bar", desc = "Search bar settings")
    public SearchBarConfig searchBarConfig = new SearchBarConfig();

    @Expose
    @Category(name = "Current Pet", desc = "Shows your active pet as a HUD overlay")
    public CurrentPetConfig currentPet = new CurrentPetConfig();

    @Expose
    @Category(name = "Item Pickup Log", desc = "Settings for the item pickup log")
    public ItemPickupLogConfig itemPickupLogConfig = new ItemPickupLogConfig();

    @Expose
    @Category(name = "Inventory Buttons", desc = "Clickable shortcut buttons on inventories")
    public InvButtonsConfig invButtons = new InvButtonsConfig();

    @Expose
    @Category(name = "ATHRProtect", desc = "Prevent dropping protected items; use /ATHRprotect to toggle protection on the held item")
    public ProtectItemConfig protectItem = new ProtectItemConfig();

    @Expose
    @Category(name = "Bazaar Orders", desc = "Highlights filled sell and buy orders in the Bazaar Orders menu")
    public BazaarOrdersConfig bazaarOrders = new BazaarOrdersConfig();

    @Expose
    @Category(name = "Item Prices", desc = "Settings related to the dynamic price fetcher and display used for various purposes.")
    public ItemPriceConfig itemPriceConfig = new ItemPriceConfig();

    @Expose
    @ConfigOption(name = "Item Stack Tips", desc = "Shows enchant levels on books and floor numbers on Catacombs passes")
    @ConfigEditorBoolean
    public boolean itemStackTips = true;

    @Expose
    @ConfigOption(name = "Party Finder Floor Tip", desc = "Shows floor label (F1-F7, M1-M7) on listings in the Party Finder")
    @ConfigEditorBoolean
    public boolean partyFinderFloorTip = true;

    @Expose
    @ConfigOption(name = "Skill XP Display", desc = "Hold SHIFT on a skill item to see XP remaining to max level")
    @ConfigEditorBoolean
    public boolean skillXpDisplay = true;

    @Expose
    @ConfigOption(name = "Show Own Nametag", desc = "Shows your own nametag in third person")
    @ConfigEditorBoolean
    public boolean showOwnNametag = true;

    @Expose
    @ConfigOption(name = "Disable Entity Fire", desc = "Hides the fire overlay rendered on burning entities")
    @ConfigEditorBoolean
    public boolean disableEntityFire = true;

    @Expose
    @ConfigOption(name = "Player Size Only in Skyblock", desc = "Only apply player size scaling while on Skyblock")
    @ConfigEditorBoolean
    public boolean playerSizeOnlyInSkyblock = true;

    @Expose
    @ConfigOption(name = "SkyBlock XP in Chat", desc = "Sends SkyBlock XP gains from the action bar into chat")
    @ConfigEditorBoolean
    public boolean skyblockXpInChat = true;

    @Expose
    public Map<String, SbProfileData> sbProfileData = new HashMap<>();

    @Expose
    public Set<String> dismissedIncompatMods = new HashSet<>();

    @Expose
    @ConfigOption(name = "Sign Calculator", desc = "Auto-calculate expressions on signs when line 2 is ^^^^^^ (e.g., 3m x 3 → 9000000)")

    @ConfigEditorBoolean
    public boolean signCalculator = true;

    @Expose
    @ConfigOption(name = "Hoppity Highlight", desc = "Highlights new rabbit items in Hoppity's egg menu")
    @ConfigEditorBoolean
    public boolean hoppityHighlight = true;

    @Expose
    @Category(name = "DVD", desc = "Bouncing DVD logo screensaver overlay")
    public DvdConfig dvd = new DvdConfig();

    @Expose
    @Category(name = "Timer", desc = "Countdown timer overlay & /athrtimercommand")
    public UptimeConfig uptimeConfig = new UptimeConfig();

    @Expose
    @Category(name = "Player Join/Leave", desc = "Notify when watched players join or leave your lobby")
    public PlayerJoinLeaveConfig playerJoinLeave = new PlayerJoinLeaveConfig();

    @Expose
    @Category(name = "Kill Combo", desc = "Kill combo tracker overlay")
    public KillComboConfig killCombo = new KillComboConfig();

    @Expose
    @Category(name = "Item List", desc = "Settings for the Item List Overlay")
    public ItemListConfig itemList = new ItemListConfig();

    @Expose
    @Category(name = "Item Log Alerts", desc = "On-screen alerts when specific items are picked up")
    public ItemLogAlertsConfig itemLogAlerts = new ItemLogAlertsConfig();

    @Expose
    @Category(name = "Ghost Tracker", desc = "Settings for Ghost Tracker overlay")
    public GhostTrackerConfig ghostTrackerConfig = new GhostTrackerConfig();

    @Expose
    @Category(name = "Bug Fixes", desc = "Fixes for vanilla bugs that cancel the current item action")
    public BugFixesConfig bugFixes = new BugFixesConfig();

    //#if MC >= 1.21
    //$$ @Expose
    //$$ @ConfigOption(name = "Disable Offhand In SkyBlock", desc = "Hides the offhand slot in inventories and the held offhand item on SkyBlock")
    //$$ @ConfigEditorBoolean
    //$$ public boolean disableOffhandInSkyblock = true;
    //#endif

//    @Expose
//    @Category(name = "Party Member Outline", desc = "Highlight your party members with a colored outline while they're visible on screen (not through walls)")
    public PartyMemberOutlineConfig partyMemberOutline = new PartyMemberOutlineConfig();

    public static class SbProfileData {
        public int lastSbLevel = -1;
        public int lastSbXp = -1;
    }
}