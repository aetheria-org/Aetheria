package io.hamlook.aetheria.features.dungeons.mobhighlights;

public enum MobType {
    STARRED,
    SHADOW_ASSASSIN,
    LOST_ADVENTURER,
    KING_MIDAS,
    ANGRY_ARCHEOLOGIST,
    FROZEN_ADVENTURER,
    SKELETON_MASTER,
    SKELETON_LORD,
    WITHERMANCER,
    ZOMBIE_COMMANDER,
    FELS,
    SNIPER,
    ZOMBIE_KNIGHT,
    ZOMBIE_LORD;

    public boolean isMiniboss() {
        return this == SHADOW_ASSASSIN || this == LOST_ADVENTURER || this == KING_MIDAS
                || this == ANGRY_ARCHEOLOGIST || this == FROZEN_ADVENTURER;
    }
}
