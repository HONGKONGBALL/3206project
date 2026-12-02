/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Drains ordered inputs on the simulation clock and verifies recorded runs.
 */
package towerdefense.climb.run;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.BiConsumer;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.exception.GameException;
import towerdefense.exception.InvalidActionException;

/** An ordered command history and the pending input for its next simulation step. */
public final class RunCommands {
    private final ClimbRun run;
    private final List<CommandRecord> history = new ArrayList<>();
    private final List<Runnable> pending = new ArrayList<>();
    private long tick;
    private int sequence;
    private BiConsumer<CommandRecord, Integer> receipt;
    private int speed = 1;
    private boolean muted;
    private boolean replay;

    RunCommands(ClimbRun run) { this.run = run; }

    void chooseDifficulty(Difficulty difficulty) {
        history.add(new CommandRecord(0, sequence++, 0, 0, "DIFFICULTY", CommandAction.DIFFICULTY, List.of(difficulty.name(), Long.toString(run.getSeed()))));
    }

    private CommandRecord stamp(CommandAction action, List<String> args) {
        RunStage screen = run.getStage();
        String phase = screen.name();
        int wave = 0;
        if (screen == RunStage.BATTLE) {
            World board = run.getWorld();
            GameState state = board.getState();
            phase = state == GameState.BUILD ? "COUNTDOWN" : state == GameState.WAVE ? "COMBAT" : state.name();
            wave = board.getCurrentWave();
        }
        return new CommandRecord(tick, sequence, screen == RunStage.DOORS ? 0 : run.getFloor(), wave, phase, action, args);
    }

    void recordChoice(CommandAction action, String... args) {
        CommandRecord record = stamp(action, List.of(args));
        history.add(record);
        if (receipt != null) {
            int price = 0;
            if (action == CommandAction.BUY) price = run.getCamp().getOffer(Integer.parseInt(args[0])).orElseThrow().getPrice();
            if (action == CommandAction.MEND) price = run.getCamp().getMendPrice();
            if (action == CommandAction.REROLL) price = RunConfig.REROLL_PRICE;
            receipt.accept(record, price);
        }
        sequence++;
    }

    /** Queues a battle command under the World lock; completion receives its error or an empty string. */
    public void enqueue(CommandAction action, Consumer<String> completion, String... args) {
        List<String> values = List.of(args);
        pending.add(() -> {
            try {
                applyBattle(action, values);
                completion.accept("");
            } catch (GameException e) {
                completion.accept(e.getMessage());
            }
        });
    }

    private void applyBattle(CommandAction action, List<String> args) throws GameException {
        if (!action.inBattle() || run.getStage() != RunStage.BATTLE) throw new InvalidActionException("Battle has ended.");
        if (run.getWorld().getState() == GameState.PAUSED && action != CommandAction.PAUSE
                && action != CommandAction.MUSIC) {
            throw new InvalidActionException("Resume the battle first.");
        }
        CommandRecord record = stamp(action, args);
        int before = run.getWorld().getPlayer().getGold();
        action.applyBattle(run.getWorld(), this, args);
        if (receipt != null) receipt.accept(record, before - run.getWorld().getPlayer().getGold());
        history.add(record);
        sequence++;
    }

    /** Observes accepted commands with their wallet charge, including negative sale receipts. */
    public void observeReceipts(BiConsumer<CommandRecord, Integer> observer) { receipt = observer; }

    /** Applies the current input batch in arrival order before advancing the simulation. */
    public void drain() {
        if (!pending.isEmpty()) {
            List<Runnable> batch = List.copyOf(pending);
            pending.clear();
            for (Runnable command : batch) command.run();
        }
    }

    void elapsed() { tick++; sequence = 0; }
    void toggleSpeed() { speed = speed == 1 ? 2 : 1; }
    void toggleMusic() { muted = !muted; }

    /** Returns the simulation speed chosen by the input stream. */
    public int getSpeedMultiplier() { return speed; }
    /** Returns whether the run's music toggle has been applied an odd number of times. */
    public boolean isMusicToggled() { return muted; }
    /** Identifies playback of an existing command history. */
    public boolean isReplay() { return replay; }

    /** Returns the number of elapsed game steps across this run. */
    public long getTick() { return tick; }
    /** Returns the accepted inputs in playback order. */
    public List<CommandRecord> getHistory() { return List.copyOf(history); }

    /** Recreates a recorded run and advances through the supplied final simulation tick. */
    public static ClimbRun replay(File root, long seed, List<CommandRecord> records, long endTick)
            throws IOException, GameException {
        return replay(root, seed, records, endTick, (run, record) -> { });
    }

    /** Replays recorded actions and reports the resulting state immediately after each accepted input. */
    public static ClimbRun replay(File root, long seed, List<CommandRecord> records, long endTick,
                                  BiConsumer<ClimbRun, CommandRecord> observer) throws IOException, GameException {
        CommandRecord first = records.get(0);
        boolean legacy = first.getArguments().size() == 1;
        long recorded = legacy ? seed : Long.parseLong(first.getArguments().get(1));
        ClimbRun copy = new ClimbRun(Difficulty.valueOf(first.getArguments().get(0)), recorded, root, true);
        RunCommands inputs = copy.getCommands();
        inputs.replay = true;
        if (legacy) {
            CommandRecord header = inputs.history.getFirst();
            inputs.history.set(0, new CommandRecord(header.getTick(), header.getSequence(), header.getFloor(),
                    header.getWave(), header.getPhase(), header.getAction(), List.of(header.getArguments().getFirst())));
        }
        inputs.check(first, inputs.history.get(0));
        observer.accept(copy, first);
        for (int i = 1; i < records.size(); i++) {
            CommandRecord expected = records.get(i);
            inputs.advanceTo(expected.getTick());
            if (copy.getStage() == RunStage.BATTLE) {
                synchronized (copy.getWorld()) { inputs.replayInput(expected); }
            } else {
                inputs.replayInput(expected);
            }
            observer.accept(copy, expected);
        }
        inputs.advanceTo(endTick);
        return copy;
    }

    private void replayInput(CommandRecord expected) throws IOException, GameException {
        check(expected, stamp(expected.getAction(), expected.getArguments()));
        int before = history.size();
        if (expected.getAction().inBattle()) applyBattle(expected.getAction(), expected.getArguments());
        else expected.getAction().applyChoice(run, expected.getArguments());
        if (history.size() != before + 1) throw new IllegalArgumentException("Replay action was unavailable.");
    }

    private void advanceTo(long next) {
        if (next < tick) throw new IllegalArgumentException("Replay tick precedes the previous input.");
        while (tick < next) {
            long before = tick;
            if (run.getStage() == RunStage.BATTLE) {
                World board = run.getWorld();
                synchronized (board) { board.update(GameConfig.STEP); }
            }
            if (before == tick) throw new IllegalArgumentException("Replay clock is held at tick " + tick);
        }
    }

    private void check(CommandRecord expected, CommandRecord actual) {
        if (expected.getFloor() != actual.getFloor() || expected.getWave() != actual.getWave()
                || !expected.getPhase().equals(actual.getPhase()) || expected.getTick() != actual.getTick()
                || expected.getSequence() != actual.getSequence() || expected.getAction() != actual.getAction()
                || !expected.getArguments().equals(actual.getArguments())) {
            throw new IllegalArgumentException("Replay differs at tick " + actual.getTick() + " sequence " + actual.getSequence());
        }
    }
}
