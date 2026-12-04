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
import towerdefense.map.GameMap;
import towerdefense.map.PathRoute;

final class RoadFootprints {
    final PathRoute route;
    final int cols;
    final int rows;
    private final double[][][] distances;
    private final int[][] roadOrder;
    private final int[][] neighbours;

    RoadFootprints(GameMap map) {
        route = map.getRoute();
        cols = map.cols();
        rows = map.rows();
        roadOrder = new int[rows * cols][];
        neighbours = new int[rows * cols][];
        int lanes = map.getLanes().size();
        distances = new double[lanes + 1][rows * cols][];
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
                    p -> Math.hypot(p.x - from % cols, p.y - from / cols)))
                    .mapToInt(p -> p.y * cols + p.x).toArray();
        }
        for (int site = 0; site < neighbours.length; site++) {
            int[] adjacent = new int[8];
            int size = 0;
            for (int y = Math.max(0, site / cols - 1); y <= Math.min(rows - 1, site / cols + 1); y++) {
                for (int x = Math.max(0, site % cols - 1); x <= Math.min(cols - 1, site % cols + 1); x++) {
                    int other = y * cols + x;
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
            for (Point p : centres) gaps[i++] = Math.hypot(p.x - site % cols, p.y - site / cols);
            Arrays.sort(gaps);
            result[site] = gaps;
        }
    }

    double railgunCount(int site, int acquired) {
        if (acquired == 0) return 0;
        int[] order = roadOrder[site];
        double x = site % cols + .5;
        double y = site / cols + .5;
        int hits = 0;
        for (int i = 0; i < acquired; i++) {
            int dx = order[i] % cols - site % cols;
            int dy = order[i] / cols - site / cols;
            double atEdge = Math.min(edge(x, dx, cols), edge(y, dy, rows));
            for (int j = acquired; j < order.length; j++) {
                double gap = Line2D.ptSegDist(x, y, x + atEdge * dx, y + atEdge * dy,
                        order[j] % cols + .5, order[j] / cols + .5);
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
