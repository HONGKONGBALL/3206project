/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Replays one winning climb with two different persisted leaderboards.
 */
package towerdefense.climb.sim;

import java.io.OutputStream;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.security.DigestOutputStream;
import java.security.MessageDigest;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HexFormat;
import java.util.List;
import java.util.stream.Stream;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.CommandAction;
import towerdefense.climb.run.Difficulty;
import towerdefense.climb.run.RunCommands;
import towerdefense.io.ClimbHighScoreStore;
import towerdefense.io.ClimbScore;
import towerdefense.test.BattleLedger;
import towerdefense.ui.ClimbResultChecks;

/** Verifies that gameplay ends at settlement regardless of live score-table qualification. */
public final class ResultReplayChecks {
    private ResultReplayChecks() { }

    /** Runs the empty and occupied leaderboard fixture with identical winning inputs. */
    public static void run() throws Exception {
        ClimbRun winner = winner();
        Path root = Files.createTempDirectory("climb-result-replay-");
        try {
            Path maps = Files.createDirectories(root.resolve("data/maps/climb"));
            try (Stream<Path> files = Files.list(Path.of("data/maps/climb"))) {
                for (Path file : files.toList()) Files.copy(file, maps.resolve(file.getFileName()));
            }
            Path scores = root.resolve("data/climb-scores.txt");
            String first = replay(winner, root);
            assert !Files.exists(scores);
            ClimbHighScoreStore store = new ClimbHighScoreStore(scores.toFile());
            for (int i = 0; i < 10; i++) {
                store.add(new ClimbScore(winner.getScore() + i + 1, 10, Difficulty.KNIGHT, "Entry " + i));
            }
            FileTime beforeReplay = FileTime.fromMillis(0);
            Files.setLastModifiedTime(scores, beforeReplay);
            byte[] stored = Files.readAllBytes(scores);
            assert !store.qualifies(winner.getScore(), winner.getFloorsCleared());
            String second = replay(winner, root);
            assert first.equals(second) && Arrays.equals(stored, Files.readAllBytes(scores));
            assert Files.getLastModifiedTime(scores).equals(beforeReplay);
        } finally {
            try (Stream<Path> files = Files.walk(root)) {
                for (Path file : files.sorted(Comparator.reverseOrder()).toList()) Files.delete(file);
            }
        }
        System.out.println("C105 PASS");
    }

    private static ClimbRun winner() throws Exception {
        for (int seed = 0; seed < 200; seed++) {
            Trial trial = new Trial(true, Difficulty.KNIGHT, seed, "", false);
            trial.play();
            if (trial.won()) return trial.completedRun();
        }
        throw new AssertionError("The main Knight cohort needs a winning replay.");
    }

    private static String replay(ClimbRun winner, Path root) throws Exception {
        MessageDigest hash = MessageDigest.getInstance("SHA-256");
        try (PrintWriter ledger = new PrintWriter(new DigestOutputStream(OutputStream.nullOutputStream(), hash),
                false, StandardCharsets.UTF_8)) {
            ClimbRun copy = RunCommands.replay(root.toFile(), winner.getSeed(), winner.getCommands().getHistory(),
                    winner.getCommands().getTick(), (run, action) -> {
                        ledger.println(action.getTick() + "/" + action.getSequence() + " " + action.getAction()
                                + " " + action.getArguments());
                        if (action.getAction() == CommandAction.DOOR) new BattleLedger(run.getWorld(), ledger);
                    });
            ClimbResultChecks.replayed(copy, root);
            assert copy.isVictory() && copy.getScore() == winner.getScore();
            ledger.println(List.of(copy.getBattleScore(), copy.getFloorsCleared(), copy.getShards(),
                    copy.getLives(), copy.getScore()));
        }
        return HexFormat.of().formatHex(hash.digest());
    }
}
