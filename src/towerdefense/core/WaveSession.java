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
    private double secondsToNextWave;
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
        secondsToNextWave = 0;
        beforePause = GameState.BUILD;
        state = GameState.BUILD;
    }

    void restore(int wave) {
        waves.restore(wave);
        accumulated = 0;
        secondsToNextWave = wave == 0 ? 0 : GameConfig.NEXT_WAVE_DELAY;
    }

    /** Enables automatic wave starts after the build countdown. */
    void enableAutoStart() {
        autoStart = true;
    }

    /** Returns simulation seconds until auto-start, positive infinity while awaiting the first call, or zero with auto-start off. */
    double getSecondsToNextWave() {
        if (!autoStart) return 0;
        if (waves.getCurrentWave() == 0 && (state == GameState.BUILD
                || (state == GameState.PAUSED && beforePause == GameState.BUILD))) return Double.POSITIVE_INFINITY;
        return secondsToNextWave;
    }

    /** Returns the gold a manual call would award at this instant. */
    int callBonus() {
        if (state != GameState.BUILD || !world.isClimbBattle() || waves.getCurrentWave() == 0) return 0;
        double half = GameConfig.NEXT_WAVE_DELAY / 2;
        if (secondsToNextWave + GameConfig.TIME_EPSILON < half) return 0;
        return world.getModifier().earlyCallBonus(ClimbConfig.LATER_CALL);
    }

    /** Starts the next wave during the build phase. */
    void startNextWave() {
        if (state == GameState.BUILD) {
            if (world.isClimbBattle()) {
                world.getPlayer().earn(callBonus());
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
        if (state == GameState.VICTORY || state == GameState.GAME_OVER) return;
        if (!combat.usesClimbOrder()) {
            if (state != GameState.PAUSED) updateStep(dt);
            return;
        }
        accumulated += dt;
        while (accumulated + GameConfig.TIME_EPSILON >= GameConfig.STEP) {
            accumulated -= GameConfig.STEP;
            for (GameListener listener : listeners) listener.beforeStep();
            if (state == GameState.PAUSED) {
                accumulated = 0;
                return;
            }
            updateStep(GameConfig.STEP);
            for (GameListener listener : listeners) listener.afterStep();
            if (state == GameState.VICTORY || state == GameState.GAME_OVER) return;
        }
    }

    private void updateStep(double dt) {
        if (state == GameState.BUILD && autoStart && waves.getCurrentWave() > 0) {
            secondsToNextWave -= dt;
            if (secondsToNextWave <= GameConfig.TIME_EPSILON) {
                startNextWave();
            }
        }
        if (state == GameState.WAVE && !combat.wardenKilled()) {
            waves.update(dt, world);
        }
        combat.update(dt);
        if (combat.wardenKilled()) {
            finishSummit();
        } else if (combat.wardenEscaped() || world.getPlayer().getLives() == 0) {
            endGame(false);
        } else if (state == GameState.WAVE && waves.isSpawningFinished() && combat.isClear()) {
            clearWave();
        }
    }

    void finishSummit() {
        if (state != GameState.WAVE) return;
        waves.cancelSpawns();
        clearWave();
    }

    private void clearWave() {
        int wave = waves.getCurrentWave();
        boolean finalWave = wave == waves.getTotalWaves() || combat.wardenKilled();
        if (world.isClimbBattle()) {
            if (finalWave) world.getStats().snapshotWallet(world.getPlayer());
            combat.waveCleared();
        }
        int base = world.isClimbBattle() ? ClimbConfig.WAVE_BASE : GameConfig.WAVE_GOLD_BASE;
        int bonus = base + GameConfig.WAVE_GOLD_PER_WAVE * wave;
        lastWaveBonus = world.getModifier().waveBonus(bonus, world.getPlayer().getGold());
        world.getPlayer().earn(lastWaveBonus);
        world.getPlayer().addScore(GameConfig.SCORE_PER_WAVE * wave);
        for (GameListener listener : listeners) {
            listener.onWaveCleared(wave);
        }
        if (finalWave) {
            if (!world.isClimbBattle()) {
                world.getPlayer().addScore(world.getPlayer().getLives() * GameConfig.VICTORY_SCORE_PER_LIFE);
            }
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
