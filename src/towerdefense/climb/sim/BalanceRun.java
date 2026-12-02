/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Runs independent reference players and emits seed-ordered cohort rows.
 */
package towerdefense.climb.sim;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.ClimbLaunch;

/** Headless balance runner with inclusive seed bounds and seed-ordered output. */
public final class BalanceRun {
    private static final String HEADER = "player\tdifficulty\tseed\tresult\tfloor\tlives\tscore\tcombatTicks"
            + "\tcombatSeconds\trelics\tblueprints\tmasteries\thybrids\tdoors\topportunities\tpicks\tleaks\tfloorTicks\trules\tpolicyDigest\tnumbersDigest\tfixtureLabel\tstatManifest";

    private BalanceRun() { }

    /** Accepts naive|competent|all, difficulty|all, first seed, last seed and optional workers, option and take|hold. */
    public static void main(String[] args) throws Exception {
        ClimbLaunch launch = new ClimbLaunch(args);
        List<String> arguments = new ArrayList<>(launch.positional());
        if (launch.seed().isPresent()) {
            String seed = Long.toString(launch.seed().getAsLong());
            arguments.add(2, seed);
            arguments.add(3, seed);
        }
        if (arguments.size() == 2) {
            String seed = Long.toString(new java.util.Random().nextLong());
            arguments.add(seed);
            arguments.add(seed);
        }
        args = arguments.toArray(String[]::new);
        if (args.length < 4) throw new IllegalArgumentException("Usage: BalanceRun player difficulty first last [workers [option take|hold]]");
        long first = Long.parseLong(args[2]);
        long last = Long.parseLong(args[3]);
        if (first > last) throw new IllegalArgumentException("First seed must precede last seed.");
        int workers = args.length > 4 ? Integer.parseInt(args[4]) : Runtime.getRuntime().availableProcessors();
        List<Difficulty> levels = args[1].equalsIgnoreCase("all") ? List.of(Difficulty.values())
                : List.of(Difficulty.valueOf(args[1].toUpperCase(Locale.ROOT)));
        List<String> players = args[0].equals("all") ? List.of("naive", "competent") : List.of(args[0]);
        long start = System.nanoTime();
        System.out.println(HEADER);
        try (ExecutorService pool = Executors.newFixedThreadPool(workers)) {
            for (String player : players) {
                if (!List.of("naive", "competent").contains(player)) throw new IllegalArgumentException("Unknown player " + player);
                for (Difficulty difficulty : levels) batch(pool, player, difficulty, first, last, args);
            }
        }
        System.err.printf(Locale.ROOT, "Elapsed %.3f seconds%n", (System.nanoTime() - start) / 1e9);
    }

    private static void batch(ExecutorService pool, String player, Difficulty level,
                              long first, long last, String[] args) throws Exception {
        List<Callable<Result>> jobs = new ArrayList<>();
        for (long seed = first; ; seed++) {
            final long number = seed;
            jobs.add(() -> {
                Trial trial = new Trial(player.equals("competent"), level, number,
                        args.length > 5 ? args[5] : "", args.length > 6 && args[6].equals("take"));
                trial.play();
                return new Result(trial);
            });
            if (seed == last) break;
        }
        int wins = 0;
        int[] floors = new int[jobs.size()];
        int index = 0;
        for (Future<Result> future : pool.invokeAll(jobs)) {
            Result result = future.get();
            System.out.println(result.row);
            if (result.won) wins++;
            floors[index++] = result.floor;
        }
        Arrays.sort(floors);
        System.err.printf(Locale.ROOT, "%s %s wins %d/%d median floor %.1f%n", player, level, wins, floors.length,
                (floors[(floors.length - 1) / 2] + floors[floors.length / 2]) / 2.0);
    }

    private static final class Result {
        private final String row;
        private final int floor;
        private final boolean won;

        Result(Trial trial) {
            row = trial.row();
            won = trial.won();
            floor = trial.floor();
        }
    }
}
