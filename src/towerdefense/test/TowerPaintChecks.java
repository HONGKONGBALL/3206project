/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks tower indicators by rendering them on a transparent board.
 */
package towerdefense.test;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.File;
import towerdefense.climb.tower.ClimbTower;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;
import towerdefense.entity.tower.TowerType;

/** Headless rendering checks for gems, flags, rings and frozen towers. */
final class TowerPaintChecks {
    private TowerPaintChecks() { }

    static void run() throws Exception {
        Sprite.loadAll(new File(GameConfig.SPRITE_DIR));
        ClimbTower beacon = mastered(Mastery.DEEP_FREEZE, 4);
        ClimbTower banner = mastered(Mastery.TITHE, 5);
        int center = (int) (beacon.getX() * GameConfig.TILE_SIZE);
        int pip = (beacon.getRow() + 1) * GameConfig.TILE_SIZE - 6;
        assert render(beacon).getRGB(center, pip) == new Color(255, 202, 56).getRGB();
        assert render(banner).getRGB(center + GameConfig.TILE_SIZE, pip) == new Color(213, 128, 255).getRGB();
        ClimbTower standard = ClimbTower.fusionOf(beacon, banner);
        BufferedImage image = render(standard);
        assert image.getRGB(4 * GameConfig.TILE_SIZE + GameConfig.TILE_SIZE - 9,
                4 * GameConfig.TILE_SIZE + 6) == new Color(255, 192, 51).getRGB();
        int ring = center + (int) Math.round(beacon.getRange() * GameConfig.TILE_SIZE);
        assert image.getRGB(ring, center) != 0;
        standard.freeze(1);
        BufferedImage frozen = render(standard);
        assert frozen.getRGB(ring, center) == 0;
        assert frozen.getRGB(center, center) != image.getRGB(center, center);
    }

    private static ClimbTower mastered(Mastery mastery, int x) {
        TowerType type = mastery.getType();
        ClimbTower tower = (ClimbTower) type.create(x, 4);
        tower.upgrade();
        tower.upgrade();
        tower.selectMastery(mastery);
        return tower;
    }

    private static BufferedImage render(ClimbTower tower) {
        BufferedImage canvas = new BufferedImage(400, 400, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = canvas.createGraphics();
        tower.render(g);
        g.dispose();
        return canvas;
    }
}
