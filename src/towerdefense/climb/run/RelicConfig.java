/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Defines relic, omen and difficulty tuning.
 */
package towerdefense.climb.run;

/** The numerical rules associated with collectible items and floor choices. */
final class RelicConfig {
    static final double LONE_DAMAGE = 1.20, GLASS_DAMAGE = 1.40, CHAIN_DAMAGE = .10;
    static final double TIGHT_SPEED = .15, HYBRID_SPEED = .15, OVERTIME_SPEED = .25;
    static final double BEACON_RANGE = .75, BLAST_RANGE = .4, BANNER_SPEED = .10;
    static final double POISON_TIME = 1.5, RIME_TIME = 1.30, RIME_HP = 1.10;
    static final double EXECUTE = .15, BOSS_EXECUTE = .05, PURSE = 1.30;
    static final int RIME_LINGER_TICKS = 30, MIN_NEIGHBOURS = 2;
    static final int WIND_LIVES = 5, HEART_LIVES = 8, HEART_BOSS = 2;
    static final int FULL_REFUND = 100, DOUBLE = 2;
    static final double SWIFT_SPEED = 1.25, THICK_HP = 1.35, HORDE_BUDGET = 1.4, FOG_RANGE = .85;
    static final int SWIFT_SHARDS = 3, THICK_SHARDS = 3, HORDE_SHARDS = 4;
    static final int LEAN_SHARDS = 3, FOG_SHARDS = 4, CHAMPION_SHARDS = 2;
    static final int SQUIRE_LIVES = 25, KNIGHT_LIVES = 20, WARLORD_LIVES = 15;
    static final double SQUIRE_HP = .85, WARLORD_HP = 1.20;
    static final double WARLORD_SHARDS = 1.25, SQUIRE_SCORE = .80, WARLORD_SCORE = 1.30;

    static double add(double first, double second) {
        return java.math.BigDecimal.valueOf(first).add(java.math.BigDecimal.valueOf(second)).doubleValue();
    }

    private RelicConfig() { }
}
