package io.hamlook.aetheria.core.features.dungeons;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.Category;

public class MobHighlightsConfig {

    @Expose
    @Category(name = "Starred Mobs", desc = "Highlight starred dungeon mobs")
    public StarredMobConfig starred = new StarredMobConfig();

    @Expose
    @Category(name = "Blood Mobs", desc = "Highlight blood room mobs")
    public BloodMobConfig blood = new BloodMobConfig();

    @Expose
    @Category(name = "Boss Highlights", desc = "Highlight dungeon bosses and their minions")
    public BossHighlightConfig bossHighlight = new BossHighlightConfig();

    @Expose
    @Category(name = "Minibosses", desc = "Highlight starred dungeon minibosses")
    public MinibossConfig minibosses = new MinibossConfig();

    @Expose
    @Category(name = "Fels", desc = "Highlight inactive Fel skulls")
    public FelConfig fels = new FelConfig();
}
