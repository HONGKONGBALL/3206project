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
    public static final String LEVEL_FILE = "data/maps/level1.txt";
    public static final String WAVE_FILE = "data/waves/level1.txt";
    public static final int SIDE_PANEL_WIDTH = 200;
    public static final int HUD_REFRESH_MS = 100;
    public static final String SPRITE_DIR = "assets";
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
    public static final double ARROW_RANGE = 3.0;
    public static final int ARROW_DAMAGE = 10;
    public static final double ARROW_INTERVAL = 0.4;
    public static final double PROJECTILE_SPEED = 10.0;
    public static final int SCORE_PER_REWARD_GOLD = 10;
    public static final int WAVE_GOLD_BASE = 20;
    public static final int WAVE_GOLD_PER_WAVE = 5;
    public static final int SCORE_PER_WAVE = 100;
    public static final int VICTORY_SCORE_PER_LIFE = 50;

    private GameConfig() {
    }
}
