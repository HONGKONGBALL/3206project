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
import towerdefense.climb.enemy.SpireWarden;
import towerdefense.entity.fx.Burst;
import towerdefense.entity.fx.FloatingText;

/** Runs the wave clock and settles transitions between game phases. */
final class WaveSession {
    private int lastWaveBonus;
    private double accumulated;
    private GameState beforePause = GameState.BUILD;
    private boolean autoStart;
    /** True while the floor opening or the summit's second phase waits, untimed, for the player's call. */
    private boolean awaitingCall = true;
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

    /** Enables automatic wave starts after the build countdown. */
    void enableAutoStart() {
        autoStart = true;
    }

    /** Returns simulation seconds until auto-start, positive infinity while awaiting an untimed call, or zero with auto-start off. */
    double getSecondsToNextWave() {
        if (!autoStart) return 0;
        if (awaitingCall && (state == GameState.BUILD
                || (state == GameState.PAUSED && beforePause == GameState.BUILD))) return Double.POSITIVE_INFINITY;
        return secondsToNextWave;
    }

    /** Returns the gold a manual call would award at this instant. */
    int callBonus() {
        if (state != GameState.BUILD || !world.isClimbBattle() || awaitingCall) return 0;
        double half = GameConfig.NEXT_WAVE_DELAY / 2;
        if (secondsToNextWave + GameConfig.TIME_EPSILON < half) return 0;
        return world.getModifier().earlyCallBonus(ClimbConfig.LATER_CALL);
    }

    /** Starts the next wave during the build phase. */
    void startNextWave() {
        if (state == GameState.BUILD) {
            world.getPlayer().earn(callBonus());
            waves.startNextWave();
            secondsToNextWave = 0;
            awaitingCall = false;
            state = GameState.WAVE;
            world.addEffect(FloatingText.banner(world.getMap().cols() / 2.0, world.getMap().rows() / 2.0,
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
        if (state == GameState.BUILD && autoStart && !awaitingCall) {
            secondsToNextWave -= dt;
            if (secondsToNextWave <= GameConfig.TIME_EPSILON) {
                startNextWave();
            }
        }
        if (state == GameState.WAVE && !combat.wardenKilled()) {
            waves.update(dt, world);
        }
        combat.update(dt);
        if (state == GameState.WAVE) shatterTowers();
        if (combat.wardenKilled()) {
            finishSummit();
        } else if (combat.wardenEscaped() || world.getPlayer().getLives() == 0) {
            endGame(false);
        } else if (combat.takeWallFall() && state == GameState.WAVE) {
            // The wall comes down on the remaining attackers and the citadel opens at once.
            waves.cancelSpawns();
            combat.collapseBoard();
            clearWave();
        } else if (state == GameState.WAVE && waves.isSpawningFinished() && combat.isClear()) {
            clearWave();
        }
    }

    /** Lets the sealed Warden shatter every tower (refunded in full) as it nears the outer gate. */
    private void shatterTowers() {
        for (var enemy : world.getEnemies()) {
            if (!(enemy instanceof SpireWarden warden) || !warden.shattersTowersNow()) continue;
            for (var tower : world.getTowers()) world.addEffect(Burst.blast(tower.getX(), tower.getY(), 0.9));
            for (GameListener listener : listeners) listener.onTowersShattered(warden);
            world.getTowerActions().refundBoard();
            world.addEffect(FloatingText.banner(world.getMap().cols() / 2.0, world.getMap().rows() / 2.0,
                    "The Warden shatters your towers — gold refunded."));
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
        int base = ClimbConfig.WAVE_BASE;
        int bonus = base + GameConfig.WAVE_GOLD_PER_WAVE * wave;
        lastWaveBonus = world.getModifier().waveBonus(bonus, world.getPlayer().getGold());
        world.getPlayer().earn(lastWaveBonus);
        world.getPlayer().addScore(GameConfig.SCORE_PER_WAVE * wave);
        for (GameListener listener : listeners) {
            listener.onWaveCleared(wave);
        }
        if (finalWave) {
            endGame(true);
        } else {
            if (wave + 1 == world.getMap().phaseWave()) {
                assert world.getEnemies().isEmpty();
                world.getTowerActions().refundBoard();
                world.getMap().switchPhase();
                world.addEffect(FloatingText.banner(world.getMap().cols() / 2.0, world.getMap().rows() / 2.0,
                        "Into the citadel — your towers are refunded."));
                // Like the floor opening, the citadel waits for the player to rebuild and call the wave.
                awaitingCall = true;
            }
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
