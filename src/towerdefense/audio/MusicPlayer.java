/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Loads and loops the game's background music.
 */
package towerdefense.audio;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import towerdefense.core.GameConfig;

/** Plays one looping track at a time and caches loaded clips. */
public final class MusicPlayer {
    private static final AtomicInteger REAL_LOOPS_STARTED = new AtomicInteger();
    private static final Set<String> CLIMB_TRACKS = Set.of("greenwood", "frostpass", "cinder", "boss", "camp");
    private final File directory;
    private final Loader loader;
    private final Path stateFile;
    private final Map<String, Loop> clips = new HashMap<>();
    private String currentTrack;
    private String wantedTrack;
    private boolean muted;
    private String problem;

    /** Stores the directory containing the WAV tracks. */
    public MusicPlayer(File directory) {
        this(directory, MusicPlayer::openClip);
    }

    MusicPlayer(File directory, Loader loader) {
        this(directory, loader, null);
    }

    MusicPlayer(File directory, Loader loader, Path stateFile) {
        this.stateFile = stateFile;
        this.directory = directory;
        this.loader = loader;
    }

    /** Creates a desktop player for checks and tools that must not make sound. */
    public static MusicPlayer silent(File directory) {
        return new MusicPlayer(directory, file -> new Loop() {
            public void start() { }
            public void stop() { }
            public void close() { }
        });
    }

    /** Lets check suites assert they never played sound. */
    public static int realLoopsStarted() { return REAL_LOOPS_STARTED.get(); }

    /** Selects desktop audio or the CheerpJ page according to the game's launch arguments. */
    public static MusicPlayer forLaunch(File resourceRoot) {
        File directory = new File(resourceRoot, GameConfig.MUSIC_DIR);
        if (resourceRoot == null) return new MusicPlayer(directory);
        MusicPlayer browser = new MusicPlayer(directory, MusicPlayer::openClip, Path.of("music-state.txt"));
        browser.play(GameConfig.BATTLE_TRACK);
        return browser;
    }

    private void publishState() {
        try {
            Files.writeString(stateFile, wantedTrack + " " + muted + "\n");
            problem = null;
        } catch (IOException e) {
            problem = "Music unavailable: " + e.getMessage();
        }
    }

    /** Selects a track and starts its loop when music is enabled. */
    public void play(String track) {
        if (track.equals(wantedTrack) && (stateFile == null || problem == null)) {
            return;
        }
        wantedTrack = track;
        if (stateFile != null) {
            publishState();
            return;
        }
        if (CLIMB_TRACKS.contains(track) && !file(track).isFile()) track = GameConfig.BATTLE_TRACK;
        if (track.equals(currentTrack)) return;
        if (currentTrack != null) clips.get(currentTrack).stop();
        currentTrack = null;
        File source = file(track);
        if (!source.isFile()) {
            problem = "Music unavailable: " + source.getName() + " is missing.";
            return;
        }
        try {
            if (!clips.containsKey(track)) clips.put(track, loader.open(source));
            currentTrack = track;
            problem = null;
            if (!muted) clips.get(track).start();
        } catch (UnsupportedAudioFileException | IOException | LineUnavailableException | IllegalArgumentException e) {
            problem = "Music unavailable: " + e.getMessage();
        }
    }

    private File file(String track) { return new File(directory, track + ".wav"); }

    private static Loop openClip(File file) throws IOException, UnsupportedAudioFileException, LineUnavailableException {
        try (AudioInputStream stream = AudioSystem.getAudioInputStream(file)) {
            Clip clip = AudioSystem.getClip();
            clip.open(stream);
            if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
                gain.setValue(Math.max(gain.getMinimum(), Math.min(GameConfig.MUSIC_GAIN_DB, gain.getMaximum())));
            }
            return new Loop() {
                public void start() {
                    clip.setFramePosition(0);
                    clip.loop(Clip.LOOP_CONTINUOUSLY);
                    REAL_LOOPS_STARTED.incrementAndGet();
                }
                public void stop() { clip.stop(); }
                public void close() { clip.close(); }
            };
        }
    }

    interface Loader {
        Loop open(File file) throws IOException, UnsupportedAudioFileException, LineUnavailableException;
    }

    interface Loop {
        void start();
        void stop();
        void close();
    }

    /** Returns the destination cue, including when its playback uses the fallback file. */
    public String getWantedTrack() { return wantedTrack; }

    /** Stops music on mute and restarts the current track on unmute. */
    public void setMuted(boolean muted) {
        if (this.muted == muted) {
            return;
        }
        this.muted = muted;
        if (stateFile != null && wantedTrack != null) publishState();
        if (currentTrack != null) {
            Loop clip = clips.get(currentTrack);
            if (muted) {
                clip.stop();
            } else {
                clip.start();
            }
        }
    }

    /** Returns whether music is muted. */
    public boolean isMuted() {
        return muted;
    }

    /** Returns the loading problem, or null when music is available. */
    public String getProblem() {
        return problem;
    }

    /** Stops and closes every loaded clip. */
    public void close() {
        for (Loop clip : clips.values()) {
            clip.stop();
            clip.close();
        }
        clips.clear();
        wantedTrack = null;
        currentTrack = null;
    }
}
