/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Stores one accepted input and its position on the run clock.
 */
package towerdefense.climb.run;

import java.util.List;

/** The immutable pre-command state used to verify a replay. */
public final class CommandRecord {
    private final long tick;
    private final int sequence;
    private final int floor;
    private final int wave;
    private final String phase;
    private final CommandAction action;
    private final List<String> arguments;

    /** Creates a recorded input from its saved state stamp and arguments. */
    public CommandRecord(long tick, int sequence, int floor, int wave, String phase, CommandAction action, List<String> arguments) {
        this.tick = tick;
        this.sequence = sequence;
        this.floor = floor;
        this.wave = wave;
        this.phase = phase;
        this.action = action;
        this.arguments = List.copyOf(arguments);
    }

    /** Returns elapsed simulation steps at acceptance. */
    public long getTick() { return tick; }
    /** Returns the order within the held run tick. */
    public int getSequence() { return sequence; }
    /** Returns the entered floor or zero before entry. */
    public int getFloor() { return floor; }
    /** Returns the entered wave or zero before entry. */
    public int getWave() { return wave; }
    /** Returns the screen or battle phase before applying the input. */
    public String getPhase() { return phase; }
    /** Returns the applied action. */
    public CommandAction getAction() { return action; }
    /** Returns its ordered arguments. */
    public List<String> getArguments() { return arguments; }
}
