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
import java.util.HashMap;
import java.util.Map;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import towerdefense.core.GameConfig;

/** Plays one looping track at a time and caches loaded clips. */
public final class MusicPlayer {
    private final File directory;
    private final Map<String, Clip> clips = new HashMap<>();
    private String currentTrack;
    private String wantedTrack;
    private boolean muted;
    private String problem;

    /** Stores the directory containing the WAV tracks. */
    public MusicPlayer(File directory) {
        this.directory = directory;
    }

    /** Selects a track and starts its loop when music is enabled. */
    public void play(String track) {
        if (track.equals(wantedTrack)) {
            return;
        }
        wantedTrack = track;
        if (!new File(directory, track + ".wav").isFile()) track = GameConfig.BATTLE_TRACK;
        if (track.equals(currentTrack)) return;
        if (currentTrack != null) {
            clips.get(currentTrack).stop();
            currentTrack = null;
        }
        if (!clips.containsKey(track)) {
            File file = new File(directory, track + ".wav");
            try (AudioInputStream stream = AudioSystem.getAudioInputStream(file)) {
                Clip clip = AudioSystem.getClip();
                clip.open(stream);
                clips.put(track, clip);
            } catch (UnsupportedAudioFileException | IOException | LineUnavailableException | IllegalArgumentException e) {
                problem = "Music unavailable: " + e.getMessage();
                return;
            }
        }
        Clip clip = clips.get(track);
        if (clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
            gain.setValue(Math.max(gain.getMinimum(), Math.min(GameConfig.MUSIC_GAIN_DB, gain.getMaximum())));
        }
        currentTrack = track;
        problem = null;
        if (!muted) {
            startLoop(clip);
        }
    }

    private void startLoop(Clip clip) {
        clip.setFramePosition(0);
        clip.loop(Clip.LOOP_CONTINUOUSLY);
    }

    /** Stops music on mute and restarts the current track on unmute. */
    public void setMuted(boolean muted) {
        if (this.muted == muted) {
            return;
        }
        this.muted = muted;
        if (currentTrack != null) {
            Clip clip = clips.get(currentTrack);
            if (muted) {
                clip.stop();
            } else {
                startLoop(clip);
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
        for (Clip clip : clips.values()) {
            clip.stop();
            clip.close();
        }
        clips.clear();
        wantedTrack = null;
        currentTrack = null;
    }
}
