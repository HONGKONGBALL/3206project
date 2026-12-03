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
    public static final String CLIMB_SCORE_FILE = "data/climb-scores.txt";
    public static final int HIGH_SCORE_LIMIT = 10;
    public static final int SIDE_PANEL_WIDTH = 200;
    public static final int HUD_REFRESH_MS = 100;
    public static final int TITLE_LOGO_SCALE = 6;
    public static final double TITLE_LOGO_TOP_FRACTION = 0.12;
    public static final int TITLE_START_SCALE = 3;
    public static final int TITLE_CREDITS_BUTTON_SCALE = 2;
    public static final int TITLE_BUTTON_GAP_PX = 14;
    public static final double TITLE_BUTTON_TOP_FRACTION = 0.38;
    public static final int TITLE_HINT_SCALE = 2;
    public static final double TITLE_HINT_TOP_FRACTION = 0.90;
    public static final int TITLE_BUTTON_WIDTH = 160;
    public static final int TITLE_BUTTON_HEIGHT = 36;
    public static final int CLIMB_END_DELAY_MS = 1500;
    public static final int CLIMB_VEIL_ALPHA = 155;
    public static final float CLIMB_HEADER_SIZE = 32f;
    public static final float CLIMB_CARD_TITLE_SIZE = 20f;
    public static final int CLIMB_CARD_WIDTH = 250;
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

    public static final double NEXT_WAVE_DELAY = 10.0;
    public static final int MIN_ARMORED_DAMAGE = 1;

    public static final double KNOCKBACK_SPEED = 4.0;
    public static final int MAX_TOWER_LEVEL = 3;
    public static final int SELL_REFUND_PERCENT = 60;
    public static final double PROJECTILE_SPEED = 10.0;
    public static final int SCORE_PER_REWARD_GOLD = 10;
    public static final int WAVE_GOLD_PER_WAVE = 5;
    public static final int SCORE_PER_WAVE = 100;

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
    public static final double PARTICLE_PHASE_STEP = 0.58;
    public static final double PARTICLE_TIME = 0.32;
    public static final double PARTICLE_REACH = 0.58;
    public static final int PARTICLE_SIZE_PX = 3;
    public static final double EXPLOSION_TIME = 0.35;
    public static final double EXPLOSION_START_SCALE = 0.45;
    public static final double EXPLOSION_END_SCALE = 1.5;
    public static final double DEATH_IMAGE_TIME = 0.2;
    public static final double DEATH_IMAGE_END_SCALE = 1.4;
    public static final double BLAST_SHAKE_PX = 3;
    public static final double BLAST_BURST_TIME = 0.30;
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

    private GameConfig() {
    }

    /** Returns the sideways text offset for a hit in the repeating pattern. */
    public static double damageTextOffset(int variant) {
        return DAMAGE_TEXT_OFFSETS[Math.floorMod(variant, DAMAGE_TEXT_OFFSETS.length)];
    }

}
