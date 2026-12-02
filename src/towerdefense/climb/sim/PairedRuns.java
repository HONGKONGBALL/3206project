/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Runs preregistered option forks and writes seed-level evidence and verdict counts.
 */
package towerdefense.climb.sim;

import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import towerdefense.climb.run.Difficulty;

/** Replays the first eligible Knight seeds on both sides of every disputed choice. */
public final class PairedRuns {
    private static final String METRICS = "result floor waves leaks lives shardSpend goldSpend useOpportunities"
            + " uses transactionIdentity actions transactionDetail titheFee titheCreditedKills titheIncome";
    private static final String SUMMARY = "option\tkind\tmainEligibleWins\textraEligibleWins\twinningTakes\tadoptionStatus"
            + "\tmainTakers\tmainTakerWins\tmainDecliners\tmainDeclinerWins\textraTakers\textraTakerWins\textraDecliners"
            + "\textraDeclinerWins\tmainAdoptionStatus\tmainRateStatus\texpandedRateStatus"
            + "\tpairs\ttakeRunOnly\tholdRunOnly\ttakeOtherGameplay\tholdOtherGameplay\ttakeSpendOnly\tholdSpendOnly"
            + "\ttakeUseOpportunities\tholdUseOpportunities\ttakeUses\tholdUses\tmatchedUses\ttransactionMismatches\tverdict\tfixtureLabel\tstatManifestDigest\tnumbersDigest";
    private PairedRuns() { }

    private static String identity() { return BuildIdentity.LABEL + "\t" + BuildIdentity.MANIFEST + "\t" + BuildIdentity.NUMBERS; }

    /** Accepts main.tsv, supplemental.tsv, output.tsv, optional worker count and suspected option names. */
    public static void main(String[] args) throws Exception {
        if (args.length < 3 || args.length > 5) {
            throw new IllegalArgumentException("Usage: PairedRuns main.tsv supplemental.tsv output.tsv [workers [suspected,...]]");
        }
        Map<String, OptionSample> options = OptionSample.roster();
        OptionSample.read(Path.of(args[0]), false, options);
        Set<String> suspected = new HashSet<>(Set.of("TESLA_COIL", "BALLISTA", "TITHE"));
        if (args.length == 5 && !args[4].isEmpty()) suspected.addAll(List.of(args[4].split(",")));
        if (!options.keySet().containsAll(suspected)) throw new IllegalArgumentException("Unknown suspected option.");
        int workers = args.length > 3 ? Integer.parseInt(args[3]) : Runtime.getRuntime().availableProcessors();
        Path detailsPath = Path.of(args[2]);
        Path summaryPath = detailsPath.resolveSibling("summary.tsv");
        if (detailsPath.equals(summaryPath)) throw new IllegalArgumentException("Choose a separate pair details filename.");
        try (BufferedWriter details = Files.newBufferedWriter(detailsPath);
             BufferedWriter summary = Files.newBufferedWriter(summaryPath);
             ExecutorService pool = Executors.newFixedThreadPool(workers)) {
            details.write("option\tseed\tdecision");
            for (String side : List.of("take", "hold")) {
                for (String field : METRICS.split(" ")) details.write("\t" + side + "_" + field);
            }
            details.write("\tfixtureLabel\tstatManifestDigest\tnumbersDigest");
            details.newLine();
            summary.write(SUMMARY);
            summary.newLine();
            Map<String, PairVerdict> completed = new HashMap<>();
            for (OptionSample option : options.values()) {
                if (refer(option, suspected) && option.seeds().size() == OptionSample.TARGET) {
                    PairVerdict verdict = new PairVerdict(TransactionProbe.economic(option.name()));
                    fork(pool, option, verdict, details);
                    details.flush();
                    completed.put(option.name(), verdict);
                }
            }
            OptionSample.read(Path.of(args[1]), true, options);
            for (OptionSample option : options.values()) {
                report(pool, option, suspected, completed.get(option.name()), details, summary);
            }
        }
    }

    private static boolean refer(OptionSample option, Set<String> suspected) {
        return !option.name().equals("STANDARD") && (option.disputed() || suspected.contains(option.name()));
    }

    private static void report(ExecutorService pool, OptionSample option, Set<String> suspected,
                               PairVerdict previous, BufferedWriter details, BufferedWriter summary) throws Exception {
        boolean economic = TransactionProbe.economic(option.name());
        PairVerdict result = previous == null ? new PairVerdict(economic) : previous;
        String verdict;
        if (option.name().equals("STANDARD")) verdict = "AGGREGATE";
        else if (refer(option, suspected)) {
            if (previous == null) fork(pool, option, result, details);
            verdict = result.outcome();
        } else verdict = option.sufficient() ? "WITHIN_SCREENS" : "OPEN_SCREEN_DENOMINATOR";
        summary.write(option.name() + "\t" + (economic ? "economic" : "combat") + "\t" + option.counts()
                + "\t" + result.totals() + "\t" + verdict + "\t" + identity());
        summary.newLine();
        summary.flush();
        details.flush();
    }

    private static void fork(ExecutorService pool, OptionSample option, PairVerdict result,
                             BufferedWriter details) throws Exception {
        List<Callable<String[]>> jobs = new ArrayList<>();
        for (int seed : option.seeds()) {
            jobs.add(() -> {
                String[] row = new String[2];
                for (int i = 0; i < row.length; i++) {
                    Trial trial = new Trial(true, Difficulty.KNIGHT, seed, option.name(), i == 0);
                    trial.play();
                    if (!trial.forked()) throw new IllegalStateException("Missing fork " + option.name() + " seed " + seed);
                    row[i] = trial.branchRow();
                }
                return row;
            });
        }
        List<Future<String[]>> pairs = pool.invokeAll(jobs);
        List<Integer> seeds = option.seeds();
        for (int i = 0; i < pairs.size(); i++) {
            String[] rows = pairs.get(i).get();
            String decision = result.compare(rows[0].split("\t", -1), rows[1].split("\t", -1));
            details.write(option.name() + "\t" + seeds.get(i) + "\t" + decision + "\t" + rows[0] + "\t" + rows[1] + "\t" + identity());
            details.newLine();
        }
    }
}
