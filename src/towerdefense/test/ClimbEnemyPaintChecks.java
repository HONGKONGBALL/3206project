/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks upright enemy artwork and the space between each sprite and its bars.
 */
package towerdefense.test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.image.BufferedImage;
import java.util.List;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.entity.enemy.Enemy;
import towerdefense.map.PathRoute;

final class ClimbEnemyPaintChecks {
    private static final int SIZE = 240;
    private static final PathRoute ROUTE = new PathRoute(List.of(new Point(2, 2), new Point(3, 2),
            new Point(3, 1), new Point(2, 1), new Point(2, 2), new Point(1, 2)));

    private ClimbEnemyPaintChecks() { }

    static void run() {
        Enemy walker = Form.GOBLIN.spawn(ROUTE, 1, 1, 1, 1);
        for (int segment = 0; segment < 4; segment++) {
            double distance = segment + 0.5 - walker.getDistanceTravelled();
            walker.finishStep(distance / walker.getSpeed(), null);
            checkPainting(walker, segment >= 2, 1);
        }
        PathRoute west = new PathRoute(List.of(new Point(3, 2), new Point(2, 2)));
        for (Form form : Form.values()) {
            Enemy enemy = form.spawn(west, 1, 1, 1, 1);
            double scale = form == Form.BLOBLING ? ClimbConfig.BLOBLING_SCALE : 1;
            checkPainting(enemy, true, scale);
        }
        java.util.Set<Object> looks = new java.util.HashSet<>();
        for (int place = 0; place < 7; place++) {
            var envoy = (towerdefense.climb.enemy.Envoy) Form.ENVOY.spawn(west, 1, 1, 1, 1);
            envoy.assignLook(place);
            looks.add(envoy.getSprite());
            checkPainting(envoy, true, 1);
        }
        assert looks.size() == 7 : "The seven envoys must each have their own look";
        Enemy champion = Form.SHIELDBEARER.spawn(west, 1, 1, 1, 1);
        champion.makeChampion();
        checkPainting(champion, true, ClimbConfig.CHAMPION_SCALE);
        PathRoute edge = new PathRoute(List.of(new Point(2, 0), new Point(3, 0)));
        checkPainting(Form.SPIRE_WARDEN.spawn(edge, 1, 1, 1, 1), false, 1);
    }

    private static void checkPainting(Enemy enemy, boolean west, double scale) {
        BufferedImage body = image();
        Graphics2D g = body.createGraphics();
        enemy.getSprite().draw(g, enemy.getX(), enemy.getY(), 0, scale, west, enemy.getWalkFrame());
        g.dispose();
        BufferedImage actual = image();
        g = actual.createGraphics();
        enemy.render(g);
        g.dispose();
        int spriteTop = Math.max(0, enemy.getSprite().paintedTop(enemy.getY(), scale));
        int barBottom = -1;
        int shieldPixels = 0;
        for (int y = 0; y < SIZE; y++) {
            for (int x = 0; x < SIZE; x++) {
                int expected = body.getRGB(x, y);
                int pixel = actual.getRGB(x, y);
                if (expected != 0) {
                    assert pixel == expected : enemy.getSprite() + " sprite differs at " + x + "," + y;
                } else if (pixel != 0) {
                    assert pixel == Color.DARK_GRAY.getRGB() || pixel == Color.GREEN.getRGB()
                            || pixel == 0xff8bdcff : "Unexpected pixel outside sprite";
                    barBottom = Math.max(barBottom, y);
                    if (pixel == 0xff8bdcff) shieldPixels++;
                }
            }
        }
        if (spriteTop == 0) {
            assert barBottom == 3 : "Boss bar should be fully visible at the north edge";
        } else {
            assert spriteTop - barBottom >= 3 && spriteTop - barBottom <= 6
                    : "Bar clearance for " + enemy.getSprite() + ": " + (spriteTop - barBottom);
        }
        assert (shieldPixels > 0) == (enemy.getShieldCapacity() > 0);
    }

    private static BufferedImage image() {
        return new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
    }
}
