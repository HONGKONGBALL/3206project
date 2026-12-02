/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Keeps objects in update order and commits membership changes between frames.
 */
package towerdefense.entity;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import towerdefense.core.World;

/** Manages the ordered objects of one family in a world. */
public final class GameObjectManager<T extends GameObject> {
    private final List<T> live = new ArrayList<>();
    private final List<T> pending = new ArrayList<>();
    private final List<T> view = Collections.unmodifiableList(live);

    /** Creates an empty manager for one family of objects. */
    public GameObjectManager() {
    }

    /** Returns the nearest item, keeping encounter order for equal distances. */
    public static <T extends GameObject> Optional<T> nearest(Collection<T> items, double x, double y) {
        return items.stream().min(Comparator.comparingDouble(item -> Math.hypot(item.getX() - x, item.getY() - y)));
    }

    /** Returns a read-only view in insertion order. */
    public List<T> getObjects() {
        return view;
    }

    /** Removes active and queued objects for a fresh game. */
    public void clear() {
        live.clear();
        pending.clear();
    }

    /** Queues an object for the next frame boundary. */
    public void add(T object) {
        pending.add(object);
    }

    /** Updates each living object through its common update method. */
    public void updateAll(double dt, World world) {
        for (T object : live) {
            if (object.isAlive()) {
                object.update(dt, world);
            }
        }
    }

    /** Merges additions in order and removes objects marked dead. */
    public void commit() {
        if (!pending.isEmpty()) {
            live.addAll(pending);
            pending.clear();
        }
        live.removeIf(object -> !object.isAlive());
    }
}
