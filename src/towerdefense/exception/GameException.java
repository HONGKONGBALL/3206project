/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Defines the checked exception shared by game errors.
 */
package towerdefense.exception;

/** A game error with a message suitable for the player. */
public class GameException extends Exception {
    private static final long serialVersionUID = 1L;

    /** Creates a game error with the supplied explanation. */
    public GameException(String message) {
        super(message);
    }
}
