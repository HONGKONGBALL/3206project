/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Verifies music selection and loop continuity independently of audio hardware.
 */
package towerdefense.audio;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Exercises the playback transitions with a counting audio output. */
public final class ClimbMusicChecks {
    private ClimbMusicChecks() { }

    /** Checks destination selection, file fallback, muting and repeated camp visits. */
    public static void run() throws Exception {
        Path directory = Files.createTempDirectory("climb-audio-");
        List<String> events = new ArrayList<>();
        MusicPlayer player = new MusicPlayer(directory.toFile(), file -> new MusicPlayer.Loop() {
            public void start() { events.add("start " + file.getName()); }
            public void stop() { events.add("stop " + file.getName()); }
            public void close() { events.add("close " + file.getName()); }
        });
        try {
            player.play("cinder");
            assert player.getProblem().contains("battle.wav") && events.isEmpty();
            Files.createFile(directory.resolve("battle.wav"));
            for (String cue : List.of("greenwood", "frostpass", "cinder", "boss", "camp")) {
                player.play(cue);
                assert player.getWantedTrack().equals(cue) && player.getProblem() == null;
            }
            assert events.equals(List.of("start battle.wav"));
            player.play("unknown");
            assert player.getProblem().contains("unknown.wav");
            assert events.equals(List.of("start battle.wav", "stop battle.wav"));
            checkCamp(directory, events, player);
        } finally {
            player.close();
            Files.deleteIfExists(directory.resolve("camp.wav"));
            Files.deleteIfExists(directory.resolve("battle.wav"));
            Files.delete(directory);
        }
    }

    private static void checkCamp(Path directory, List<String> events, MusicPlayer player) throws Exception {
        Files.createFile(directory.resolve("camp.wav"));
        events.clear();
        player.play("camp");
        player.play("camp");
        player.play("camp");
        assert events.equals(List.of("start camp.wav"));
        player.setMuted(true);
        player.setMuted(false);
        player.play("boss");
        player.play("camp");
        assert events.equals(List.of("start camp.wav", "stop camp.wav", "start camp.wav",
                "stop camp.wav", "start battle.wav", "stop battle.wav", "start camp.wav"));
    }
}
