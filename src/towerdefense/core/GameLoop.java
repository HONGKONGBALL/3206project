/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Converts elapsed time into fixed simulation steps on the game thread.
 */
package towerdefense.core;

/** Runs the simulation clock and requests a frame after each group of updates. */
public final class GameLoop implements Runnable {
    private static final double NANOSECONDS_PER_SECOND = 1_000_000_000.0;
    private final World world;
    private final Runnable frameCallback;
    private volatile boolean running = true;
    private volatile int speedMultiplier = 1;

    /** Sets the simulation speed used by the real-time accumulator. */
    public void setSpeedMultiplier(int multiplier) {
        speedMultiplier = multiplier;
    }

    /** Returns the current simulation speed multiplier. */
    public int getSpeedMultiplier() {
        return speedMultiplier;
    }

    /** Connects the loop to a world and its frame callback. */
    public GameLoop(World world, Runnable frameCallback) {
        this.world = world;
        this.frameCallback = frameCallback;
    }

    /** Advances the world in fixed steps until stopped or interrupted. */
    @Override
    public void run() {
        long previous = System.nanoTime();
        double accumulated = 0;
        while (running) {
            long now = System.nanoTime();
            double elapsedSeconds = (now - previous) / NANOSECONDS_PER_SECOND;
            previous = now;
            accumulated += elapsedSeconds * speedMultiplier;
            int steps = 0;
            while (running && accumulated >= GameConfig.STEP
                    && steps < GameConfig.MAX_STEPS_PER_ITERATION) {
                stepWorld();
                accumulated -= GameConfig.STEP;
                steps++;
            }
            frameCallback.run();
            try {
                Thread.sleep(GameConfig.LOOP_SLEEP_MS);
            } catch (InterruptedException e) {
                stop();
                Thread.currentThread().interrupt();
            }
        }
    }

    // CheerpJ failed when this synchronized block was inside the long-running loop.
    private void stepWorld() {
        synchronized (world) {
            world.update(GameConfig.STEP);
        }
    }

    /** Requests that the game thread finish its loop. */
    public void stop() {
        running = false;
    }
}
