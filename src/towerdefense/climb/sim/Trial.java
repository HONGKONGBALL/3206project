/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Plays one seeded climb, measures active ticks and collects distinct opportunities.
 */
package towerdefense.climb.sim;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;
import towerdefense.climb.run.*;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.*;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.GameException;

/** One independent reference player using the recorded run actions. */
final class Trial {
    private final ClimbRun run;
    private final boolean competent;
    private final ShopPolicy shop;
    private final ScreenPolicy choices;
    private final long[] combat = new long[RunConfig.floors()];
    private final List<String> doors = new ArrayList<>();
    private int leaks;
    private int waves;
    private int shardSpend;
    private int goldSpend;
    private final List<String> actions = new ArrayList<>();
    private final TransactionProbe probe;

    Trial(boolean competent, Difficulty difficulty, long seed, String fork, boolean take) {
        this.competent = competent;
        run = ClimbRun.simulation(difficulty, seed);
        shop = fork.isEmpty() ? new ShopPolicy(competent) : new ShopPolicy(competent, fork, take);
        choices = new ScreenPolicy(competent, shop, fork, take);
        probe = new TransactionProbe(fork);
        if (!fork.isEmpty()) run.getCommands().observeReceipts(this::receipt);
    }

    void play() throws IOException, GameException {
        while (run.getStage() == RunStage.DOORS) {
            int slot = choices.door(run);
            Door door = run.getDoors().get(slot);
            doors.add(door.getMapName() + "/" + door.getOmen().name());
            World board = run.enterDoor(slot);
            probe.enter(run, choices.forked());
            battle(board);
            probe.settled(run);
            waves += board.getStats().getWavesCleared();
            leaks += board.getStats().getEscaped();
            choices.rewards(run);
        }
    }

    private void battle(World board) {
        int last = -1;
        int escaped = 0;
        while (run.getStage() == RunStage.BATTLE) {
            if (board.getState() == GameState.BUILD && last != board.getCurrentWave()) {
                last = board.getCurrentWave();
                if (!probe.prepareSale(run, shop)) shop.countdown(run, probe);
                if (last == 0 || Double.isInfinite(board.getSecondsToNextWave()) || (competent && !probe.deadlinePending() && escaped == board.getStats().getEscaped())) {
                    run.getCommands().enqueue(CommandAction.CALL, Trial::accepted);
                    run.getCommands().drain();
                }
                escaped = board.getStats().getEscaped();
            }
            probe.deadline(run);
            boolean active = board.getState() == GameState.WAVE
                    || board.getSecondsToNextWave() <= GameConfig.STEP + GameConfig.TIME_EPSILON;
            board.update(GameConfig.STEP);
            if (active) combat[run.getFloor() - 1]++;
        }
    }

    private static void accepted(String error) {
        if (!error.isEmpty()) throw new IllegalStateException(error);
    }

    boolean forked() { return choices.forked() || shop.forked(); }

    private void receipt(CommandRecord record, int charge) {
        if (!forked()) return;
        CommandAction action = record.getAction();
        if (record.getPhase().equals("CAMP")) shardSpend += charge;
        else if (action != CommandAction.CALL) goldSpend += charge;
        actions.add(record.getFloor() + "." + record.getWave() + "@" + record.getTick() + "." + record.getSequence()
                + ":" + action + "(" + String.join(",", record.getArguments()) + ")/" + charge);
    }

    String branchRow() {
        boolean tithe = !shop.titheIdentity().isEmpty();
        int credited = shop.titheKills();
        int income = credited * towerdefense.climb.ClimbConfig.TITHE_GOLD;
        return String.join("\t", won() ? "WIN" : "LOSS", Integer.toString(floor()), Integer.toString(waves),
                Integer.toString(leaks), Integer.toString(run.getLives()), Integer.toString(shardSpend - probe.settlement()),
                Integer.toString(goldSpend - probe.callPayment() - income), Integer.toString(tithe ? 1 : probe.opportunities()),
                Integer.toString(tithe ? (credited > 0 ? 1 : 0) : probe.uses()), tithe ? shop.titheIdentity() : probe.identity(),
                String.join(";", actions), tithe ? shop.forkAction() : probe.description(), Integer.toString(shop.titheFee()),
                Integer.toString(credited), Integer.toString(income));
    }

    ClimbRun completedRun() { return run; }

    long ticks() { return Arrays.stream(combat).sum(); }
    boolean won() { return run.isVictory(); }
    int floor() { return run.getFloor(); }

    String row() {
        TreeSet<String> opportunities = new TreeSet<>(shop.opportunities());
        choices.opportunities().forEach(r -> opportunities.add(r.name()));
        TreeSet<String> picks = new TreeSet<>(shop.taken());
        run.getRelics().forEach(r -> picks.add(r.name()));
        List<String> masteries = picks.stream().filter(s -> Arrays.stream(Mastery.values())
                .anyMatch(m -> m.name().equals(s))).toList();
        List<String> hybrids = picks.stream().filter(s -> s.equals("STANDARD") || s.startsWith("STANDARD_") ||
                Arrays.stream(TowerType.values()).anyMatch(t -> t.isHybrid() && t.name().equals(s))).toList();
        return String.join("\t", competent ? "competent" : "naive", run.getDifficulty().name(),
                Long.toString(run.getSeed()), won() ? "WIN" : "LOSS", Integer.toString(floor()),
                Integer.toString(run.getLives()), Integer.toString(run.getScore()), Long.toString(ticks()),
                Double.toString(ticks() * GameConfig.STEP), joined(run.getRelics()),
                joined(run.getUnlocked().subList(3, run.getUnlocked().size())), joined(masteries), joined(hybrids),
                joined(doors), joined(opportunities), joined(picks), Integer.toString(leaks),
                Arrays.stream(combat).mapToObj(Long::toString).collect(Collectors.joining(",")),
                BuildIdentity.RULES, BuildIdentity.POLICY, BuildIdentity.NUMBERS, BuildIdentity.LABEL, BuildIdentity.MANIFEST);
    }

    private static String joined(Iterable<?> values) {
        List<String> parts = new ArrayList<>();
        for (Object value : values) parts.add(value.toString());
        return String.join(",", parts);
    }
}
