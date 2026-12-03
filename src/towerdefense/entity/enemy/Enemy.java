/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Moves a walking enemy along the route and charges lives when it reaches the base.
 */
package towerdefense.entity.enemy;

import java.awt.Graphics2D;
import java.util.function.Consumer;
import towerdefense.climb.ClimbConfig;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.effect.StatusEffect;
import towerdefense.entity.Sprite;
import towerdefense.entity.tower.Tower;
import towerdefense.map.PathRoute;

/** Shared statistics and route movement for enemies. */
public abstract class Enemy extends WalkingEnemy {
    private final EnemyAppearance appearance = new EnemyAppearance();
    private final EnemyHealth health = new EnemyHealth();
    private final EnemyStatus status = new EnemyStatus(this);
    private final Sprite sprite;
    private boolean champion;
    private Tower killer;
    private int spawnId;
    private Consumer<Enemy> deathListener = enemy -> { };
    private double speed;
    private final int reward;
    private final int livesCost;

    /** Creates an enemy at the spawn centre and scales its initial HP for the wave. */
    protected Enemy(PathRoute route, int wave, int baseHp, double speed,
                    int reward, int livesCost, Sprite sprite) {
        this(route, Math.round(baseHp * (1 + GameConfig.HP_GROWTH_PER_WAVE * (wave - GameConfig.FIRST_WAVE))),
                speed, reward, livesCost, sprite);
    }

    /** Creates an enemy with its resolved spawn health. */
    protected Enemy(PathRoute route, double hp, double speed, int reward, int livesCost, Sprite sprite) {
        super(route);
        this.sprite = sprite;
        health.reset(hp);
        this.speed = speed;
        this.reward = reward;
        this.livesCost = livesCost;
    }

    /** Advances along the route and applies the escape cost at its end. */
    @Override
    public void update(double dt, World world) {
        resolveAbility(world);
        applyPoison(world);
        if (isAlive()) {
            finishStep(dt, world);
        }
    }

    /** Releases an ability due at the current tick and lane position. */
    public void resolveAbility(World world) {
    }

    /** Deals this tick's active poison damage. */
    public void applyPoison(World world) {
        status.applyPoison(world);
    }

    protected int ageTicks() {
        return status.age();
    }

    /** Refills eligible shields, moves the survivor and advances its local clock. */
    public void finishStep(double dt, World world) {
        status.tickCampaignSlow(dt);
        health.refill(ageTicks(), status.isCorroded());
        double currentSpeed = getCurrentSpeed();
        double walkingTime = advance(dt, currentSpeed);
        if (getDistanceTravelled() >= getRoute().getLength()) {
            world.enemyEscaped(this);
        }
        appearance.tick(dt, walkingTime, currentSpeed, this);
        status.advance();
    }

    /** Starts or extends a slide backwards along the route. */
    public void knockBack(double tiles) {
        if (isTargetable() && !isImmune(Control.KNOCKBACK)) {
            push(tiles);
        }
    }

    /** Scales the health and walking speed of a newly spawned enemy. */
    public void scale(double hpFactor, double speedFactor) {
        health.reset(Math.round(health.maximum() * hpFactor));
        speed *= speedFactor;
    }

    /** Draws the sprite and health bars. */
    @Override
    public void render(Graphics2D g) {
        appearance.render(g, this, paintedScale());
    }

    /** Returns the current pose for drawing the body and its overlays. */
    public int getWalkFrame() {
        return appearance.walkFrame(sprite);
    }

    protected double paintedScale() {
        return appearance.paintedScale(spriteScale());
    }

    protected boolean fitsBarsToSprite() {
        return false;
    }

    protected double spriteScale() {
        return champion ? ClimbConfig.CHAMPION_SCALE : 1;
    }

    /** Returns the hit points removed by the hit. */
    public int takeDamage(int amount) {
        return (int) Math.ceil(takeDamage(amount, DamageKind.HIT, null, 0));
    }

    /** Resolves a hit and fires the registered death listener on the lethal transition. */
    public double takeDamage(double amount, DamageKind kind, Tower source, double executeBelow) {
        if (!isTargetable() || amount <= 0) {
            return 0;
        }
        if (kind == DamageKind.HIT) {
            appearance.hit(health.hp());
        }
        if (kind == DamageKind.HIT && !status.isCorroded()) {
            amount = afterArmor(amount);
        }
        double lost = health.hit(amount, kind, status, executeBelow);
        afterDamage();
        if (health.hp() == 0) {
            killer = source;
            markDead();
            deathListener.accept(this);
        }
        return lost;
    }

    protected void afterDamage() {
    }

    protected double afterArmor(double amount) {
        return amount;
    }

    /** Returns the tower responsible for the lethal hit or effect. */
    public Tower getKiller() {
        return killer;
    }

    /** Registers the world's callback for the lethal transition. */
    public void admit(int id, Consumer<Enemy> listener) {
        spawnId = id;
        deathListener = listener;
    }

    /** Returns the admission order within this floor. */
    public int getSpawnId() {
        return spawnId;
    }

    /** Applies this form's death ability in the owning world. */
    public void onDeath(World world) {
    }

    /** Reports whether this enemy can receive hits or be selected. */
    public boolean isTargetable() {
        return isAlive();
    }

    /** Reports whether boss-specific effect durations apply. */
    public boolean isBoss() {
        return false;
    }

    /** Reports whether reaching the gate ends a climb run. */
    public boolean endsRunAtGate() {
        return false;
    }

    /** Gives a newly spawned enemy the Champion health and size bonus. */
    public void makeChampion() {
        if (!champion) {
            champion = true;
            health.reset(championHp());
        }
    }

    protected double championHp() {
        return health.maximum() * ClimbConfig.CHAMPION_HP;
    }

    /** Reports whether this is the wave's Champion. */
    public boolean isChampion() {
        return champion;
    }

    protected void setSpawnHp(double hp) {
        health.reset(hp);
    }

    protected void setShield(double capacity) {
        health.shield(capacity);
    }

    /** Returns the shield remaining after absorption. */
    public double getShield() {
        return health.shield();
    }

    /** Returns the maximum shield at this wave's scaling. */
    public double getShieldCapacity() {
        return health.capacity();
    }

    /** Returns this enemy's timed vulnerability and poison effects. */
    public EnemyStatus getStatus() {
        return status;
    }

    /** Restores health up to the spawn maximum. */
    public void heal(double amount) {
        if (isAlive()) {
            health.heal(amount);
        }
    }

    /** Returns the image used for this enemy and its death silhouette. */
    public Sprite getSprite() {
        return sprite;
    }

    /** Returns the current hit points. */
    public int getHp() {
        return (int) Math.ceil(health.hp());
    }

    /** Returns the hit points at spawn. */
    public int getMaxHp() {
        return (int) Math.ceil(health.maximum());
    }

    /** Returns fractional health for combat calculations. */
    public double getExactHp() {
        return health.hp();
    }

    /** Returns fractional maximum health for healing and splitting. */
    public double getExactMaxHp() {
        return health.maximum();
    }

    /** Returns the walking speed in tiles per second. */
    public double getSpeed() {
        return speed;
    }

    /** Applies the stronger slow and restarts its timer. */
    public void applyEffect(StatusEffect incoming) {
        if (isTargetable() && !isImmune(Control.SLOW)) {
            status.slow(incoming, usesCampaignSlow());
        }
    }

    /** Returns whether the current form or phase resists a movement effect. */
    public boolean isImmune(Control control) {
        return false;
    }

    /** Immobilizes this enemy for the longest remaining freeze. */
    public void freeze(double seconds) {
        if (isTargetable() && !isImmune(Control.FREEZE)) {
            status.stop(seconds);
        }
    }

    /** Immobilizes this enemy for the longest remaining stun. */
    public void stun(double seconds) {
        if (isTargetable() && !isImmune(Control.STUN)) {
            status.stop(seconds);
        }
    }

    /** Returns walking speed after movement effects. */
    public double getCurrentSpeed() {
        return getSpeed() * status.speedFactor();
    }

    protected boolean usesCampaignSlow() {
        return true;
    }

    protected void clearMovementEffects() {
        status.clearMovement();
        cancelPush();
    }

    /** Returns the gold awarded for defeating the enemy. */
    public int getReward() {
        return reward;
    }

    /** Reports whether this enemy was summoned by the Warden. */
    public boolean isSummoned() {
        return false;
    }

    /** Returns the table gold counted toward the kill score. */
    public int getScoreGold() {
        return reward;
    }

    /** Returns the number of lives an escape costs. */
    public int getLivesCost() {
        return livesCost;
    }
}
