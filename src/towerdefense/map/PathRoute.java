/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Converts distance along the ordered route into tile-centre coordinates.
 */
package towerdefense.map;

import java.awt.Point;
import java.awt.geom.Point2D;
import java.util.ArrayList;
import java.util.List;

/** An ordered sequence of adjacent tile centres from spawn to base. */
public final class PathRoute {
    private final List<Point> tiles = new ArrayList<>();

    /** Copies the ordered tile coordinates provided by the map loader. */
    public PathRoute(List<Point> orderedTiles) {
        for (Point tile : orderedTiles) {
            tiles.add(new Point(tile));
        }
    }

    /** Returns the number of tiles, including both endpoints. */
    public int getTileCount() {
        return tiles.size();
    }

    /** Returns a copy of the column and row at a route index. */
    public Point getTile(int index) {
        return new Point(tiles.get(index));
    }

    /** Returns the distance in tiles between the spawn and base centres. */
    public double getLength() {
        return tiles.size() - 1;
    }

    /** Returns the segment heading in screen radians, keeping the last heading at the base. */
    public double headingAt(double distance) {
        int index = Math.min((int) distance, tiles.size() - 2);
        Point start = tiles.get(index);
        Point end = tiles.get(index + 1);
        return Math.atan2(end.y - start.y, end.x - start.x);
    }

    /** Interpolates between adjacent centres, clamping distance to the route. */
    public Point2D.Double positionAt(double distance) {
        double progress = Math.max(0, Math.min(distance, getLength()));
        int index = (int) progress;
        Point start = tiles.get(index);
        Point end = tiles.get(Math.min(index + 1, tiles.size() - 1));
        double fraction = progress - index;
        return new Point2D.Double(start.x + 0.5 + fraction * (end.x - start.x),
                start.y + 0.5 + fraction * (end.y - start.y));
    }
}
