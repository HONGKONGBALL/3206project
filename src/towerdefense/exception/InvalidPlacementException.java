/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Reports why a tower cannot be placed on a tile.
 */
package towerdefense.exception;

/** A placement failure caused by the chosen tile. */
public class InvalidPlacementException extends GameException {
    private static final long serialVersionUID = 1L;

    /** Describes the problem with the chosen tile. */
    public InvalidPlacementException(String message) {
        super(message);
    }
}
