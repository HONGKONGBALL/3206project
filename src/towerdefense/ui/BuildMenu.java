/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Shows build choices and their ranges beside a grass tile.
 */
package towerdefense.ui;

import java.awt.Graphics2D;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;
import towerdefense.entity.tower.TowerType;

/** The tower choices for an empty tile. */
final class BuildMenu extends MapMenu<TowerType> {
    BuildMenu() {
        super(TowerType.values());
    }

    @Override
    void drawRanges(Graphics2D g, TowerType hovered) {
        if (hovered != null) {
            drawRange(g, hovered.getRange(), false);
        }
    }

    @Override
    void drawIcon(Graphics2D g, TowerType type) {
        Sprite.TOWER_BASE.draw(g, 0, -3.0 / GameConfig.TILE_SIZE, 0, 0.52);
        type.getTurretSprite().draw(g, 0, -3.0 / GameConfig.TILE_SIZE, 0, 0.52);
    }

    @Override
    String keyLabel(TowerType type) {
        return Integer.toString(type.ordinal() + 1);
    }

    @Override
    String caption(TowerType type) {
        return type.getCost() + "g";
    }

    @Override
    int cost(TowerType type) {
        return type.getCost();
    }
}
