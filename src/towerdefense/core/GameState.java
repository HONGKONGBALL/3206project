/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Names the phases that control whether the simulation advances.
 */
package towerdefense.core;

/** The phases of a tower-defense game. */
public enum GameState {
    BUILD("Build phase"), WAVE("Wave in progress"), PAUSED("Paused"),
    GAME_OVER("Game over"), VICTORY("Victory");

    private final String displayLabel;

    GameState(String displayLabel) {
        this.displayLabel = displayLabel;
    }

    /** Returns the phase label shown to the player. */
    public String getDisplayLabel() {
        return displayLabel;
    }
}
