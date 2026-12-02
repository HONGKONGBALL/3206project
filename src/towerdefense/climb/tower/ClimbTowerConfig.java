/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Stores climb tower purchase, range and cadence tables.
 */
package towerdefense.climb.tower;

import towerdefense.climb.ClimbConfig;

/** Roster, weapon and mastery tuning for climb towers. */
public enum ClimbTowerConfig {
    BALLISTA(60, 45, 70, 1.1, 0, 3.5, 3.75, 4),
    TESLA_COIL(80, 60, 90, .4, 0, 4, 4.25, 4.5),
    CHILL_BEACON(70, 30, 35, 0, 0, 3, 3.25, 3.5),
    BOMBARD(110, 40, 40, 2.4, 1.5, 5, 5.5, 6),
    VENOM_SPIRE(75, 30, 35, .6, 0, 3, 3.25, 3.5),
    WAR_BANNER(90, 70, 100, 0, 0, Math.sqrt(2), Math.sqrt(2), Math.sqrt(2)),
    RAILGUN(0, 0, 0, 2.2, 0, 4.5),
    SIEGE_ENGINE(0, 0, 0, 1.8, 0, 5.5),
    ARC_BLIGHT(0, 0, 0, .8, 0, 3),
    CRYO_MORTAR(0, 0, 0, 2.4, 1.5, 6),
    FROSTBITE_SPIRE(0, 0, 0, 0, 0, 2.75);

    static final int BALLISTA_MASTERY_COST = 45;
    static final int TESLA_COIL_MASTERY_COST = 110;
    static final int CHILL_BEACON_MASTERY_COST = 100;
    static final int BOMBARD_MASTERY_COST = 35;
    static final int VENOM_SPIRE_MASTERY_COST = 100;
    static final int WAR_DRUMS_MASTERY_COST = 120;
    static final int TITHE_MASTERY_COST = 40;
    static final double SIEGE_INTERVAL = 1.05;
    static final double REPEATER_INTERVAL = .45;
    static final double PULSE_INTERVAL = 3;
    static final double PULSE_FREEZE = 1.2;
    static final double PULSE_BOSS_FREEZE = .4;
    /** Exposure supplied by a Brittle Beacon. */
    public static final double BRITTLE_EXPOSURE = .40;
    /** Movement factor supplied by a Frostbite Spire. */
    public static final double FROSTBITE_SLOW = .55;
    static final int FROSTBITE_RATE = 12;
    /** Range granted to a receiver covered by War Drums. */
    public static final double DRUMS_RANGE = .5;
    private static final double[] CHILL = { .75, .68, .60 };
    private static final double[] EXPOSURE = { .10, .15, .20 };
    private static final double[] BANNER = { .15, .22, .30 };

    static final double BOLT_SPEED = 10;
    static final int REPEATER_PIERCE = 1;
    static final double BOLT_WIDTH = 0.35;
    /** Half-width of the Railgun ray. */
    public static final double RAIL_WIDTH = 0.4;
    static final int RAIL_DAMAGE = 150;
    static final int SIEGE_DAMAGE = 110;
    static final double SIEGE_RADIUS = 1.4;
    static final double SIEGE_BOLT_FACTOR = 1.5;
    static final double REPEATER_FACTOR = 0.6;
    static final double EPSILON = 1e-10;
    static final double FLIGHT_SECONDS = 0.8;
    static final int FLIGHT_TICKS = ClimbConfig.ticks(FLIGHT_SECONDS);
    static final double CLUSTER_OFFSET = 0.8;
    static final double CLUSTER_FACTOR = 0.85;
    static final int CRYO_DAMAGE = 80;
    static final double CRYO_RADIUS = 1.4;
    static final double CRYO_FREEZE = 1;
    static final double CRYO_BOSS_FREEZE = 0.3;
    static final double FIRE_RADIUS = 1.1;
    static final double FIRE_SECONDS = 4;
    static final int FIRE_RATE = 24;
    static final double JUMP_RADIUS = 1.5;
    static final double DOSE_SECONDS = 4;
    static final double TESLA_DECAY = 0.7;
    static final double ARC_DECAY = 0.85;
    static final int STORM_JUMPS = 6;
    static final int BLIGHT_JUMPS = 5;
    static final int BLIGHT_DAMAGE = 30;
    static final int BLIGHT_POISON = 14;
    static final double OVERLOAD_FACTOR = 3.2;
    static final double STUN = 0.35;
    static final double BOSS_STUN = 0.1;
    static final double CORROSION_FACTOR = 1.25;

    private static final int[] BOLT = {26, 80, 104};
    private static final int[] PIERCE = {2, 2, 3};
    private static final int[] TESLA = {14, 20, 28};
    private static final int[] JUMPS = {2, 3, 3};
    private static final int[] MORTAR = {45, 65, 90};
    private static final double[] BLAST = {1.1, 1.2, 1.3};
    private static final int[] VENOM = {12, 16, 22};

    private final int build;
    private final int[] upgrades;
    private final double interval;
    private final double minimum;
    private final double[] ranges;

    ClimbTowerConfig(int build, int second, int third, double interval, double minimum, double... ranges) {
        this.build = build;
        this.upgrades = new int[] {second, third};
        this.interval = interval;
        this.minimum = minimum;
        this.ranges = ranges;
    }

    /** Returns the roster's base build price. */
    public int cost() { return build; }
    /** Returns the range at a given level. */
    public double range(int level) { return ranges[Math.min(level, ranges.length) - 1]; }
    /** Returns the base period of the weapon in seconds. */
    public double interval() { return interval; }
    /** Returns the inner targeting ring. */
    public double minimum() { return minimum; }
    /** Returns the listed upgrade cost at the current level. */
    public int upgrade(int level) { return level <= upgrades.length ? upgrades[level - 1] : 0; }
    /** Movement factor supplied by a Chill Beacon. */
    public static double chill(int level) { return CHILL[level - 1]; }
    /** Extra damage taken inside the ordinary Beacon aura. */
    public static double exposure(int level) { return EXPOSURE[level - 1]; }
    /** Listed speed bonus projected by a banner of this level. */
    public static double banner(int level) { return BANNER[level - 1]; }
    /** Returns the base bolt damage at the supplied Ballista level. */
    public static int bolt(int level) { return BOLT[level - 1]; }
    static int pierce(int level) { return PIERCE[level - 1]; }
    static int tesla(int level) { return TESLA[level - 1]; }
    static int jumps(int level) { return JUMPS[level - 1]; }
    static int mortar(int level) { return MORTAR[level - 1]; }
    static double blast(int level) { return BLAST[level - 1]; }
    static int venom(int level) { return VENOM[level - 1]; }
}
