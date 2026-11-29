package io.hamlook.aetheria.features.cosmetics.iconographics.vars;

/**
 * Stats eligible for the primary cards and their reference values for ranking.
 * A score is calculated as abs(value) / comparisonScale, so unrelated stats
 * such as Ferocity and Intelligence can be compared on a similar scale.
 */
public enum PrimaryStats {
    DAMAGE(ItemStat.DAMAGE, 200),
    STRENGTH(ItemStat.STRENGTH, 100),
    CRIT_DAMAGE(ItemStat.CRIT_DAMAGE, 50),
    CRIT_CHANCE(ItemStat.CRIT_CHANCE, 100),
    FEROCITY(ItemStat.FEROCITY, 30),
    ATTACK_SPEED(ItemStat.ATTACK_SPEED, 50),

    HEALTH(ItemStat.HEALTH, 300),
    INTELLIGENCE(ItemStat.INTELLIGENCE, 100),
    DEFENSE(ItemStat.DEFENSE, 150),
    TRUE_DEFENSE(ItemStat.TRUE_DEFENSE, 50),
    ABILITY_DAMAGE(ItemStat.ABILITY_DAMAGE, 100),

    BREAKING_POWER(ItemStat.BREAKING_POWER, 10),
    MINING_SPEED(ItemStat.MINING_SPEED, 3450),
    PRISTINE(ItemStat.PRISTINE, 2.5f),
    GEMSTONE_FORTUNE(ItemStat.GEMSTONE_FORTUNE, 50),
    MINING_FORTUNE(ItemStat.MINING_FORTUNE, 505),
    GLOBAL_FORTUNE(ItemStat.GLOBAL_FORTUNE, 60),
    MINING_WISDOM(ItemStat.MINING_WISDOM, 10),

    FARMING_FORTUNE(ItemStat.FARMING_FORTUNE, 100),
    FARMING_WISDOM(ItemStat.FARMING_WISDOM, 10),
    BONUS_PEST_CHANCE(ItemStat.BONUS_PEST_CHANCE, 100),

    SPEED(ItemStat.SPEED, 70);

    public final ItemStat stat;
    /** Typical or user-provided reference value for this stat. */
    public final float comparisonScale;

    PrimaryStats(ItemStat stat, float comparisonScale) {
        this.stat = stat;
        this.comparisonScale = comparisonScale;
    }

    public static PrimaryStats getPrimaryStat(ItemStat stat) {
        if (stat == null) return null;
        for (PrimaryStats primary : values()) {
            if (primary.stat == stat) return primary;
        }
        return null;
    }
}
