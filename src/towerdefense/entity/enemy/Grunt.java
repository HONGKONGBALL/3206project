/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Supplies the Grunt's configured statistics and green circle appearance.
 */
package towerdefense.entity.enemy;

import java.awt.Color;
import java.awt.Graphics2D;
import towerdefense.core.GameConfig;
import towerdefense.map.PathRoute;

/** A basic enemy that follows the route at the configured Grunt speed. */
public final class Grunt extends Enemy {
    private static final Color BODY = new Color(71, 155, 68);
    private static final Color OUTLINE = new Color(33, 76, 41);

    /** Spawns a Grunt at the start of the route with the given wave's HP. */
    public Grunt(PathRoute route, int wave) {
        super(route.positionAt(0), wave, GameConfig.GRUNT_BASE_HP, GameConfig.GRUNT_SPEED,
                GameConfig.GRUNT_REWARD, GameConfig.GRUNT_LIVES_COST);
    }

    /** Draws a green circle centred on the current position. */
    @Override
    public void render(Graphics2D g) {
        int radius = GameConfig.TILE_SIZE / 4;
        int left = (int) Math.round(getX() * GameConfig.TILE_SIZE) - radius;
        int top = (int) Math.round(getY() * GameConfig.TILE_SIZE) - radius;
        g.setColor(BODY);
        g.fillOval(left, top, radius * 2, radius * 2);
        g.setColor(OUTLINE);
        g.drawOval(left, top, radius * 2, radius * 2);
    }
}
