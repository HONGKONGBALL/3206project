/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Runs the wave clock and settles transitions between game phases.
 */
package towerdefense.core;

import towerdefense.climb.ClimbConfig;
import java.util.List;
import towerdefense.entity.fx.FloatingText;

/** Runs the wave clock and settles transitions between game phases. */
final class WaveSession {
    private int lastWaveBonus;
    private double accumulated;
    private GameState beforePause = GameState.BUILD;
    private boolean autoStart;
    private double secondsToNextWave = GameConfig.FIRST_WAVE_DELAY;
    private GameState state = GameState.BUILD;
    private final World world;
    private final WorldCombat combat;
    private final WaveManager waves;
    private final List<GameListener> listeners;

    WaveSession(World world, WorldCombat combat, WaveManager waves, List<GameListener> listeners) {
        this.world = world;
        this.combat = combat;
        this.waves = waves;
        this.listeners = listeners;
    }

    void restart() {
        lastWaveBonus = 0;
        waves.reset();
        accumulated = 0;
        secondsToNextWave = GameConfig.FIRST_WAVE_DELAY;
        beforePause = GameState.BUILD;
        state = GameState.BUILD;
    }

    void restore(int wave) {
        waves.restore(wave);
        accumulated = 0;
        secondsToNextWave = wave == 0 ? GameConfig.FIRST_WAVE_DELAY : GameConfig.NEXT_WAVE_DELAY;
    }

    /** Enables automatic wave starts after the build countdown. */
    void enableAutoStart() {
        autoStart = true;
    }

    /** Returns the countdown in simulation seconds, or zero when automatic starts are off. */
    double getSecondsToNextWave() {
        return autoStart ? secondsToNextWave : 0;
    }

    /** Starts the next wave during the build phase. */
    void startNextWave() {
        if (state == GameState.BUILD) {
            if (world.isClimbBattle()) {
                boolean first = waves.getCurrentWave() == 0;
                double half = (first ? GameConfig.FIRST_WAVE_DELAY : GameConfig.NEXT_WAVE_DELAY) / 2;
                if (secondsToNextWave + GameConfig.TIME_EPSILON >= half) {
                    int bonus = first ? ClimbConfig.FIRST_CALL : ClimbConfig.LATER_CALL;
                    world.getPlayer().earn(world.getModifier().earlyCallBonus(bonus));
                }
            } else {
                // Campaign saves resume with an empty projectile list.
                combat.clearProjectiles();
            }
            waves.startNextWave();
            secondsToNextWave = 0;
            state = GameState.WAVE;
            world.addEffect(FloatingText.banner(GameConfig.MAP_COLS / 2.0, GameConfig.MAP_ROWS / 2.0,
                    "Wave " + waves.getCurrentWave()));
        }
    }

    /** Pauses active play or resumes the phase that was paused. */
    void togglePause() {
        if (state == GameState.PAUSED) {
            state = beforePause;
        } else if (state == GameState.BUILD || state == GameState.WAVE) {
            beforePause = state;
            state = GameState.PAUSED;
        }
    }

    /** Advances the active simulation by dt seconds and resolves the end of the frame. */
    void update(double dt) {
        if (state != GameState.BUILD && state != GameState.WAVE) {
            return;
        }
        if (combat.usesClimbOrder()) {
            accumulated += dt;
            while (accumulated + GameConfig.TIME_EPSILON >= GameConfig.STEP
                    && (state == GameState.WAVE || state == GameState.BUILD)) {
                accumulated -= GameConfig.STEP;
                updateStep(GameConfig.STEP);
            }
        } else {
            updateStep(dt);
        }
    }

    private void updateStep(double dt) {
        if (state == GameState.BUILD && autoStart) {
            secondsToNextWave -= dt;
            if (secondsToNextWave <= GameConfig.TIME_EPSILON) {
                startNextWave();
            }
        }
        if (state == GameState.WAVE) {
            waves.update(dt, world);
        }
        combat.update(dt);
        if (state == GameState.WAVE && world.getPlayer().getLives() > 0
                && waves.isSpawningFinished() && combat.isClear()) {
            clearWave();
        }
        if (world.getPlayer().getLives() == 0) {
            endGame(false);
        }
    }

    private void clearWave() {
        int wave = waves.getCurrentWave();
        int base = world.isClimbBattle() ? ClimbConfig.WAVE_BASE : GameConfig.WAVE_GOLD_BASE;
        int bonus = base + GameConfig.WAVE_GOLD_PER_WAVE * wave;
        lastWaveBonus = world.getModifier().waveBonus(bonus, world.getPlayer().getGold());
        world.getPlayer().earn(lastWaveBonus);
        world.getPlayer().addScore(GameConfig.SCORE_PER_WAVE * wave);
        for (GameListener listener : listeners) {
            listener.onWaveCleared(wave);
        }
        if (wave == waves.getTotalWaves()) {
            world.getPlayer().addScore(world.getPlayer().getLives() * GameConfig.VICTORY_SCORE_PER_LIFE);
            endGame(true);
        } else {
            state = GameState.BUILD;
            secondsToNextWave = GameConfig.NEXT_WAVE_DELAY;
        }
    }

    private void endGame(boolean victory) {
        state = victory ? GameState.VICTORY : GameState.GAME_OVER;
        for (GameListener listener : listeners) {
            listener.onGameEnded(victory);
        }
    }

    /** Returns the gold bonus paid for the most recently cleared wave. */
    int getLastWaveBonus() {
        return lastWaveBonus;
    }

    /** Returns the current game phase. */
    GameState getState() {
        return state;
    }
}
