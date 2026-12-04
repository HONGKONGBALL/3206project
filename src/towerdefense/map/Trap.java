/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-04
 * Description: Resolves a citadel trap on the fixed simulation clock.
 */
package towerdefense.map;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.List;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.enemy.Envoy;
import towerdefense.climb.tower.GroundFire;
import towerdefense.climb.enemy.SpireWarden;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.enemy.DamageKind;
import towerdefense.entity.enemy.Enemy;

/** A group of road cells sharing a trigger and recharge clock. */
public final class Trap {
    private final String kind;
    private final List<Point> cells;
    private final int recharge;
    private int remaining;

    /** Stores the validated trap footprint. */
    public Trap(String kind, List<Point> cells) {
        this.kind = kind;
        this.cells = List.copyOf(cells);
        recharge = ClimbConfig.ticks(kind.equals("portcullis") ? 25 : 30);
    }

    Trap fresh() { return new Trap(kind, cells); }

    /** Returns the seconds remaining before the next activation. */
    public double cooldown() { return remaining * GameConfig.STEP; }

    /** Reports whether this cell activates the trap. */
    public boolean contains(Point cell) { return cells.contains(cell); }

    /** Starts the effect on the command tick. */
    public void fire(World world) {
        remaining = recharge;
        apply(world);
        if (kind.equals("oil") && !world.isOffscreenPlayback()) {
            for (Point cell : cells) world.addEffect(new GroundFire(cell.x + .5, cell.y + .5, .65, 6));
        }
    }

    /** Advances the burn and recharge clocks by one simulation step. */
    public void step(World world) {
        if (remaining == 0) return;
        int elapsed = recharge - remaining;
        if (kind.equals("oil") && elapsed > 0 && elapsed < ClimbConfig.ticks(6)) apply(world);
        remaining--;
    }

    private void apply(World world) {
        Point centre = cells.get(cells.size() / 2);
        for (Enemy enemy : world.getEnemies()) {
            if (enemy instanceof SpireWarden || !enemy.isTargetable()) continue;
            boolean covered = kind.equals("rune") ? centre.distance(enemy.getX() - .5, enemy.getY() - .5) <= 1.5
                    : contains(new Point((int) enemy.getX(), (int) enemy.getY()));
            if (!covered) continue;
            double damage = kind.equals("oil") ? 60 * GameConfig.STEP
                    : enemy instanceof Envoy ? enemy.getExactMaxHp() * .3 : enemy.getExactHp();
            world.damageEnemy(enemy, damage, DamageKind.TRAP, null);
        }
    }

    /** Draws the footprint, ready pulse, recharge sweep and firing flash. */
    public void draw(Graphics2D g, long nanos) {
        Color color = switch (kind) {
            case "portcullis" -> Color.RED;
            case "rune" -> Color.CYAN;
            default -> Color.ORANGE;
        };
        int size = GameConfig.TILE_SIZE;
        for (Point cell : cells) {
            int x = cell.x * size, y = cell.y * size;
            int alpha = remaining == 0 ? (int) (85 + 55 * Math.sin(nanos / 180000000.0)) : 45;
            if (remaining > recharge - ClimbConfig.ticks(kind.equals("oil") ? 6 : .4)) alpha = 185;
            g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha));
            g.fillRect(x + 2, y + 2, size - 4, size - 4);
            g.setColor(color);
            g.drawRect(x + 2, y + 2, size - 4, size - 4);
            if (remaining > 0) g.drawArc(x + 7, y + 7, size - 14, size - 14, 90, -360 * remaining / recharge);
        }
    }
}
