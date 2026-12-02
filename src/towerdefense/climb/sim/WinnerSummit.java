/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Replays the lowest-numbered competent Knight win and logs its actual summit.
 */
package towerdefense.climb.sim;

import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.stream.Stream;
import towerdefense.climb.run.*;
import towerdefense.test.BattleLedger;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.entity.tower.Tower;

/** Verifies a main-cohort result and publishes the battle with its real carried inventory. */
public final class WinnerSummit {
    private final PrintWriter output;
    private BattleLedger ledger;

    private WinnerSummit(PrintWriter output) { this.output = output; }

    /** Accepts a main-cohort TSV and an output directory. */
    public static void main(String[] args) throws Exception {
        String winner;
        try (Stream<String> lines = Files.lines(new File(args[0]).toPath())) {
            winner = lines.filter(line -> line.startsWith("competent\tKNIGHT\t"))
                    .filter(line -> line.split("\t", 5)[3].equals("WIN"))
                    .min((left, right) -> Long.compare(seed(left), seed(right))).orElseThrow();
        }
        long seed = seed(winner);
        if (seed < 0 || seed > 199) throw new AssertionError("Winner outside main cohort.");
        Trial trial = new Trial(true, Difficulty.KNIGHT, seed, "", false);
        trial.play();
        if (!trial.won() || !trial.row().equals(winner)) throw new AssertionError("Cohort row differs for seed " + seed);
        ClimbRun run = trial.completedRun();
        File dir = new File(args[1]);
        if (!dir.isDirectory() && !dir.mkdirs()) throw new IllegalStateException("Cannot create output directory.");
        File first = new File(dir, "winning-summit.tsv");
        File second = new File(dir, "winning-summit-replay.tsv");
        for (File file : List.of(first,second)) {
            try (PrintWriter out = new PrintWriter(file, StandardCharsets.UTF_8)) {
                WinnerSummit observer = new WinnerSummit(out);
                ClimbRun replay = RunCommands.replay(new File("."), seed, run.getCommands().getHistory(),
                        run.getCommands().getTick(), observer::accepted);
                if (!replay.isVictory() || run.getScore() != replay.getScore() || run.getShards() != replay.getShards()
                        || run.getLives() != replay.getLives()) throw new AssertionError("Terminal result changed.");
                if (file.equals(first)) writeBoard(dir, replay);
                observer.ledger.input("final-shards=" + replay.getShards() + " score=" + replay.getScore());
            }
        }
        if (Files.mismatch(first.toPath(),second.toPath()) != -1) throw new AssertionError("Summit ledgers differ.");
        try (PrintWriter out = new PrintWriter(new File(dir, "winning-run-commands.tsv"), StandardCharsets.UTF_8)) {
            out.println("tick\tseq\tfloor\twave\tphase\taction\targs");
            for (CommandRecord r : run.getCommands().getHistory()) {
                out.println(r.getTick() + "\t" + r.getSequence() + "\t" + r.getFloor() + "\t" + r.getWave() + "\t"
                        + r.getPhase() + "\t" + r.getAction() + "\t" + String.join(" ",r.getArguments()));
            }
        }
        System.out.println(winner);
    }

    private static void writeBoard(File dir, ClimbRun replay) throws Exception {
        try (PrintWriter out = new PrintWriter(new File(dir, "winning-summit-towers.tsv"), StandardCharsets.UTF_8)) {
            out.println("creationId\ttower\tcol\trow\tlevel\tmastery\tstandard\ttargetMode");
            for (Tower tower : replay.getWorld().getTowers()) {
                ClimbTower t = (ClimbTower)tower;
                out.println(t.getCreationId() + "\t" + t.getType().name() + "\t" + t.getCol() + "\t" + t.getRow()
                        + "\t" + t.getLevel() + "\t" + (t.getMastery() == null ? "-" : t.getMastery().name())
                        + "\t" + t.isStandard() + "\t" + t.getTargeting().name());
            }
        }
    }

    private static long seed(String row) { return Long.parseLong(row.split("\t",4)[2]); }

    private void accepted(ClimbRun run, CommandRecord input) {
        if (run.getFloor() != 10 || run.getStage() != RunStage.BATTLE) return;
        if (input.getAction() == CommandAction.DOOR) {
            int slot = Integer.parseInt(input.getArguments().get(0));
            Door door = run.getDoors().get(slot);
            ledger = new BattleLedger(run.getWorld(), output);
            ledger.input("seed=" + run.getSeed() + " door=" + (slot + 1) + " map=" + door.getMapName() + " omen="
                    + door.getOmen() + " inventory=" + run.getRelics() + " unlocked=" + run.getUnlocked()
                    + " shards=" + run.getShards() + " lives=" + run.getLives());
        }
        ledger.input(input.getAction().name() + " " + String.join(" ",input.getArguments())
                + " runTick=" + input.getTick() + " seq=" + input.getSequence());
    }
}
