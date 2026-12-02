/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Selects distinct eligible Knight seeds and measures adoption among eligible winners.
 */
package towerdefense.climb.sim;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import towerdefense.climb.run.Relic;
import towerdefense.climb.tower.Mastery;
import towerdefense.entity.tower.TowerType;

final class OptionSample {
    static final int TARGET = 30;
    private static final int LAST_SUPPLEMENTAL_SEED = 4199;
    private final String option;
    private final List<Integer> seeds = new ArrayList<>();
    private final Counts main = new Counts();
    private final Counts extra = new Counts();
    private final Counts expanded = new Counts();

    private static final class Counts {
        private int takers, decliners, takeWins, declineWins;

        void add(boolean took, boolean won) {
            if (took) {
                takers++;
                if (won) takeWins++;
            } else {
                decliners++;
                if (won) declineWins++;
            }
        }

        int wins() { return takeWins + declineWins; }

        String adoption() {
            if (wins() < TARGET) return "OPEN_ELIGIBLE_WINS";
            return takeWins * 10 < wins() || takeWins * 10 > wins() * 8 ? "OUTSIDE_BAND" : "WITHIN_BAND";
        }

        String rates() {
            if (takers < TARGET && decliners < TARGET) return "OPEN_TAKERS_AND_DECLINERS";
            if (takers < TARGET) return "OPEN_TAKERS";
            if (decliners < TARGET) return "OPEN_DECLINERS";
            long numerator = Math.abs((long) takeWins * decliners - (long) declineWins * takers);
            return numerator * 5 >= (long) takers * decliners ? "GAP_AT_LEAST_20PP" : "GAP_BELOW_20PP";
        }

        boolean disputed() { return adoption().equals("OUTSIDE_BAND") || rates().equals("GAP_AT_LEAST_20PP"); }
        boolean sufficient() { return wins() >= TARGET && takers >= TARGET && decliners >= TARGET; }
        String columns() { return takers + "\t" + takeWins + "\t" + decliners + "\t" + declineWins; }
    }

    OptionSample(String option) { this.option = option; }

    String name() { return option; }
    List<Integer> seeds() { return List.copyOf(seeds); }
    boolean sufficient() { return expanded.sufficient(); }
    boolean disputed() { return main.disputed() || expanded.disputed(); }
    String adoption() { return expanded.adoption(); }

    void add(boolean supplemental, boolean took, boolean won) {
        if (supplemental && sufficient()) return;
        (supplemental ? extra : main).add(took, won);
        expanded.add(took, won);
    }

    String counts() {
        return main.wins() + "\t" + extra.wins() + "\t" + expanded.takeWins + "\t" + expanded.adoption()
                + "\t" + main.columns() + "\t" + extra.columns() + "\t" + main.adoption()
                + "\t" + main.rates() + "\t" + expanded.rates();
    }

    static Map<String, OptionSample> roster() {
        Map<String, OptionSample> result = new LinkedHashMap<>();
        for (TowerType type : TowerType.values()) {
            if (type.isClimb()) result.put(type.name(), new OptionSample(type.name()));
        }
        for (TowerType type : TowerType.values()) {
            if (type.isClimbBase() && type != TowerType.WAR_BANNER) {
                String carrier = "STANDARD_" + type.name();
                result.put(carrier, new OptionSample(carrier));
            }
        }
        result.put("STANDARD", new OptionSample("STANDARD"));
        for (Mastery m : Mastery.values()) result.put(m.name(), new OptionSample(m.name()));
        for (Relic r : Relic.values()) result.put(r.name(), new OptionSample(r.name()));
        return result;
    }

    static void read(Path file, boolean supplemental, Map<String, OptionSample> options) throws IOException {
        try (BufferedReader in = Files.newBufferedReader(file)) {
            String first = in.readLine();
            if (first == null) throw new IOException("Missing cohort header in " + file);
            List<String> columns = Arrays.asList(first.split("\t"));
            int player = columns.indexOf("player");
            int level = columns.indexOf("difficulty");
            int seed = columns.indexOf("seed");
            int result = columns.indexOf("result");
            int offers = columns.indexOf("opportunities");
            int picks = columns.indexOf("picks");
            int rules = columns.indexOf("rules");
            int policy = columns.indexOf("policyDigest");
            int numbers = columns.indexOf("numbersDigest");
            int label = columns.indexOf("fixtureLabel");
            int manifest = columns.indexOf("statManifest");
            if (List.of(player, level, seed, result, offers, picks, rules, policy, numbers, label, manifest).contains(-1)) {
                throw new IOException("Missing cohort columns in " + file);
            }
            TreeMap<Integer, String[]> sorted = new TreeMap<>();
            for (String line = in.readLine(); line != null; line = in.readLine()) {
                String[] row = line.split("\t", -1);
                if (row.length != columns.size()) throw new IOException("Incomplete cohort row in " + file);
                if (!row[player].equals("competent") || !row[level].equals("KNIGHT")) continue;
                if (!BuildIdentity.LABEL.equals(row[label]) || !BuildIdentity.MANIFEST.equals(row[manifest])
                        || !BuildIdentity.RULES.equals(row[rules]) || !BuildIdentity.POLICY.equals(row[policy])
                        || !BuildIdentity.NUMBERS.equals(row[numbers])) {
                    throw new IOException("Cohort and fork build differ for seed " + row[seed] + " in " + file);
                }
                int id = Integer.parseInt(row[seed]);
                if (id < (supplemental ? 200 : 0) || id > (supplemental ? LAST_SUPPLEMENTAL_SEED : 199)
                        || sorted.put(id, row) != null) throw new IOException("Unexpected cohort seed " + id);
            }
            collect(sorted, result, offers, picks, supplemental, options);
            if (supplemental && sorted.size() < LAST_SUPPLEMENTAL_SEED - 199
                    && options.values().stream().anyMatch(s -> !s.sufficient())) {
                throw new IOException("Sparse options require more supplemental seeds after " + (199 + sorted.size()));
            }
        }
    }

    private static void collect(TreeMap<Integer, String[]> rows, int result, int offers, int picks,
                                boolean supplemental, Map<String, OptionSample> options) throws IOException {
        if (!supplemental && rows.size() != 200) {
            throw new IOException("Expected 200 main competent Knight seeds, found " + rows.size());
        }
        if (supplemental && !rows.isEmpty() && rows.lastKey() != 199 + rows.size()) {
            throw new IOException("Supplemental seeds must form a consecutive prefix starting at 200.");
        }
        for (Map.Entry<Integer, String[]> entry : rows.entrySet()) {
            String[] row = entry.getValue();
            boolean won = row[result].equals("WIN");
            Set<String> bought = Set.of(row[picks].split(","));
            for (String offered : row[offers].split(",")) {
                if (offered.isEmpty()) continue;
                OptionSample sample = options.get(offered);
                if (sample == null) throw new IOException("Unexpected option " + offered);
                if (sample.seeds.size() < TARGET) sample.seeds.add(entry.getKey());
                sample.add(supplemental, bought.contains(offered), won);
            }
        }
    }
}
