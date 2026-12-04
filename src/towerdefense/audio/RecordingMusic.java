/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Records desktop loop operations during headless battle and result checks.
 */
package towerdefense.audio;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import javax.swing.SwingUtilities;
import towerdefense.core.GameConfig;

/** Test audio output shared by the screen transition checks. */
public final class RecordingMusic {
    private final Set<String> started = new HashSet<>();
    private final List<String> events = new ArrayList<>();
    private final MusicPlayer player = new MusicPlayer(new File(GameConfig.MUSIC_DIR), this::open);

    /** Returns the desktop player connected to this recorder. */
    public MusicPlayer player() { return player; }

    private MusicPlayer.Loop open(File file) {
        String track = file.getName().replace(".tda", "");
        return new MusicPlayer.Loop() {
            public void start() { started.add(track); record("start", track); }
            public void stop() { started.remove(track); record("stop", track); }
            public void close() { started.remove(track); record("close", track); }
        };
    }

    private void record(String action, String track) {
        events.add(Thread.currentThread().getName() + " " + action + " " + track + " " + started);
        assert SwingUtilities.isEventDispatchThread() && started.size() <= 1 : events;
    }

    /** Checks actual playback after a screen or mute transition. */
    public void expect(String... tracks) {
        assert started.equals(Set.of(tracks)) : events;
    }

    /** Checks the track and mute flag published for the page after each transition. */
    public static void checkPageBridge() throws IOException {
        Path state = Files.createTempFile("music-state", ".txt");
        try {
            MusicPlayer bridge = new MusicPlayer(new File(GameConfig.MUSIC_DIR), file -> {
                throw new AssertionError("Page bridge opened " + file);
            }, state);
            bridge.play("battle");
            expectState(state, "battle", false);
            bridge.play("camp");
            expectState(state, "camp", false);
            bridge.play("greenwood");
            expectState(state, "greenwood", false);
            bridge.setMuted(true);
            expectState(state, "greenwood", true);
            bridge.play("boss");
            expectState(state, "boss", true);
            bridge.setMuted(false);
            expectState(state, "boss", false);
            bridge.play("camp");
            expectState(state, "camp", false);
            bridge.play("battle");
            expectState(state, "battle", false);
            bridge.close();
        } finally {
            Files.delete(state);
        }
    }

    private static void expectState(Path state, String track, boolean muted) throws IOException {
        String line = Files.readString(state);
        assert line.equals(track + " " + muted + "\n") : line;
    }
}
