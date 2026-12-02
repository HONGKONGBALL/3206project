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
    private static final Color ICE = new Color(139, 220, 255);
    private static final Color LOST_HP = new Color(255, 232, 195);
    private double slideLeft;
    private double flashLeft;
    private double trailLeft;
    private double trailStartHp;
    private final PathRoute route;
    private final Sprite sprite;
    private double heading;
    private boolean mirrored;
    private double hitPopLeft;
    private int maxHp;
    private int hp;
    private double speed;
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
        if (turnsWithPath()) {
            heading = route.headingAt(0);
        } else {
            mirrored = route.positionAt(1).x < getX();
        }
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
        moveAlongRoute(dt);
        if (distanceTravelled >= route.getLength()) {
            world.enemyEscaped(this);
        }
        Point2D.Double position = route.positionAt(distanceTravelled);
        if (turnsWithPath()) {
            turnTowards(route.headingAt(distanceTravelled), dt);
        } else if (position.x != getX()) {
            mirrored = position.x < getX();
        }
        setPosition(position.x, position.y);
        flashLeft = Math.max(0, flashLeft - dt);
        trailLeft = Math.max(0, trailLeft - dt);
        hitPopLeft = Math.max(0, hitPopLeft - dt);
    }

    /** Starts or extends a slide backwards along the route. */
    public void knockBack(double tiles) {
        slideLeft = Math.min(distanceTravelled, Math.max(slideLeft, tiles));
    }

    /** Scales the health and walking speed of a newly spawned enemy. */
    public void scale(double hpFactor, double speedFactor) {
        maxHp = (int) Math.round(maxHp * hpFactor);
        hp = maxHp;
        speed *= speedFactor;
    }

    private void moveAlongRoute(double dt) {
        if (slideLeft > 0) {
            double step = Math.min(slideLeft, GameConfig.KNOCKBACK_SPEED * dt);
            slideLeft -= step;
            distanceTravelled -= step;
            if (slideLeft > 0) {
                return;
            }
            dt -= step / GameConfig.KNOCKBACK_SPEED;
        }
        distanceTravelled += getCurrentSpeed() * dt;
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
        sprite.draw(g, getX(), getY(), heading, scale, mirrored);
        if (getCurrentSpeed() < speed) {
            sprite.drawTinted(g, getX(), getY(), heading, scale, ICE, GameConfig.ICE_TINT_ALPHA, mirrored);
        }
        if (flashLeft > 0) {
            sprite.drawTinted(g, getX(), getY(), heading, scale, Color.WHITE,
                    flashLeft / GameConfig.HIT_FLASH_TIME, mirrored);
        }
        drawHealthBar(g);
    }

    private double trailingHp() {
        return hp + (trailStartHp - hp) * trailLeft / GameConfig.HP_TRAIL_TIME;
    }

    private void drawHealthBar(Graphics2D g) {
        int left = (int) Math.round(getX() * GameConfig.TILE_SIZE) - BAR_WIDTH / 2;
        int top = (int) Math.round(getY() * GameConfig.TILE_SIZE) - BAR_OFFSET;
        g.setColor(Color.DARK_GRAY);
        g.fillRect(left, top, BAR_WIDTH, BAR_HEIGHT);
        g.setColor(LOST_HP);
        g.fillRect(left + 1, top + 1, (int) ((BAR_WIDTH - 2) * trailingHp() / maxHp), BAR_HEIGHT - 2);
        g.setColor(Color.GREEN);
        g.fillRect(left + 1, top + 1, (BAR_WIDTH - 2) * hp / maxHp, BAR_HEIGHT - 2);
    }

    /** Returns the hit points removed by the hit. */
    public int takeDamage(int amount) {
        int previousHp = hp;
        trailStartHp = trailingHp();
        trailLeft = GameConfig.HP_TRAIL_TIME;
        flashLeft = GameConfig.HIT_FLASH_TIME;
        hp = Math.max(0, hp - amount);
        hitPopLeft = GameConfig.HIT_POP_TIME;
        return previousHp - hp;
    }

    /** Returns the image used for this enemy and its death silhouette. */
    public Sprite getSprite() {
        return sprite;
    }

    /** Returns whether the sprite rotates along the path. */
    protected boolean turnsWithPath() {
        return true;
    }

    /** Returns whether the upright sprite currently faces left. */
    public boolean isMirrored() {
        return mirrored;
    }

    /** Returns the current drawing angle in radians. */
    public double getHeading() {
        return heading;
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
