/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-05
 * Description: Decodes TDA tracks for playback and WAV export.
 */
package towerdefense.audio;

import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

/** Restores a TDA loop to mono PCM. */
public final class MusicDecoder {
    private MusicDecoder() { }

    /** Decoded mono samples and their playback rate in Hz. */
    public record Pcm(int sampleRate, short[] samples) { }

    /** Decodes one complete TDA file. */
    public static Pcm decode(byte[] tda) throws IOException {
        DataInputStream header = new DataInputStream(new ByteArrayInputStream(tda));
        int magic = header.readInt();
        int rate = header.readInt();
        int count = header.readInt();
        int log = header.readUnsignedByte();
        if (magic != Tda.MAGIC || rate < 8000 || rate > 96000 || count <= 0 || log < 6 || log > 12) {
            throw new IOException("Invalid TDA header");
        }
        int n = 1 << log;
        int frames = Tda.frames(count, n);
        Tda model = new Tda(n, tda);
        Mdct mdct = new Mdct(n);
        double[] sum = new double[(frames + 1) * n];
        double[] block = new double[2 * n];
        double[] coefficients = new double[n];
        int[] q = new int[n];
        int[] scales = new int[model.edges.length - 1];
        boolean[] silent = new boolean[scales.length];
        for (int f = 0; f < frames; f++) {
            model.frame(q, scales, silent);
            for (int b = 0; b < scales.length; b++) {
                double step = Tda.step(scales[b]);
                for (int k = model.edges[b]; k < model.edges[b + 1]; k++) coefficients[k] = q[k] * step;
            }
            mdct.inverse(coefficients, block);
            for (int i = 0; i < block.length; i++) sum[f * n + i] += block[i];
        }
        short[] samples = new short[count];
        for (int i = 0; i < count; i++) {
            samples[i] = (short) Math.clamp(Math.round(sum[n + i] * 32768), -32768, 32767);
        }
        return new Pcm(rate, samples);
    }

    /** Opens the decoded samples as a little-endian PCM stream. */
    public static AudioInputStream open(File tda) throws IOException {
        Pcm pcm = decode(Files.readAllBytes(tda.toPath()));
        byte[] bytes = new byte[2 * pcm.samples.length];
        for (int i = 0; i < pcm.samples.length; i++) {
            bytes[2 * i] = (byte) pcm.samples[i];
            bytes[2 * i + 1] = (byte) (pcm.samples[i] >> 8);
        }
        AudioFormat format = new AudioFormat(pcm.sampleRate, 16, 1, true, false);
        return new AudioInputStream(new ByteArrayInputStream(bytes), format, pcm.samples.length);
    }

    /** Writes the decoded track as a WAV file. */
    public static void main(String[] args) throws IOException {
        if (args.length != 2) throw new IllegalArgumentException("Usage: MusicDecoder <in.tda> <out.wav>");
        try (AudioInputStream stream = open(new File(args[0]))) {
            AudioSystem.write(stream, AudioFileFormat.Type.WAVE, new File(args[1]));
        }
    }
}
