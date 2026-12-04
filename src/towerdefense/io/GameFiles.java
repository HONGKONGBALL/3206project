/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-04
 * Description: Serves the game's art and maps from one in-memory bundle when the browser build supplies it.
 */
package towerdefense.io;

import java.awt.image.BufferedImage;
import java.awt.image.DataBufferByte;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;
import javax.imageio.ImageIO;

/**
 * Resolves resource files either from disk or, in the browser build, from a zip the page has already
 * downloaded in one request. Reading a file from the network costs CheerpJ a round trip per chunk, so
 * the bundle turns hundreds of start-up requests into none. Paths under the bundle keep their names:
 * {@code new File(bundle, "assets/arrow.png")} reads the zip entry {@code assets/arrow.png}.
 * The page may also supply {@code <bundle>.pixels}: the bundle's PNGs already decoded by the browser
 * (see web/unpack.js) into the same image types and rasters ImageIO produces, which spares the game
 * its slowest start-up work under WebAssembly.
 */
public final class GameFiles {
    private static final int PIXELS_MAGIC = 0x50495831; // "PIX1"
    private static final Map<String, Decoded> DECODED = new HashMap<>();
    private static ZipFile bundle;
    private static String bundlePrefix;
    private static File pixelFile;

    /** Where one pre-decoded image sits in the pixels file. */
    private record Decoded(int type, int width, int height, long offset) { }

    private GameFiles() { }

    /**
     * Opens a {@code .zip} resource root (only its directory is read now; entries on demand) and
     * returns the root unchanged, so callers keep building paths under it. A directory root or
     * {@code null} is returned as is.
     */
    public static File mount(File root) throws IOException {
        if (root == null || !root.getName().endsWith(".zip") || !root.isFile()) return root;
        bundle = new ZipFile(root);
        bundlePrefix = root.getPath() + File.separator;
        File pixels = new File(root.getPath() + ".pixels");
        if (pixels.isFile()) indexPixels(root, pixels);
        return root;
    }

    private static void indexPixels(File root, File pixels) throws IOException {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(new FileInputStream(pixels)))) {
            if (in.readInt() != PIXELS_MAGIC) throw new IOException("Unknown pixels file " + pixels);
            int count = in.readInt();
            long offset = 8;
            for (int i = 0; i < count; i++) {
                byte[] name = new byte[in.readUnsignedShort()];
                in.readFully(name);
                int type = in.readUnsignedByte();
                int width = in.readInt();
                int height = in.readInt();
                if (type != BufferedImage.TYPE_4BYTE_ABGR && type != BufferedImage.TYPE_3BYTE_BGR) {
                    throw new IOException("Unsupported image type " + type + " in " + pixels);
                }
                offset += 2 + name.length + 9;
                String path = new File(root, new String(name, StandardCharsets.UTF_8)).getPath();
                DECODED.put(path, new Decoded(type, width, height, offset));
                long length = (long) width * height * (type == BufferedImage.TYPE_4BYTE_ABGR ? 4 : 3);
                in.skipNBytes(length);
                offset += length;
            }
        }
        pixelFile = pixels;
    }

    /**
     * Reads an image as {@link ImageIO#read(InputStream)} would, using the browser's pre-decoded
     * pixels when present. Returns null when the file is not a readable image.
     */
    public static BufferedImage readImage(File file) throws IOException {
        Decoded decoded = DECODED.get(file.getPath());
        if (decoded == null) {
            try (InputStream input = open(file)) {
                return ImageIO.read(input);
            }
        }
        BufferedImage image = new BufferedImage(decoded.width(), decoded.height(), decoded.type());
        byte[] raster = ((DataBufferByte) image.getRaster().getDataBuffer()).getData();
        try (RandomAccessFile pixels = new RandomAccessFile(pixelFile, "r")) {
            pixels.seek(decoded.offset());
            pixels.readFully(raster);
        }
        return image;
    }

    private static ZipEntry entry(File file) {
        String path = file.getPath();
        if (bundle == null || !path.startsWith(bundlePrefix)) return null;
        ZipEntry entry = bundle.getEntry(path.substring(bundlePrefix.length()).replace(File.separatorChar, '/'));
        return entry == null || entry.isDirectory() ? null : entry;
    }

    /** Returns whether the file is in the mounted bundle or on disk. */
    public static boolean exists(File file) {
        return entry(file) != null || file.exists();
    }

    /** Opens the file from the mounted bundle, or from disk when it is not bundled. */
    public static InputStream open(File file) throws IOException {
        ZipEntry entry = entry(file);
        return entry != null ? bundle.getInputStream(entry) : new FileInputStream(file);
    }
}
