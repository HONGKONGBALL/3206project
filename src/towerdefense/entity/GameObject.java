/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Stores the position and life flag shared by simulated objects.
 */
package towerdefense.entity;

import towerdefense.core.World;

/** A drawable object with a centre measured in tiles. */
public abstract class GameObject implements Renderable {
    private double x;
    private double y;
    private boolean alive = true;

    /** Places the new object at the given centre in tile coordinates. */
    protected GameObject(double x, double y) {
        setPosition(x, y);
    }

    /** Returns the horizontal centre in tiles. */
    public double getX() {
        return x;
    }

    /** Returns the vertical centre in tiles. */
    public double getY() {
        return y;
    }

    /** Moves the centre to the given tile coordinates. */
    protected final void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    /** Returns whether the object still participates in the simulation. */
    public boolean isAlive() {
        return alive;
    }

    /** Marks the object for removal at the end of the frame. */
    public void markDead() {
        alive = false;
    }

    /** Advances the object by dt seconds in the supplied world. */
    public abstract void update(double dt, World world);
}
