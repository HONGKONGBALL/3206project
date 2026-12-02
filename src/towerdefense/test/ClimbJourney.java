/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Runs the shipping-interface journey with separate packaged and writable files.
 */
package towerdefense.test;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Stream;
import towerdefense.audio.MusicPlayer;
import towerdefense.ui.JourneyScreens;

/** Runs the complete browser-mode climb in an isolated working directory. */
public final class ClimbJourney {
    private ClimbJourney() { }

    /** Starts a child JVM so relative paths use the same working-directory policy as the shipped game. */
    public static void main(String[] args) throws Exception {
        if (args.length == 2 && args[0].equals("--browser-fixture")) {
            desktopAndMuteChecks(new File(args[1]));
            JourneyScreens.run(new File(args[1]));
            return;
        }
        if (args.length != 0) throw new IllegalArgumentException("Usage: ClimbJourney");
        Path temp = Files.createTempDirectory("climb-browser-");
        try {
            Path app = temp.resolve("app");
            Path files = temp.resolve("files");
            copy(Path.of("assets"), app.resolve("assets"));
            copy(Path.of("data/maps"), app.resolve("data/maps"));
            copy(Path.of("data/waves"), app.resolve("data/waves"));
            // The independent reference player reads its own map grids from the working directory.
            copy(Path.of("data/maps/climb"), files.resolve("data/maps/climb"));
            Map<Path, FileTime> packaged = snapshot(app);
            runChild(app, files);
            if (!packaged.equals(snapshot(app))) throw new AssertionError("A game write reached the resource root.");
            System.out.println("CLIMB JOURNEY PASSED");
        } finally {
            try (Stream<Path> tree = Files.walk(temp)) {
                for (Path path : tree.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
            }
        }
    }

    private static void runChild(Path app, Path files) throws Exception {
        Path classes = Path.of(ClimbJourney.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        String java = Path.of(System.getProperty("java.home"), "bin", "java").toString();
        Process child = new ProcessBuilder(java, "-ea", "-Djava.awt.headless=true", "-cp", classes.toString(),
                ClimbJourney.class.getName(), "--browser-fixture", app.toString()).directory(files.toFile()).inheritIO().start();
        if (child.waitFor() != 0) throw new AssertionError("Browser journey failed.");
    }

    private static void desktopAndMuteChecks(File root) throws Exception {
        Path state = Path.of("music-state.txt");
        MusicPlayer desktop = MusicPlayer.forLaunch(null);
        desktop.play("battle");
        desktop.setMuted(true);
        desktop.close();
        assert !Files.exists(state);
        Files.writeString(state, "camp false\n");
        MusicPlayer browser = MusicPlayer.forLaunch(root);
        assert Files.readString(state).equals("battle false\n") : "Launch must replace the previous result cue";
        FileTime marker = FileTime.fromMillis(1_000_000_000L);
        Files.setLastModifiedTime(state, marker);
        browser.play("battle");
        assert Files.getLastModifiedTime(state).equals(marker) : "Title repeated the launch publication";
        browser.setMuted(true);
        assert Files.readString(state).equals("battle true\n");
        browser.setMuted(false);
        assert Files.readString(state).equals("battle false\n");
        browser.close();
        Files.delete(state);
    }

    private static void copy(Path source, Path target) throws Exception {
        try (Stream<Path> tree = Files.walk(source)) {
            for (Path file : tree.toList()) {
                Path dest = target.resolve(source.relativize(file));
                if (Files.isDirectory(file)) Files.createDirectories(dest);
                else Files.copy(file, dest);
            }
        }
    }

    private static Map<Path, FileTime> snapshot(Path directory) throws Exception {
        Map<Path, FileTime> entries = new HashMap<>();
        try (Stream<Path> tree = Files.walk(directory)) {
            for (Path path : tree.toList()) entries.put(path, Files.getLastModifiedTime(path));
        }
        return entries;
    }
}
