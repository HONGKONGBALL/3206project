/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Reports the cost of an action and the player's available gold.
 */
package towerdefense.exception;

/** A payment the player cannot afford. */
public class InsufficientGoldException extends GameException {
    private static final long serialVersionUID = 1L;
    private final int required;
    private final int available;

    /** Records the required and available amounts for the failed payment. */
    public InsufficientGoldException(int required, int available) {
        super("Requires " + required + " gold. Available gold: " + available + ".");
        this.required = required;
        this.available = available;
    }

    /** Returns the cost of the action. */
    public int getRequired() {
        return required;
    }

    /** Returns the gold available when payment was attempted. */
    public int getAvailable() {
        return available;
    }
}
