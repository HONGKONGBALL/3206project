/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Reports an unavailable tower action.
 */
package towerdefense.exception;

/** A checked error for an action unavailable on the selected tower. */
public class InvalidActionException extends GameException {
    private static final long serialVersionUID = 1L;

    /** Records the reason displayed to the player. */
    public InvalidActionException(String message) {
        super(message);
    }
}
