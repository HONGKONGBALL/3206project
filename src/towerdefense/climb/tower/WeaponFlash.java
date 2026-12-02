/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Draws a lightning segment, Railgun beam or burning ground at its impact point.
 */
package towerdefense.climb.tower;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import towerdefense.entity.Sprite;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.fx.VisualEffect;

/** Short-lived effects with map coordinates captured when a weapon fires or lands. */
abstract class WeaponFlash extends VisualEffect {
    private static final double FLASH_SECONDS = 0.16;
    private WeaponFlash(double x, double y, double seconds) {
        super(x, y, seconds);
    }

    static void rail(World world, double x, double y, double endX, double endY) {
        world.addEffect(new WeaponFlash(x, y, FLASH_SECONDS) {
            @Override
            void draw(Graphics2D g) {
                Line2D beam = new Line2D.Double(x, y, endX, endY);
                g.setColor(new Color(58, 177, 227, 160));
                g.setStroke(new BasicStroke(0.12f));
                g.draw(beam);
                g.setColor(Color.WHITE);
                g.setStroke(new BasicStroke(0.035f));
                g.draw(beam);
            }
        });
    }

    static void lightning(World world, double x, double y, Enemy target) {
        double dx = target.getX() - x;
        double dy = target.getY() - y;
        world.addEffect(new WeaponFlash(x, y, FLASH_SECONDS) {
            @Override
            void draw(Graphics2D g) {
                Path2D arc = new Path2D.Double();
                arc.moveTo(x, y);
                arc.lineTo(x + dx * 0.4 - dy * 0.06, y + dy * 0.4 + dx * 0.06);
                arc.lineTo(x + dx * 0.6 + dy * 0.06, y + dy * 0.6 - dx * 0.06);
                arc.lineTo(x + dx, y + dy);
                g.setColor(new Color(160, 216, 255));
                g.setStroke(new BasicStroke(0.055f));
                g.draw(arc);
            }
        });
    }

    static void venom(World world, ClimbTower tower, Enemy enemy) {
        double x = tower.getX();
        double y = tower.getY();
        double dx = enemy.getX() - x;
        double dy = enemy.getY() - y;
        world.addEffect(new WeaponFlash(x, y, FLASH_SECONDS) {
            @Override
            void draw(Graphics2D g) {
                g.translate(x + dx * progress() - .25, y + dy * progress() - .25);
                g.scale(.5, .5);
                Sprite.VENOM_GLOB.drawInto(g, 0, 0, 1, 1);
            }
        });
    }

    static void fire(World world, double x, double y, double radius, double duration) {
        world.addEffect(new WeaponFlash(x, y, duration) {
            /** Removes the fire drawing when its ground patch is cleared. */
            @Override
            public void waveCleared() {
                markDead();
            }

            @Override
            void draw(Graphics2D g) {
                g.translate(x - radius, y - radius);
                g.scale(2 * radius, 2 * radius);
                Sprite.FIRE_PATCH.drawInto(g, 0, 0, 1, 1);
            }
        });
    }

    /** Draws the effect using map tile units. */
    @Override
    public void render(Graphics2D graphics) {
        Graphics2D g = (Graphics2D) graphics.create();
        g.scale(GameConfig.TILE_SIZE, GameConfig.TILE_SIZE);
        draw(g);
        g.dispose();
    }

    abstract void draw(Graphics2D g);
}
