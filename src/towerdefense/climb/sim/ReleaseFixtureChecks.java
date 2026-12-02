/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Verifies the four policy battle replays and the supplemental decision fixtures.
 */
package towerdefense.climb.sim;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Stream;
import towerdefense.climb.run.CampRerollCheck;
import towerdefense.climb.run.Difficulty;

/** Production battle, targeting and decision fixtures used by the release test suite. */
public final class ReleaseFixtureChecks {
    private ReleaseFixtureChecks() { }

    /** Checks every fixed map replay, the two seed-zero doors, the reroll and both Venom defaults. */
    public static void run() throws Exception {
        Path dir = Files.createTempDirectory("climb-release-fixtures-");
        try {
            FixedMapChecks.verify(dir.toFile(), true);
            System.out.println("C107 PASS");
            ChampionDoorCheck.verify(dir.toFile(), true);
            CampRerollCheck.main(new String[]{dir.resolve("camp.tsv").toString()});
            DefaultTargetChecks.write(dir.toFile());
            System.out.println("C108 PASS");
            matchedUses();
        } finally {
            List<Path> files;
            try (Stream<Path> entries = Files.list(dir)) { files = entries.toList(); }
            for (Path file : files) Files.delete(file);
            Files.delete(dir);
        }
    }

    private static void matchedUses() throws Exception {
        for (String option : List.of("QUARTERMASTER", "SCRAP_DEALER", "APPRENTICE", "MASTER_SMITH")) {
            String identity = "";
            for (boolean take : List.of(true, false)) {
                Trial trial = new Trial(true, Difficulty.KNIGHT, 0, option, take);
                trial.play();
                String[] branch = trial.branchRow().split("\t", -1);
                if (!trial.forked() || !branch[7].equals("1") || !branch[8].equals("1")
                        || branch[9].isEmpty() || !take && !identity.equals(branch[9])) {
                    throw new AssertionError("Unmatched economic use for " + option);
                }
                identity = branch[9];
            }
        }
    }
}
