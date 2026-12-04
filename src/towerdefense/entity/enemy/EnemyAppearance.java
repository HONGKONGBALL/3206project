/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Draws health bars and the sprite feedback for an enemy.
 */
package towerdefense.entity.enemy;

import towerdefense.climb.enemy.SpireWarden;
import java.awt.Color;
import java.awt.Graphics2D;
import towerdefense.climb.ClimbConfig;
import towerdefense.core.GameConfig;
import towerdefense.entity.Sprite;

/** Tracks the short visual effects of one enemy. */
final class EnemyAppearance {
    private static final int BAR_WIDTH = 28;
    private static final int BAR_HEIGHT = 4;
    private static final int BAR_GAP = 3;
    private static final int BAR_OFFSET = 21;
    private static final Color ICE = new Color(139, 220, 255);
    private static final Color LOST_HP = new Color(255, 232, 195);
    private double walkPhase = (System.identityHashCode(this) & 0xffff) / 65536.0;
    private double flashLeft;
    private double trailLeft;
    private double trailStartHp;
    private double hitPopLeft;

    void hit(double hp) {
        trailStartHp = trailingHp(hp);
        trailLeft = GameConfig.HP_TRAIL_TIME;
        flashLeft = GameConfig.HIT_FLASH_TIME;
        hitPopLeft = GameConfig.HIT_POP_TIME;
    }

    int walkFrame(Sprite sprite) {
        return (int) (walkPhase * sprite.frameCount());
    }

    void tick(double dt, double walkingTime, double speed, Enemy enemy) {
        if (enemy.getSprite().frameCount() > 1 && speed > 0 && walkingTime > 0) {
            double rate = speed / (ClimbConfig.WALK_CYCLE_TILES * enemy.spriteScale());
            rate = Math.max(ClimbConfig.WALK_MIN_CYCLES_PER_SECOND,
                    Math.min(ClimbConfig.WALK_MAX_CYCLES_PER_SECOND, rate));
            walkPhase = (walkPhase + walkingTime * rate) % 1;
        }
        flashLeft = Math.max(0, flashLeft - dt);
        trailLeft = Math.max(0, trailLeft - dt);
        hitPopLeft = Math.max(0, hitPopLeft - dt);
    }

    double paintedScale(double scale) {
        return scale * (1 + GameConfig.HIT_POP_GROWTH * hitPopLeft / GameConfig.HIT_POP_TIME);
    }

    /** Draws the facing sprite with a health bar above it. */
    void render(Graphics2D g, Enemy enemy, double scale, int columns) {
        Sprite sprite = enemy.getSprite();
        double heading = enemy.getHeading();
        boolean mirrored = enemy.isMirrored();
        int frame = walkFrame(sprite);
        sprite.draw(g, enemy.getX(), enemy.getY(), heading, scale, mirrored, frame);
        if (enemy.isTargetable() && enemy.getCurrentSpeed() < enemy.getSpeed()) {
            sprite.drawTinted(g, enemy.getX(), enemy.getY(), heading, scale, ICE, GameConfig.ICE_TINT_ALPHA, mirrored, frame);
        }
        if (enemy.isTargetable() && enemy.getStatus().getPoisonLeft() > 0) {
            sprite.drawTinted(g, enemy.getX(), enemy.getY(), heading, scale,
                    ClimbConfig.POISON_TINT, ClimbConfig.POISON_TINT_ALPHA, mirrored, frame);
        }
        if (enemy.isTargetable() && flashLeft > 0) {
            sprite.drawTinted(g, enemy.getX(), enemy.getY(), heading, scale, Color.WHITE,
                    flashLeft / GameConfig.HIT_FLASH_TIME, mirrored, frame);
        }
        if (enemy instanceof SpireWarden warden && warden.sealed()) {
            int x = (int) (enemy.getX() * GameConfig.TILE_SIZE);
            int y = (int) (enemy.getY() * GameConfig.TILE_SIZE);
            g.setColor(new Color(208, 128, 255));
            g.drawOval(x - 21, y - 21, 42, 42);
            g.drawString("∞", x - 5, y - 22);
        } else drawHealthBar(g, enemy, scale, columns);
    }

    private double trailingHp(double hp) {
        return hp + (trailStartHp - hp) * trailLeft / GameConfig.HP_TRAIL_TIME;
    }

    private void drawHealthBar(Graphics2D g, Enemy enemy, double scale, int columns) {
        double hp = enemy.getExactHp();
        double maxHp = enemy.getExactMaxHp();
        int left = (int) Math.round(enemy.getX() * GameConfig.TILE_SIZE) - BAR_WIDTH / 2;
        int top = (int) Math.round(enemy.getY() * GameConfig.TILE_SIZE) - BAR_OFFSET;
        if (enemy.fitsBarsToSprite()) {
            top = enemy.getSprite().paintedTop(enemy.getY(), scale) - BAR_GAP - BAR_HEIGHT;
            int minimum = enemy.getShieldCapacity() > 0 ? BAR_HEIGHT : 0;
            if (top < minimum) {
                // At the north edge the bars share the sprite's rows. Use the open side of the lane.
                int centre = left + BAR_WIDTH / 2;
                int reach = enemy.getSprite().halfWidth(scale) + BAR_GAP;
                int mapWidth = columns * GameConfig.TILE_SIZE;
                left = centre < mapWidth / 2 ? centre + reach : centre - reach - BAR_WIDTH;
                top = minimum;
            }
        }
        g.setColor(Color.DARK_GRAY);
        g.fillRect(left, top, BAR_WIDTH, BAR_HEIGHT);
        g.setColor(LOST_HP);
        g.fillRect(left + 1, top + 1, (int) ((BAR_WIDTH - 2) * trailingHp(hp) / maxHp), BAR_HEIGHT - 2);
        g.setColor(Color.GREEN);
        g.fillRect(left + 1, top + 1, (int) ((BAR_WIDTH - 2) * hp / maxHp), BAR_HEIGHT - 2);
        if (enemy.getShieldCapacity() > 0) {
            g.setColor(Color.DARK_GRAY);
            g.fillRect(left, top - BAR_HEIGHT, BAR_WIDTH, BAR_HEIGHT);
            g.setColor(ICE);
            g.fillRect(left + 1, top - BAR_HEIGHT + 1,
                    (int) ((BAR_WIDTH - 2) * enemy.getShield() / enemy.getShieldCapacity()), BAR_HEIGHT - 2);
        }
    }

}
