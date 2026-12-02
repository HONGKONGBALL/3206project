/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Snapshots both possible shard awards at the final wave boundary.
 */
package towerdefense.climb.run;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** The two settlement totals calculated from resources owned at clearance. */
public final class FloorReward {
    private final int ordinary;
    private final int skip;

    /** Calculates the shard outcomes with one final rounding operation per outcome. */
    public FloorReward(int floor, boolean clean, boolean boss, int champions, Omen omen, int eligibleGold,
                       boolean blueprintsComplete, double purse, Difficulty difficulty) {
        int raw = RunConfig.BASE_SHARDS + floor / 2 + omen.getBonus();
        if (clean) raw += RunConfig.CLEAN;
        if (boss) raw += RunConfig.BOSS;
        if (omen == Omen.CHAMPIONS) raw += Math.min(champions, RunConfig.CHAMPION_CAP);
        raw += Math.min(RunConfig.SAVINGS_CAP, eligibleGold / RunConfig.SAVINGS_UNIT);
        if (RunConfig.awardsBlueprint(floor) && blueprintsComplete) raw += RunConfig.BONUS_PICK;
        BigDecimal factor = BigDecimal.valueOf(purse).multiply(BigDecimal.valueOf(difficulty.getShardFactor()));
        ordinary = scaled(raw, factor);
        skip = floor == RunConfig.floors() ? ordinary : scaled(raw + RunConfig.BONUS_PICK, factor);
    }

    private int scaled(int amount, BigDecimal factor) {
        return factor.multiply(BigDecimal.valueOf(amount)).setScale(0, RoundingMode.FLOOR).intValueExact();
    }

    /** Returns the shards posted at clearance. */
    public int getOrdinary() { return ordinary; }

    /** Returns the additional shards credited when the free relic pick is skipped. */
    public int getSkipGain() { return skip - ordinary; }
}
