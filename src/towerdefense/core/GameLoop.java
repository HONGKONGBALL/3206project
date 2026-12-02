/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Converts elapsed time into fixed simulation steps on the game thread.
 */
package towerdefense.core;

import towerdefense.climb.run.RunCommands;

/** Runs the simulation clock and requests a frame after each group of updates. */
public final class GameLoop implements Runnable {
    private static final double NANOSECONDS_PER_SECOND = 1_000_000_000.0;
    private final World world;
    private final RunCommands commands;
    private final Runnable frameCallback;
    private volatile boolean running = true;
    private volatile int speedMultiplier = 1;

    /** Sets the simulation speed used by the real-time accumulator. */
    public void setSpeedMultiplier(int multiplier) {
        speedMultiplier = multiplier;
    }

    /** Returns the current simulation speed multiplier. */
    public int getSpeedMultiplier() {
        return commands == null ? speedMultiplier : commands.getSpeedMultiplier();
    }

    /** Connects the loop to a world and its frame callback. */
    public GameLoop(World world, Runnable frameCallback) {
        this(world, frameCallback, null);
    }

    /** Connects a climb loop to the speed chosen on its recorded input stream. */
    public GameLoop(World world, Runnable frameCallback, RunCommands commands) {
        this.commands = commands;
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
            accumulated += elapsedSeconds * getSpeedMultiplier();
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
    /** Drains input and advances one fixed step under the World lock. */
    public void stepWorld() {
        synchronized (world) {
            world.update(GameConfig.STEP);
        }
    }

    /** Requests that the game thread finish its loop. */
    public void stop() {
        running = false;
    }
}
