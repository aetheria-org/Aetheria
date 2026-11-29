package io.hamlook.aetheria.core.features.dungeons;

import com.google.gson.annotations.Expose;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigEditorColour;
import io.hamlook.aetheria.core.moulconfig.gui.config.ConfigAnnotations.ConfigOption;

public class StarredMobColors {

    @Expose
    @ConfigOption(name = "Skeleton Master Color", desc = "Color used for starred Skeleton Masters")
    @ConfigEditorColour
    public String skeletonMaster = StarredMobConfig.DEFAULT_COLOR;

    @Expose
    @ConfigOption(name = "Skeleton Lord Color", desc = "Color used for starred Skeleton Lords")
    @ConfigEditorColour
    public String skeletonLord = StarredMobConfig.DEFAULT_COLOR;

    @Expose
    @ConfigOption(name = "Withermancer Color", desc = "Color used for starred Withermancers")
    @ConfigEditorColour
    public String withermancer = StarredMobConfig.DEFAULT_COLOR;

    @Expose
    @ConfigOption(name = "Zombie Commander Color", desc = "Color used for starred Zombie Commanders")
    @ConfigEditorColour
    public String zombieCommander = StarredMobConfig.DEFAULT_COLOR;

    @Expose
    @ConfigOption(name = "Fels Color", desc = "Color used for starred Fels (alive)")
    @ConfigEditorColour
    public String fels = StarredMobConfig.DEFAULT_COLOR;

    @Expose
    @ConfigOption(name = "Sniper Color", desc = "Color used for starred Snipers")
    @ConfigEditorColour
    public String sniper = StarredMobConfig.DEFAULT_COLOR;

    @Expose
    @ConfigOption(name = "Zombie Knight Color", desc = "Color used for starred Zombie Knights")
    @ConfigEditorColour
    public String zombieKnight = StarredMobConfig.DEFAULT_COLOR;

    @Expose
    @ConfigOption(name = "Zombie Lord Color", desc = "Color used for starred Zombie Lords")
    @ConfigEditorColour
    public String zombieLord = StarredMobConfig.DEFAULT_COLOR;
}
