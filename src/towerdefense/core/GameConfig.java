/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Collects map dimensions, simulation settings and starting statistics.
 */
package towerdefense.core;

/** Shared constants for the level and the simulation. */
public final class GameConfig {
    public static final String SCORE_FILE = "data/scores.txt";
    public static final String SAVE_FILE = "data/savegame.dat";
    public static final int HIGH_SCORE_LIMIT = 10;
    public static final String LEVEL_FILE = "data/maps/level1.txt";
    public static final String WAVE_FILE = "data/waves/level1.txt";
    public static final int SIDE_PANEL_WIDTH = 200;
    public static final int HUD_REFRESH_MS = 100;
    public static final float TITLE_FONT_SIZE = 64f;
    public static final double TITLE_BASELINE_FRACTION = 0.27;
    public static final double TITLE_PLAY_TOP_FRACTION = 0.60;
    public static final double TITLE_HINT_BASELINE_FRACTION = 0.95;
    public static final int TITLE_SHADOW_PX = 3;
    public static final int TITLE_BUTTON_WIDTH = 160;
    public static final int TITLE_BUTTON_HEIGHT = 36;
    public static final int TITLE_BUTTON_GAP = 10;
    public static final int CLIMB_END_DELAY_MS = 1500;
    public static final int CLIMB_VEIL_ALPHA = 155;
    public static final float CLIMB_HEADER_SIZE = 32f;
    public static final float CLIMB_CARD_TITLE_SIZE = 20f;
    public static final int CLIMB_HEADER_Y = 85;
    public static final int CLIMB_CARD_WIDTH = 250;
    public static final int CLIMB_CARD_HEIGHT = 230;
    public static final int CLIMB_CARD_GAP = 20;
    public static final int CLIMB_CARD_INSET = 20;
    public static final int CLIMB_CARD_ICON = 64;
    public static final int CLIMB_STATUS_MARGIN = 40;
    public static final int CLIMB_RELIC_ICON = 20;
    public static final int CLIMB_ICON_GAP = 4;
    public static final int CLIMB_HUD_ICON = 18;
    public static final int CLIMB_RESULT_HEADER_Y = 135;
    public static final int CLIMB_RESULT_DETAIL_Y = 192;
    public static final int CLIMB_RESULT_LINE_GAP = 32;
    public static final int CLIMB_RESULT_BUTTON_Y = 352;
    public static final String SPRITE_DIR = "assets";
    public static final String MUSIC_DIR = SPRITE_DIR + "/music";
    public static final String BATTLE_TRACK = "battle";
    public static final float MUSIC_GAIN_DB = -8.0f;
    public static final String BACKGROUND_DIR = SPRITE_DIR + "/backgrounds";
    public static final int SPRITE_PIXELS_PER_TILE = 128;
    public static final int MAP_COLS = 20;
    public static final int MAP_ROWS = 12;
    public static final int TILE_SIZE = 40;

    public static final double STEP = 1.0 / 60;
    public static final double TIME_EPSILON = 1e-9;
    public static final int MAX_STEPS_PER_ITERATION = 5;
    public static final int LOOP_SLEEP_MS = 16;
    public static final int STARTING_GOLD = 150;
    public static final int STARTING_LIVES = 20;

    public static final int FIRST_WAVE = 1;
    public static final double FIRST_WAVE_DELAY = 20.0;
    public static final double NEXT_WAVE_DELAY = 10.0;
    public static final double HP_GROWTH_PER_WAVE = 0.20;
    public static final int GRUNT_BASE_HP = 60;
    public static final double GRUNT_SPEED = 1.5;
    public static final int GRUNT_REWARD = 5;
    public static final int GRUNT_LIVES_COST = 1;
    public static final int RUNNER_BASE_HP = 35;
    public static final double RUNNER_SPEED = 3.0;
    public static final int RUNNER_REWARD = 6;
    public static final int RUNNER_LIVES_COST = 1;
    public static final int TANK_BASE_HP = 300;
    public static final double TANK_SPEED = 0.9;
    public static final int TANK_REWARD = 15;
    public static final int TANK_LIVES_COST = 2;
    public static final int TANK_ARMOR = 6;
    public static final int MIN_ARMORED_DAMAGE = 1;
    public static final int BOSS_BASE_HP = 1500;
    public static final double BOSS_SPEED = 0.7;
    public static final int BOSS_REWARD = 100;
    public static final int BOSS_LIVES_COST = 5;

    public static final int ARROW_COST = 50;
    public static final int CANNON_COST = 100;
    public static final int ICE_COST = 75;
    public static final double CANNON_INTERVAL = 1.5;
    public static final double ICE_INTERVAL = 1.5;
    public static final double KNOCKBACK_SPEED = 4.0;
    public static final double TANK_KNOCKBACK_FACTOR = 0.5;
    private static final double[] CANNON_KNOCKBACK = {0.10, 0.15, 0.20, 0.30};
    public static final double BLAST_RADIUS = 1.25;
    public static final double SLOW_DURATION = 1.5;
    public static final int ELITE_LEVEL = 4;
    public static final int MAX_TOWER_LEVEL = 3;
    public static final int SELL_REFUND_PERCENT = 60;
    private static final int[] ARROW_DAMAGE = {10, 15, 20, 45};
    private static final double[] ARROW_RANGE = {3.0, 3.25, 3.5, 4.0};
    private static final int[] ARROW_UPGRADE_COST = {40, 60};
    private static final int[] CANNON_DAMAGE = {40, 60, 80, 170};
    private static final double[] CANNON_RANGE = {2.5, 2.75, 3.0, 3.5};
    private static final int[] CANNON_UPGRADE_COST = {80, 120};
    private static final double[] ICE_SLOW_FACTOR = {0.7, 0.6, 0.5, 0.35};
    private static final double[] ICE_RANGE = {2.0, 2.25, 2.5, 3.0};
    private static final int[] ICE_UPGRADE_COST = {60, 90};
    public static final double ARROW_INTERVAL = 0.4;
    public static final double PROJECTILE_SPEED = 10.0;
    public static final int SCORE_PER_REWARD_GOLD = 10;
    public static final int WAVE_GOLD_BASE = 20;
    public static final int WAVE_GOLD_PER_WAVE = 5;
    public static final int SCORE_PER_WAVE = 100;
    public static final int VICTORY_SCORE_PER_LIFE = 50;

    public static final int ROGUE_FIRST_FLOOR = 1;
    public static final int ROGUE_FLOORS = 10;
    public static final int ROGUE_START_LIVES = 20;
    public static final int ROGUE_START_GOLD = 200;
    public static final int ROGUE_GOLD_PER_FLOOR = 60;
    public static final int ROGUE_LEVELS_PER_FLOOR = 1;
    public static final int ROGUE_FLOOR_SCORE = 500;
    public static final int ROGUE_CHOICES = 3;
    public static final int ROGUE_HARD_DOOR_LIVES = 2;
    public static final int ROGUE_PERCENT = 100;
    public static final int ROGUE_MIN_BOUNTY = 1;
    public static final int ROGUE_WAVES_EARLY = 3;
    public static final int ROGUE_WAVES_MID = 4;
    public static final int ROGUE_WAVES_LATE = 5;
    public static final int ROGUE_MID_FLOOR = 4;
    public static final int ROGUE_LATE_FLOOR = 8;
    public static final double ROGUE_BASE_BUDGET = 8.0;
    public static final double ROGUE_BUDGET_PER_FLOOR = 0.30;
    public static final double ROGUE_BUDGET_PER_WAVE = 0.35;
    public static final int ROGUE_BOSS_EVERY = 5;
    public static final double ROGUE_BOSS_INTERVAL = 6.0;
    public static final double ROGUE_GROUP_DELAY = 3.0;
    public static final int ROGUE_MIN_GROUP = 1;
    private static final int[] ROGUE_PATTERN_FLOORS = {1, 1, 2, 2, 4};
    private static final double[][] ROGUE_PATTERN_SHARES = {
        {1.0, 0, 0}, {0.6, 0.4, 0}, {0, 1.0, 0}, {0.5, 0, 0.5}, {0.3, 0.3, 0.4}
    };
    private static final double[] ROGUE_UNIT_COSTS = {1.0, 1.0, 4.0};
    private static final double[] ROGUE_SPAWN_INTERVALS = {0.6, 0.4, 1.8};

    // Visual feedback (no effect on game rules). Times are in seconds unless marked otherwise.
    public static final double HIT_FLASH_TIME = 0.12;
    public static final double ICE_TINT_ALPHA = 0.45;
    public static final double HP_TRAIL_TIME = 0.4;
    public static final double DAMAGE_TEXT_TIME = 0.6;
    public static final double DAMAGE_TEXT_RISE = 0.8;
    public static final double DAMAGE_TEXT_OFFSET = 0.24;
    private static final double[] DAMAGE_TEXT_OFFSETS = {-DAMAGE_TEXT_OFFSET, DAMAGE_TEXT_OFFSET, 0};
    public static final int LARGE_HIT = 40;
    public static final float DAMAGE_FONT = 14f;
    public static final float LARGE_DAMAGE_FONT = 20f;
    public static final int HIT_PARTICLES = 4;
    public static final int DEATH_PARTICLES = 8;
    public static final int DEBRIS_PARTICLES = 10;
    public static final int FROST_PARTICLES = 6;
    public static final double PARTICLE_PHASE_STEP = 0.58;
    public static final double PARTICLE_TIME = 0.32;
    public static final double PARTICLE_REACH = 0.58;
    public static final int PARTICLE_SIZE_PX = 3;
    public static final double MUZZLE_OFFSET = 0.48;
    public static final double MUZZLE_RADIUS = 0.17;
    public static final double MUZZLE_TIME = 0.10;
    public static final double EXPLOSION_TIME = 0.35;
    public static final double EXPLOSION_START_SCALE = 0.45;
    public static final double EXPLOSION_END_SCALE = 1.5;
    public static final double DEATH_IMAGE_TIME = 0.2;
    public static final double DEATH_IMAGE_END_SCALE = 1.4;
    public static final double BLAST_SHAKE_PX = 3;
    public static final double BLAST_BURST_TIME = 0.30;
    public static final double FROST_BURST_TIME = 0.35;
    public static final double HIT_BURST_TIME = 0.15;
    public static final double HIT_START_RADIUS = 0.06;
    public static final double HIT_END_RADIUS = 0.32;
    public static final double DEATH_BURST_TIME = 0.35;
    public static final double DEATH_START_RADIUS = 0.18;
    public static final double DEATH_END_RADIUS = 0.65;
    public static final double DUST_BURST_TIME = 0.30;
    public static final double DUST_START_RADIUS = 0.32;
    public static final double DUST_END_RADIUS = 0.72;
    public static final double BASE_BURST_TIME = 0.40;
    public static final double BASE_START_RADIUS = 0.18;
    public static final double BASE_END_RADIUS = 0.82;
    public static final float RING_START_WIDTH_PX = 3f;
    public static final float RING_END_WIDTH_PX = 1f;
    public static final double FLOAT_TEXT_TIME = 0.8;
    public static final double FLOAT_TEXT_RISE = 0.85;
    public static final double BANNER_TIME = 1.2;
    public static final double BANNER_RISE = 0.45;
    public static final int TEXT_SHADOW_OFFSET_PX = 1;
    public static final double BUILD_POP_PEAK_TIME = 0.12;
    public static final double BUILD_POP_TIME = 0.2;
    public static final double BUILD_START_SCALE = 0.6;
    public static final double BUILD_PEAK_SCALE = 1.1;
    public static final double RECOIL_TIME = 0.12;
    public static final double RECOIL_DISTANCE = 0.12;
    public static final double HIT_POP_TIME = 0.14;
    public static final double HIT_POP_GROWTH = 0.20;
    public static final double ENEMY_TURN_RATE = 4 * Math.PI; // radians per second
    public static final long SCREEN_FEEDBACK_NANOS = 350_000_000L;
    public static final double SHAKE_X_CYCLES = 5;
    public static final double SHAKE_Y_CYCLES = 7;
    public static final double ESCAPE_SHAKE_PX = 4;
    public static final double SHAKE_PER_LIFE_PX = 2;
    public static final double DEFEAT_SHAKE_PX = 12;
    public static final double BUILD_SHAKE_PX = 2;

    private GameConfig() {
    }

    /** Returns how many wave patterns have unlocked by this floor. */
    public static int roguePatternCount(int floor) {
        int count = 0;
        for (int firstFloor : ROGUE_PATTERN_FLOORS) {
            if (floor >= firstFloor) {
                count++;
            }
        }
        return count;
    }

    /** Returns a unit's budget share in a wave pattern. */
    public static double roguePatternShare(int pattern, int unit) {
        return ROGUE_PATTERN_SHARES[pattern][unit];
    }

    /** Returns the budget cost per unit in Grunt, Runner, Tank order. */
    public static double rogueUnitCost(int unit) {
        return ROGUE_UNIT_COSTS[unit];
    }

    /** Returns the spawn interval in Grunt, Runner, Tank order. */
    public static double rogueSpawnInterval(int unit) {
        return ROGUE_SPAWN_INTERVALS[unit];
    }

    /** Returns the arrow damage for the given level. */
    public static int arrowDamage(int level) {
        return ARROW_DAMAGE[level - 1];
    }

    /** Returns the arrow range for the given level. */
    public static double arrowRange(int level) {
        return ARROW_RANGE[level - 1];
    }

    /** Returns the arrow upgrade cost for the given upgradeable level. */
    public static int arrowUpgradeCost(int level) {
        return ARROW_UPGRADE_COST[level - 1];
    }

    /** Returns the sideways text offset for a hit in the repeating pattern. */
    public static double damageTextOffset(int variant) {
        return DAMAGE_TEXT_OFFSETS[Math.floorMod(variant, DAMAGE_TEXT_OFFSETS.length)];
    }

    /** Returns the distance a shell pushes an enemy along the route. */
    public static double cannonKnockback(int level) {
        return CANNON_KNOCKBACK[level - 1];
    }

    /** Returns the cannon damage for the given level. */
    public static int cannonDamage(int level) {
        return CANNON_DAMAGE[level - 1];
    }

    /** Returns the cannon range for the given level. */
    public static double cannonRange(int level) {
        return CANNON_RANGE[level - 1];
    }

    /** Returns the cannon upgrade cost for the given upgradeable level. */
    public static int cannonUpgradeCost(int level) {
        return CANNON_UPGRADE_COST[level - 1];
    }

    /** Returns the ice slow factor for the given level. */
    public static double iceSlowFactor(int level) {
        return ICE_SLOW_FACTOR[level - 1];
    }

    /** Returns the ice range for the given level. */
    public static double iceRange(int level) {
        return ICE_RANGE[level - 1];
    }

    /** Returns the ice upgrade cost for the given upgradeable level. */
    public static int iceUpgradeCost(int level) {
        return ICE_UPGRADE_COST[level - 1];
    }
}
