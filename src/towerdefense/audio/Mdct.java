/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-05
 * Description: Computes sine-windowed MDCT analysis and synthesis.
 */
package towerdefense.audio;

/** Folds a windowed block onto a DCT-IV, which is its own inverse. */
final class Mdct {
    private final int n;
    private final double[] window, weight, real, imag, cosine, sine, fftCos, fftSin, folded;
    private final int[] index, reverse;

    Mdct(int n) {
        this.n = n;
        int half = n / 2;
        window = new double[2 * n];
        weight = new double[2 * n];
        index = new int[2 * n];
        folded = new double[n];
        reverse = new int[half];
        real = new double[half];
        imag = new double[half];
        cosine = new double[half];
        sine = new double[half];
        fftCos = new double[half];
        fftSin = new double[half];
        for (int i = 0; i < 2 * n; i++) {
            window[i] = Math.sin(Math.PI * (i + 0.5) / (2 * n));
            int t = i + half;
            index[i] = t < n ? t : t < 2 * n ? 2 * n - 1 - t : t - 2 * n;
            weight[i] = t < n ? window[i] : -window[i];
        }
        for (int i = 0; i < half; i++) {
            double angle = Math.PI * (i + 0.125) / n;
            cosine[i] = Math.cos(angle);
            sine[i] = Math.sin(angle);
            fftCos[i] = Math.cos(2 * Math.PI * i / half);
            fftSin[i] = Math.sin(2 * Math.PI * i / half);
            reverse[i] = Integer.reverse(i) >>> (32 - Integer.numberOfTrailingZeros(half));
        }
    }

    void forward(double[] samples, double[] coefficients) {
        java.util.Arrays.fill(folded, 0);
        for (int i = 0; i < 2 * n; i++) folded[index[i]] += samples[i] * weight[i];
        dct(folded, coefficients);
    }

    void inverse(double[] coefficients, double[] samples) {
        dct(coefficients, folded);
        for (int i = 0; i < 2 * n; i++) samples[i] = folded[index[i]] * weight[i];
    }

    private void dct(double[] input, double[] output) {
        int half = n / 2;
        // Pair even samples with reversed odd samples, then pre-rotate in FFT order.
        for (int i = 0; i < half; i++) {
            double a = input[2 * i];
            double b = input[n - 1 - 2 * i];
            real[reverse[i]] = a * cosine[i] + b * sine[i];
            imag[reverse[i]] = a * sine[i] - b * cosine[i];
        }
        for (int size = 2; size <= half; size *= 2) {
            for (int base = 0; base < half; base += size) {
                for (int j = 0; j < size / 2; j++) {
                    int a = base + j;
                    int b = a + size / 2;
                    int t = j * (half / size);
                    double r = real[b] * fftCos[t] - imag[b] * fftSin[t];
                    double v = real[b] * fftSin[t] + imag[b] * fftCos[t];
                    real[b] = real[a] - r;
                    imag[b] = imag[a] - v;
                    real[a] += r;
                    imag[a] += v;
                }
            }
        }
        double scale = Math.sqrt(2.0 / n);
        for (int i = 0; i < half; i++) {
            output[2 * i] = scale * (real[i] * cosine[i] - imag[i] * sine[i]);
            output[n - 1 - 2 * i] = scale * (real[i] * sine[i] + imag[i] * cosine[i]);
        }
    }

    private double basis(int i, int k) {
        return Math.sqrt(2.0 / n) * window[i]
                * Math.cos(Math.PI / n * (i + 0.5 + n / 2) * (k + 0.5));
    }

    void forwardSlow(double[] samples, double[] coefficients) {
        for (int k = 0; k < n; k++) {
            double sum = 0;
            for (int i = 0; i < 2 * n; i++) sum += samples[i] * basis(i, k);
            coefficients[k] = sum;
        }
    }

    void inverseSlow(double[] coefficients, double[] samples) {
        for (int i = 0; i < 2 * n; i++) {
            double sum = 0;
            for (int k = 0; k < n; k++) sum += coefficients[k] * basis(i, k);
            samples[i] = sum;
        }
    }
}
