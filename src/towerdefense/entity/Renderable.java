/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Defines the drawing operation used by the map and game objects.
 */
package towerdefense.entity;

import java.awt.Graphics2D;

/** Something that can draw itself in the map area. */
public interface Renderable {
    /** Draws the item using the map's pixel coordinates. */
    void render(Graphics2D g);
}
