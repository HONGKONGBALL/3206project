/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-05
 * Description: Codes adaptive binary decisions with an LZMA range coder.
 */
package towerdefense.audio;

import java.io.ByteArrayOutputStream;

/** Binary range coding primitives for a continuous payload. */
final class RangeCoder {
    private static final int TOTAL = 1 << 11;
    private static final int TOP = 1 << 24;

    private RangeCoder() { }

    static final class Encoder {
        private final ByteArrayOutputStream output;
        private int range = -1;
        private long low;
        private int cache;
        private int cacheSize = 1;

        Encoder(ByteArrayOutputStream output) { this.output = output; }

        void encodeBit(short[] probs, int index, int bit) {
            int prob = probs[index];
            int bound = (range >>> 11) * prob;
            if (bit == 0) {
                range = bound;
                probs[index] += (short) ((TOTAL - prob) >>> 5);
            } else {
                low += Integer.toUnsignedLong(bound);
                range -= bound;
                probs[index] -= (short) (prob >>> 5);
            }
            normalize();
        }

        void encodeDirect(int value, int bitCount) {
            for (int i = bitCount - 1; i >= 0; i--) {
                range >>>= 1;
                if (((value >>> i) & 1) != 0) low += range;
                normalize();
            }
        }

        private void normalize() {
            if ((range & -TOP) == 0) {
                range <<= 8;
                shiftLow();
            }
        }

        private void shiftLow() {
            int carry = (int) (low >>> 32);
            if ((low & 0xffffffffL) < 0xff000000L || carry != 0) {
                int next = cache;
                do {
                    output.write(next + carry);
                    next = 0xff;
                } while (--cacheSize != 0);
                cache = (int) (low >>> 24) & 255;
            }
            cacheSize++;
            low = (low & 0xffffffL) << 8;
        }

        void finish() {
            for (int i = 0; i < 5; i++) shiftLow();
        }
    }

    static final class Decoder {
        private final byte[] data;
        private int offset;
        private int range = -1;
        private int code;

        Decoder(byte[] data, int offset) {
            this.data = data;
            this.offset = offset;
            for (int i = 0; i < 5; i++) readByte();
        }

        private void readByte() { code = (code << 8) | (data[offset++] & 255); }

        int decodeBit(short[] probs, int index) {
            int prob = probs[index];
            int bound = (range >>> 11) * prob;
            int bit;
            if (Integer.compareUnsigned(code, bound) < 0) {
                range = bound;
                probs[index] += (short) ((TOTAL - prob) >>> 5);
                bit = 0;
            } else {
                code -= bound;
                range -= bound;
                probs[index] -= (short) (prob >>> 5);
                bit = 1;
            }
            normalize();
            return bit;
        }

        int decodeDirect(int bitCount) {
            int value = 0;
            for (int i = 0; i < bitCount; i++) {
                range >>>= 1;
                int bit = Integer.compareUnsigned(code, range) >= 0 ? 1 : 0;
                if (bit != 0) code -= range;
                value = (value << 1) | bit;
                normalize();
            }
            return value;
        }

        private void normalize() {
            if ((range & -TOP) == 0) {
                range <<= 8;
                readByte();
            }
        }
    }
}
