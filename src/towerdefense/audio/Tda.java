/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-05
 * Description: Shares the TDA band layout and entropy model.
 */
package towerdefense.audio;

import java.io.ByteArrayOutputStream;
import java.util.Arrays;

/** One track's band layout, predictors and adaptive probabilities. */
final class Tda {
    static final int MAGIC = 0x54444131;
    static final int HEADER_BYTES = 13;
    final int[] edges;
    private final int[] predictor, previousMagnitude;
    private final boolean[] previousZero;
    private final short[] zero;
    private final short[] deltaFlags = probabilities(2);
    private final short[] scalePrefix = probabilities(16);
    private final short[] magnitudePrefix = probabilities(16);
    private final short[] ladder = probabilities(108 * 15);
    private final RangeCoder.Encoder writer;
    private final RangeCoder.Decoder reader;

    Tda(int n, ByteArrayOutputStream output) {
        this(n, new RangeCoder.Encoder(output), null);
    }

    Tda(int n, byte[] data) {
        this(n, null, new RangeCoder.Decoder(data, HEADER_BYTES));
    }

    private Tda(int n, RangeCoder.Encoder writer, RangeCoder.Decoder reader) {
        this.writer = writer;
        this.reader = reader;
        int[] starts = new int[n / 4 + 2];
        int bands = 0;
        for (int e = 0; e < n; e += Math.max(4, e / 8)) starts[bands++] = e;
        starts[bands] = n;
        edges = Arrays.copyOf(starts, bands + 1);
        predictor = new int[bands];
        previousZero = new boolean[bands];
        Arrays.fill(previousZero, true);
        previousMagnitude = new int[n];
        zero = probabilities(2 * bands);
    }

    private static short[] probabilities(int count) {
        short[] probs = new short[count];
        Arrays.fill(probs, (short) 1024);
        return probs;
    }

    static int frames(int samples, int n) { return (samples - 1) / n + 2; }

    static double step(int scale) { return Math.pow(2, scale / 4.0); }

    private int bit(short[] probs, int index, boolean value) {
        if (reader != null) return reader.decodeBit(probs, index);
        int symbol = value ? 1 : 0;
        writer.encodeBit(probs, index, symbol);
        return symbol;
    }

    private int direct(int value, int bits) {
        if (reader != null) return reader.decodeDirect(bits);
        writer.encodeDirect(value, bits);
        return value;
    }

    private int golomb(int value, short[] prefix) {
        int length = 31 - Integer.numberOfLeadingZeros(value + 1);
        int i = 0;
        while (bit(prefix, Math.min(i, 15), i < length) != 0) i++;
        int leading = 1 << i;
        return leading - 1 + direct((value + 1) & (leading - 1), i);
    }

    private int scale(int band, int value) {
        int delta = value - predictor[band];
        if (bit(deltaFlags, 0, delta == 0) == 0) {
            int sign = bit(deltaFlags, 1, delta < 0);
            int magnitude = 1 + golomb(Math.abs(delta) - 1, scalePrefix);
            predictor[band] += sign == 1 ? -magnitude : magnitude;
        }
        return predictor[band];
    }

    // Both directions traverse identical symbols. Only the bit primitives select I/O.
    void frame(int[] q, int[] scales, boolean[] silent) {
        int m1 = 0;
        int m2 = 0;
        for (int b = 0; b < predictor.length; b++) {
            int flagContext = 2 * b + (previousZero[b] ? 1 : 0);
            previousZero[b] = bit(zero, flagContext, silent[b]) != 0;
            if (previousZero[b]) {
                Arrays.fill(q, edges[b], edges[b + 1], 0);
                Arrays.fill(previousMagnitude, edges[b], edges[b + 1], 0);
                // Even a short final band advances both intra-frame histories bin by bin.
                for (int k = edges[b]; k < edges[b + 1]; k++) {
                    m2 = m1;
                    m1 = 0;
                }
                continue;
            }
            scales[b] = scale(b, scales[b]);
            int group = Math.min(3, 4 * b / predictor.length);
            for (int k = edges[b]; k < edges[b + 1]; k++) {
                int ctx = ((Math.min(2, m1) * 3 + Math.min(2, m2)) * 3
                        + Math.min(2, previousMagnitude[k])) * 4 + group;
                int input = Math.abs(q[k]);
                int m = 0;
                while (m < 15 && bit(ladder, ctx * 15 + m, input > m) != 0) m++;
                if (m == 15) m += golomb(input - 15, magnitudePrefix);
                if (m > 0 && direct(q[k] < 0 ? 1 : 0, 1) == 1) q[k] = -m;
                else q[k] = m;
                previousMagnitude[k] = m;
                m2 = m1;
                m1 = m;
            }
        }
    }

    void finish() { writer.finish(); }
}
