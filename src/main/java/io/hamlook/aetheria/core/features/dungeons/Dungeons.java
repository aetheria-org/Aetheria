package io.hamlook.aetheria.core.features.dungeons;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.*;

public class Dungeons {

    @Expose
    @Category(name = "Mob Highlights", desc = "Highlights for dungeon mobs")
    public MobHighlightsConfig mobHighlights = new MobHighlightsConfig();

    @Expose
    @Category(name = "Crush Alert", desc = "Alert when Storm is near a pillar in F7/M7 phase 2")
    public CrushAlertConfig crushAlert = new CrushAlertConfig();

    @Expose
    @Category(name = "Splits Overlay", desc = "Run timers, end-of-run stats and overlay settings")
    public DungeonOverlayConfig dungeonOverlay = new DungeonOverlayConfig();

    @Expose
    @Category(name = "D.Breaker Overlay", desc = "Shows Dungeon Breaker charges while in dungeons")
    public DungeonBreakerConfig dungeonBreaker = new DungeonBreakerConfig();

    @Expose
    @Category(name = "D.Room Overlay", desc = "Shows the name of your current dungeon room on screen")
    public DungeonRoomOverlayConfig dungeonRoomOverlayConfig = new DungeonRoomOverlayConfig();

    @Expose
    @Category(name = "D.Chest Animation", desc = "Animations played when opening dungeon chests")
    public CaseOpeningConfig caseOpening = new CaseOpeningConfig();

    @Expose
    @Category(name = "Secrets", desc = "Secret waypoints and solid highlights for levers and essence")
    public SecretsConfig secrets = new SecretsConfig();

    @Expose
    @Category(name = "Dungeon Map", desc = "Custom Dungeon Map display overlay")
    public DungeonMapConfig dungeonMapConfig = new DungeonMapConfig();

    @Expose
    @Category(name = "D.Chest Price Estimator",desc = "Custom estimator, that estimates a profit or loss on dungeon chests")
    public PriceEstimatorConfig priceEstimator = new PriceEstimatorConfig();

    @Expose
    @Category(name = "D.Leap Overlay",desc = "Custom Overlay for Spirit Leap/Infinileap with a Dungeon Map Preview.")
    public DungeonLeapConfig leapConfig = new DungeonLeapConfig();

    @Expose
    @Category(name = "Alerts", desc = "Dungeon clear alerts")
    public AlertsConfig alerts = new AlertsConfig();

    @Expose
    @ConfigOption(name = "Hide Blessing Messages", desc = "Hides the 'DUNGEON BUFF! ... found a Blessing of ...' chat spam in dungeons")
    @ConfigEditorBoolean
    public boolean hideBlessingMessages = false;



    @Expose
    public java.util.Map<String, Long> floorPbs = new java.util.HashMap<>();

    public long getPb(String key) { Long v = floorPbs.get(key); return v == null ? 0L : v; }
    public void setPb(String key, long ms) { floorPbs.put(key, ms); }
}