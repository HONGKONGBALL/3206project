/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Moves a walking enemy along the route and charges lives when it reaches the base.
 */
package towerdefense.entity.enemy;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Point2D;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.effect.StatusEffect;
import towerdefense.entity.GameObject;
import towerdefense.entity.Sprite;
import towerdefense.map.PathRoute;

/** Shared statistics and route movement for enemies. */
public abstract class Enemy extends GameObject {
    private static final int BAR_WIDTH = 28;
    private static final int BAR_HEIGHT = 4;
    private static final int BAR_OFFSET = 21;
    private final PathRoute route;
    private final Sprite sprite;
    private double heading;
    private double hitPopLeft;
    private final int maxHp;
    private int hp;
    private final double speed;
    private final int reward;
    private final int livesCost;
    private double distanceTravelled;
    private StatusEffect effect;

    /** Creates an enemy at the spawn centre and scales its initial HP for the wave. */
    protected Enemy(PathRoute route, int wave, int baseHp, double speed,
                    int reward, int livesCost, Sprite sprite) {
        super(route.positionAt(0).x, route.positionAt(0).y);
        this.route = route;
        this.sprite = sprite;
        heading = route.headingAt(0);
        double multiplier = 1 + GameConfig.HP_GROWTH_PER_WAVE * (wave - GameConfig.FIRST_WAVE);
        maxHp = (int) Math.round(baseHp * multiplier);
        hp = maxHp;
        this.speed = speed;
        this.reward = reward;
        this.livesCost = livesCost;
    }

    /** Advances along the route and applies the escape cost at its end. */
    @Override
    public void update(double dt, World world) {
        if (effect != null) {
            effect.tick(dt);
            if (effect.isExpired()) {
                effect = null;
            }
        }
        distanceTravelled += getCurrentSpeed() * dt;
        if (distanceTravelled >= route.getLength()) {
            world.enemyEscaped(this);
        }
        Point2D.Double position = route.positionAt(distanceTravelled);
        setPosition(position.x, position.y);
        turnTowards(route.headingAt(distanceTravelled), dt);
        hitPopLeft = Math.max(0, hitPopLeft - dt);
    }

    private void turnTowards(double targetHeading, double dt) {
        double difference = targetHeading - heading;
        double shortestArc = Math.atan2(Math.sin(difference), Math.cos(difference));
        double maxTurn = GameConfig.ENEMY_TURN_RATE * dt;
        heading += Math.copySign(Math.min(Math.abs(shortestArc), maxTurn), shortestArc);
    }

    /** Draws the facing sprite with a health bar above it. */
    @Override
    public void render(Graphics2D g) {
        double scale = 1 + GameConfig.HIT_POP_GROWTH * hitPopLeft / GameConfig.HIT_POP_TIME;
        sprite.draw(g, getX(), getY(), heading, scale);
        int left = (int) Math.round(getX() * GameConfig.TILE_SIZE) - BAR_WIDTH / 2;
        int top = (int) Math.round(getY() * GameConfig.TILE_SIZE) - BAR_OFFSET;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(left, top, BAR_WIDTH, BAR_HEIGHT);
        g.setColor(Color.GREEN);
        g.fillRect(left + 1, top + 1, (BAR_WIDTH - 2) * hp / maxHp, BAR_HEIGHT - 2);
    }

    /** Reduces current hit points, stopping at zero. */
    public void takeDamage(int amount) {
        hp = Math.max(0, hp - amount);
        hitPopLeft = GameConfig.HIT_POP_TIME;
    }

    /** Returns the distance travelled from spawn in tiles. */
    public double getDistanceTravelled() {
        return distanceTravelled;
    }

    /** Returns the current hit points. */
    public int getHp() {
        return hp;
    }

    /** Returns the hit points at spawn. */
    public int getMaxHp() {
        return maxHp;
    }

    /** Returns the walking speed in tiles per second. */
    public double getSpeed() {
        return speed;
    }

    /** Applies the stronger slow and restarts its timer. */
    public void applyEffect(StatusEffect incoming) {
        if (effect != null && !effect.isExpired() && effect.getSpeedFactor() < incoming.getSpeedFactor()) {
            effect.refreshDuration(incoming.getRemainingDuration());
        } else {
            effect = incoming;
        }
    }

    /** Returns walking speed after the active effect is applied. */
    public double getCurrentSpeed() {
        return effect == null ? speed : speed * effect.getSpeedFactor();
    }

    /** Returns the gold awarded for defeating the enemy. */
    public int getReward() {
        return reward;
    }

    /** Returns the number of lives an escape costs. */
    public int getLivesCost() {
        return livesCost;
    }
}
