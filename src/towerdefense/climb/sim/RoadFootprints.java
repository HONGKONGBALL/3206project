/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Counts distinct road centres within a purchase's acquisition or aura footprint.
 */
package towerdefense.climb.sim;

import java.awt.Point;
import java.awt.geom.Line2D;
import towerdefense.climb.tower.ClimbTowerConfig;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import towerdefense.core.GameConfig;
import towerdefense.map.GameMap;
import towerdefense.map.PathRoute;

final class RoadFootprints {
    static final int COLS = GameConfig.MAP_COLS;
    static final int ROWS = GameConfig.MAP_ROWS;
    private final double[][][] distances;
    private final int[][] roadOrder = new int[ROWS * COLS][];
    private final int[][] neighbours = new int[ROWS * COLS][];

    RoadFootprints(GameMap map) {
        int lanes = map.getLanes().size();
        distances = new double[lanes + 1][ROWS * COLS][];
        Set<Point> all = new HashSet<>();
        for (int i = 0; i < lanes; i++) {
            Set<Point> centres = new HashSet<>();
            PathRoute route = map.getLanes().get(i);
            for (int j = 0; j < route.getTileCount(); j++) centres.add(route.getTile(j));
            measure(centres, distances[i + 1]);
            all.addAll(centres);
        }
        measure(all, distances[0]);
        for (int site = 0; site < roadOrder.length; site++) {
            final int from = site;
            roadOrder[site] = all.stream().sorted(java.util.Comparator.comparingDouble(
                    p -> Math.hypot(p.x - from % COLS, p.y - from / COLS)))
                    .mapToInt(p -> p.y * COLS + p.x).toArray();
        }
        for (int site = 0; site < neighbours.length; site++) {
            int[] adjacent = new int[8];
            int size = 0;
            for (int y = Math.max(0, site / COLS - 1); y <= Math.min(ROWS - 1, site / COLS + 1); y++) {
                for (int x = Math.max(0, site % COLS - 1); x <= Math.min(COLS - 1, site % COLS + 1); x++) {
                    int other = y * COLS + x;
                    if (site != other) adjacent[size++] = other;
                }
            }
            neighbours[site] = Arrays.copyOf(adjacent, size);
        }
    }

    private void measure(Set<Point> centres, double[][] result) {
        for (int site = 0; site < result.length; site++) {
            double[] gaps = new double[centres.size()];
            int i = 0;
            for (Point p : centres) gaps[i++] = Math.hypot(p.x - site % COLS, p.y - site / COLS);
            Arrays.sort(gaps);
            result[site] = gaps;
        }
    }

    double railgunCount(int site, int acquired) {
        if (acquired == 0) return 0;
        int[] order = roadOrder[site];
        double x = site % COLS + .5;
        double y = site / COLS + .5;
        int hits = 0;
        for (int i = 0; i < acquired; i++) {
            int dx = order[i] % COLS - site % COLS;
            int dy = order[i] / COLS - site / COLS;
            double atEdge = Math.min(edge(x, dx, COLS), edge(y, dy, ROWS));
            for (int j = acquired; j < order.length; j++) {
                double gap = Line2D.ptSegDist(x, y, x + atEdge * dx, y + atEdge * dy,
                        order[j] % COLS + .5, order[j] / COLS + .5);
                if (gap <= ClimbTowerConfig.RAIL_WIDTH + 1e-10) hits++;
            }
        }
        return acquired + (double) hits / acquired;
    }

    private double edge(double origin, int delta, int limit) {
        if (delta == 0) return Double.POSITIVE_INFINITY;
        return delta > 0 ? (limit - origin) / delta : -origin / delta;
    }

    int[] roadOrder(int site) { return roadOrder[site]; }

    int[] neighbours(int site) { return neighbours[site]; }

    int count(int site, int lane, double inner, double outer) {
        double[] gaps = distances[lane + 1][site];
        return through(gaps, outer) - through(gaps, Math.nextDown(inner));
    }

    private int through(double[] gaps, double limit) {
        int lo = 0;
        int hi = gaps.length;
        while (lo < hi) {
            int mid = (lo + hi) >>> 1;
            if (gaps[mid] <= limit) lo = mid + 1;
            else hi = mid;
        }
        return lo;
    }
}
