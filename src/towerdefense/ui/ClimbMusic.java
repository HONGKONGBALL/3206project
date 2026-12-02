/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Selects the score for the current climb destination.
 */
package towerdefense.ui;

import towerdefense.audio.MusicPlayer;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.climb.run.ClimbRun;
import towerdefense.core.GameState;
import towerdefense.core.World;

/** Music cues for the climb's battle and choice screens. */
final class ClimbMusic {
    private static final String CAMP = "camp";

    private ClimbMusic() { }

    static String camp() { return CAMP; }

    static void battle(MusicPlayer player, ClimbRun run, World world) {
        player.play(track(run.getAct(), world));
    }

    static String track(Act act, World world) {
        GameState state = world.getState();
        if (state == GameState.VICTORY || state == GameState.GAME_OVER) return CAMP;
        if (world.getCurrentWave() > 0 && world.getSecondsToNextWave() == 0
                && world.getWaveGroups(world.getCurrentWave()).stream().anyMatch(g -> g.getType().isBoss())) {
            return "boss";
        }
        return switch (act) {
            case GREENWOOD -> "greenwood";
            case FROSTPASS -> "frostpass";
            case CINDERLANDS -> "cinder";
            case SUMMIT -> "boss";
        };
    }
}
