/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Stores floor schedules, shop prices, reward rules and random stream identifiers.
 */
package towerdefense.climb.run;

import java.util.List;
import java.util.Random;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.entity.tower.TowerType;

/** The progression, economy and random streams shared by climb screens and battle logic. */
public final class RunConfig {
    static final int DOORS = 3;
    static final int SLOTS = 3;
    static final int BONUS_PICK = 5;
    static final int BASE_SHARDS = 4;
    static final int CLEAN = 3;
    static final int BOSS = 6;
    static final int CHAMPION_CAP = 3;
    static final int SAVINGS_UNIT = 40;
    static final int SAVINGS_CAP = 5;
    public static final int FLOOR_SCORE = 500;
    public static final int SHARD_SCORE = 20;
    public static final int LIFE_SCORE = 100;
    static final int BLUEPRINT_PRICE = 14;
    static final int MEND_BASE = 6;
    static final int MEND_INCREASE = 3;
    public static final int MEND_LIVES = 4;
    public static final int REROLL_PRICE = 3;
    static final int BLUEPRINT_CHOICES = 2;
    static final int LAST_BLUEPRINT_FLOOR = 9;
    static final List<TowerType> BLUEPRINTS = List.of(TowerType.BOMBARD, TowerType.VENOM_SPIRE, TowerType.WAR_BANNER);
    static final List<TowerType> STARTERS = List.of(TowerType.BALLISTA, TowerType.TESLA_COIL, TowerType.CHILL_BEACON);
    private static final int[] WAVES = {4, 4, 4, 4, 5, 4, 5, 5, 4, 6};
    private static final List<List<String>> MAPS = List.of(List.of("Mill Stream", "Old Crossroads"),
            List.of("Frozen Lake", "Twin Passes"), List.of("Lava Switchback", "Caldera Fork"), List.of("Spire Gate"));

    private static final int[] RARITY_WEIGHTS = {60, 30, 10};
    private static final int[] RELIC_PRICES = {8, 15, 24};

    private RunConfig() { }

    static int weight(Rarity rarity) { return RARITY_WEIGHTS[rarity.ordinal()]; }

    static int price(Rarity rarity) { return RELIC_PRICES[rarity.ordinal()]; }

    /** Returns the rounded final score using surviving lives only for a won climb. */
    public static int score(int battles, int cleared, int shards, int winningLives, Difficulty difficulty) {
        int total = battles + FLOOR_SCORE * cleared + SHARD_SCORE * shards + LIFE_SCORE * Math.min(winningLives, difficulty.getLives());
        return (int) Math.round(total * difficulty.getScoreFactor());
    }

    /** Returns the number of floors in the climb. */
    public static int floors() { return WAVES.length; }

    /** Returns the wave count of a one-based floor. */
    public static int waves(int floor) { return WAVES[floor - 1]; }

    /** Returns the act containing a one-based floor. */
    public static Act act(int floor) { return Act.values()[(floor - 1) / ClimbConfig.ACT_LENGTH]; }

    static List<String> maps(int floor) { return MAPS.get(act(floor).ordinal()); }

    static boolean awardsBlueprint(int floor) { return floor % ClimbConfig.ACT_LENGTH == 0; }

    enum Stream {
        DOORS, PATTERNS, SPOILS, BLUEPRINT, CAMP;

        Random draw(long seed, int floor, int set) {
            return new Random(mixedSeed(seed, floor, set));
        }

        long mixedSeed(long seed, int floor, int set) {
            long fields = ((long) floor * 8 + ordinal()) * 32 + set;
            return mix64(mix64(seed) ^ fields);
        }

        private static long mix64(long z) {
            z = (z ^ (z >>> 30)) * 0xBF58476D1CE4E5B9L;
            z = (z ^ (z >>> 27)) * 0x94D049BB133111EBL;
            return z ^ (z >>> 31);
        }
    }
}
