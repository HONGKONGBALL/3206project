/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-05
 * Description: Encodes mono music into TDA tracks.
 */
package towerdefense.audio;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;

/** Converts PCM music to a periodic, perceptually quantised MDCT stream. */
public final class MusicEncoder {
    private static final double LOWER_MASK = Math.pow(10, -1.2);
    private static final double UPPER_MASK = Math.pow(10, -2);

    private MusicEncoder() { }

    /** Encodes mono PCM at the requested noise target and floor. */
    public static byte[] encode(short[] pcm, int sampleRate, double snrDb, int frame, double floorDb)
            throws IOException {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        DataOutputStream header = new DataOutputStream(bytes);
        header.writeInt(Tda.MAGIC);
        header.writeInt(sampleRate);
        header.writeInt(pcm.length);
        header.writeByte(Integer.numberOfTrailingZeros(frame));
        Mdct mdct = new Mdct(frame);
        Tda model = new Tda(frame, bytes);
        int[] edges = model.edges;
        int bands = edges.length - 1;
        double[] energy = new double[bands + 2];
        int[] scales = new int[bands];
        boolean[] silent = new boolean[bands];
        int[] q = new int[frame];
        double[] block = new double[2 * frame];
        double[] coefficients = new double[frame];
        double target = Math.pow(10, -snrDb / 10);
        double floor = Math.pow(10, -floorDb / 10);
        for (int f = 0; f < Tda.frames(pcm.length, frame); f++) {
            for (int i = 0; i < block.length; i++) {
                block[i] = pcm[Math.floorMod((f - 1) * frame + i, pcm.length)] / 32768.0;
            }
            mdct.forward(block, coefficients);
            for (int b = 0; b < bands; b++) {
                double sum = 0;
                for (int k = edges[b]; k < edges[b + 1]; k++) sum += coefficients[k] * coefficients[k];
                energy[b + 1] = sum / (edges[b + 1] - edges[b]);
            }
            for (int b = 0; b < bands; b++) {
                double masker = Math.max(energy[b + 1], Math.max(LOWER_MASK * energy[b], UPPER_MASK * energy[b + 2]));
                double delta = Math.sqrt(12 * Math.max(masker * target, floor));
                scales[b] = Math.clamp(Math.round(4 * Math.log(delta) / Math.log(2)), -160, 40);
                double step = Tda.step(scales[b]);
                silent[b] = true;
                for (int k = edges[b]; k < edges[b + 1]; k++) {
                    int magnitude = (int) Math.floor(Math.abs(coefficients[k]) / step + 0.4);
                    q[k] = coefficients[k] < 0 ? -magnitude : magnitude;
                    if (magnitude != 0) silent[b] = false;
                }
            }
            model.frame(q, scales, silent);
        }
        model.finish();
        return bytes.toByteArray();
    }

    static double snr(short[] input, short[] output) {
        double power = 0;
        double error = 0;
        for (int i = 0; i < input.length; i++) {
            double diff = input[i] - output[i];
            power += (double) input[i] * input[i];
            error += diff * diff;
        }
        return 10 * Math.log10(power / error);
    }

    /** Encodes a WAV and reports whole-track round-trip quality. */
    public static void main(String[] args) throws IOException, UnsupportedAudioFileException {
        if (args.length < 2 || args.length % 2 != 0) {
            throw new IllegalArgumentException("Usage: MusicEncoder <in.wav> <out.tda> [--snr dB] [--frame n] [--floor dB]");
        }
        int frame = 128;
        double target = 18;
        double floor = 84;
        for (int i = 2; i < args.length; i += 2) {
            switch (args[i]) {
                case "--snr" -> target = Double.parseDouble(args[i + 1]);
                case "--floor" -> floor = Double.parseDouble(args[i + 1]);
                case "--frame" -> frame = Integer.parseInt(args[i + 1]);
                default -> throw new IllegalArgumentException("Unknown option " + args[i]);
            }
        }
        if (!Double.isFinite(target) || !Double.isFinite(floor) || frame < 64
                || frame > 4096 || Integer.bitCount(frame) != 1) {
            throw new IllegalArgumentException("Expected finite dB values and a power-of-two frame from 64 to 4096");
        }
        int rate;
        short[] input;
        try (AudioInputStream wav = AudioSystem.getAudioInputStream(new File(args[0]))) {
            float sourceRate = wav.getFormat().getSampleRate();
            rate = Math.round(sourceRate);
            AudioFormat format = new AudioFormat(sourceRate, 16, 1, true, false);
            try (AudioInputStream mono = AudioSystem.getAudioInputStream(format, wav)) {
                byte[] data = mono.readAllBytes();
                input = new short[data.length / 2];
                for (int i = 0; i < input.length; i++) {
                    input[i] = (short) ((data[2 * i] & 255) | (data[2 * i + 1] << 8));
                }
            }
        }
        if (rate < 8000 || rate > 96000 || input.length == 0) {
            throw new IllegalArgumentException("Expected a nonempty WAV at 8000 to 96000 Hz");
        }
        long start = System.nanoTime();
        byte[] encoded = encode(input, rate, target, frame, floor);
        long encodedAt = System.nanoTime();
        short[] decoded = MusicDecoder.decode(encoded).samples();
        long decodedAt = System.nanoTime();
        Files.write(Path.of(args[1]), encoded);
        System.out.printf(Locale.ROOT, "%d samples, %d Hz, %d bytes, %.3f kbit/s, %.3f dB SNR, %.3f s encode, %.3f s decode%n",
                input.length, rate, encoded.length, encoded.length * 0.008 * rate / input.length, snr(input, decoded),
                (encodedAt - start) / 1e9, (decodedAt - encodedAt) / 1e9);
    }
}
