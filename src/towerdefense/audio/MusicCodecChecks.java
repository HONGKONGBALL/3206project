/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-05
 * Description: Verifies the transform and TDA round trip.
 */
package towerdefense.audio;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;

/** Exercises transform accuracy, periodic reconstruction and the file format. */
public final class MusicCodecChecks {
    private MusicCodecChecks() { }

    private static double[] random(Random random, int length) {
        return random.doubles(length, -1, 1).toArray();
    }

    private static void compare(double[] fast, double[] slow) {
        double error = 0;
        double peak = 0;
        for (int i = 0; i < fast.length; i++) {
            error = Math.max(error, Math.abs(fast[i] - slow[i]));
            peak = Math.max(peak, Math.abs(slow[i]));
        }
        assert error <= 1e-9 * (1 + peak) : error;
    }

    private static void transform(Random random, int n) {
        Mdct mdct = new Mdct(n);
        double[] block = random(random, 2 * n);
        double[] fast = new double[n];
        double[] slow = new double[n];
        mdct.forward(block, fast);
        mdct.forwardSlow(block, slow);
        compare(fast, slow);
        double[] coefficients = random(random, n);
        double[] reference = new double[2 * n];
        mdct.inverse(coefficients, block);
        mdct.inverseSlow(coefficients, reference);
        compare(block, reference);

        double[] signal = random(random, 7 * n + 13);
        int frames = Tda.frames(signal.length, n);
        double[] sum = new double[(frames + 1) * n];
        for (int f = 0; f < frames; f++) {
            for (int i = 0; i < block.length; i++) {
                block[i] = signal[Math.floorMod((f - 1) * n + i, signal.length)];
            }
            mdct.forward(block, fast);
            mdct.inverse(fast, block);
            for (int i = 0; i < block.length; i++) sum[f * n + i] += block[i];
        }
        for (int i = 0; i < signal.length; i++) assert Math.abs(signal[i] - sum[n + i]) <= 1e-9;
    }

    private static short[] synthetic(Random random, int rate) {
        double[] signal = new double[3 * rate];
        double peak = 0;
        for (int i = 0; i < signal.length; i++) {
            double t = (double) i / rate;
            double square = 0;
            for (int h = 1; h <= 15; h += 2) square += Math.sin(2 * Math.PI * 220 * h * t) / h;
            signal[i] = 0.48 * square + 0.22 * Math.exp(-20 * (t % 0.25)) * Math.sin(2 * Math.PI * 1000 * t)
                    + Math.sqrt(0.003) * (2 * random.nextDouble() - 1);
            peak = Math.max(peak, Math.abs(signal[i]));
        }
        short[] pcm = new short[signal.length];
        for (int i = 0; i < pcm.length; i++) pcm[i] = (short) Math.round(signal[i] / peak * 32768 * Math.pow(10, -0.15));
        return pcm;
    }

    /** Runs the codec checks with deterministic inputs. */
    public static void run() throws IOException {
        Random random = new Random(3206);
        transform(random, 64);
        transform(random, 256);
        short[] input = synthetic(random, 22050);
        byte[] encoded = MusicEncoder.encode(input, 22050, 18, 128, 84);
        MusicDecoder.Pcm pcm = MusicDecoder.decode(encoded);
        assert pcm.samples().length == input.length && pcm.sampleRate() == 22050;
        assert MusicEncoder.snr(input, pcm.samples()) >= 15;
        try (var tracks = Files.newDirectoryStream(Path.of("assets/music"), "*.tda")) {
            for (Path track : tracks) {
                MusicDecoder.Pcm music = MusicDecoder.decode(Files.readAllBytes(track));
                assert music.samples().length > 0;
            }
        }
        encoded[0] ^= 1;
        try {
            MusicDecoder.decode(encoded);
            assert false : "Accepted corrupt magic";
        } catch (IOException expected) {
            // The decoder rejected the modified header.
        }
    }

    /** Runs the standalone regression suite. */
    public static void main(String[] args) throws IOException {
        run();
        System.out.println("MUSIC CODEC PASS");
    }
}
