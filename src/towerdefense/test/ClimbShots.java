/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Runs the reproducible Tower Climb screenshot gallery.
 */
package towerdefense.test;

import java.io.File;
import towerdefense.ui.ClimbShotGallery;

/** Command-line entry point for the off-screen Swing gallery. */
public final class ClimbShots {
    private ClimbShots() { }

    /** Writes the gallery's double-resolution PNGs into the supplied directory. */
    public static void main(String[] args) throws Exception {
        if (args.length != 1) throw new IllegalArgumentException("Usage: ClimbShots <outputDir>");
        System.setProperty("java.awt.headless", "true");
        ClimbShotGallery.write(new File(args[0]));
    }
}
