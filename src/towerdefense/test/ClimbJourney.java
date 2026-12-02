/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Runs the fixed-step shipping-interface progression check.
 */
package towerdefense.test;

import towerdefense.ui.JourneyScreens;

/** Command-line entry point for the complete climb through the production screens. */
public final class ClimbJourney {
    private ClimbJourney() { }

    /** Checks progression, the qualifying name and score persistence after restart. */
    public static void main(String[] args) throws Exception {
        if (args.length != 0) throw new IllegalArgumentException("Usage: ClimbJourney");
        System.setProperty("java.awt.headless", "true");
        JourneyScreens.run();
    }
}
