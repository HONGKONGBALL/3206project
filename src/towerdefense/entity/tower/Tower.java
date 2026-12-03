/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Handles tower range, attack timing and turret orientation.
 */
package towerdefense.entity.tower;

import towerdefense.io.SavedTower;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.util.ArrayList;
import java.util.List;
import towerdefense.climb.ClimbConfig;
import towerdefense.core.GameConfig;
import towerdefense.core.Modifier;
import towerdefense.core.World;
import towerdefense.entity.GameObject;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.Enemy;

/** A stationary tower whose subclass supplies the attack. */
public abstract class Tower extends GameObject {
    private final int col;
    private final int row;
    private int level = 1;
    private int invested;
    private final TowerType type;
    private final double interval;
    private final Modifier modifier;
    private Targeting targeting = Targeting.FIRST;
    private int frozenTicks;
    private int creationId;
    private double cooldown;
    private double aimAngle;
    private double buildAge;
    private double recoilLeft;

    /** Places a tower with its initial range, firing interval and turret sprite. */
    protected Tower(int col, int row, TowerType type, double interval, Modifier modifier) {
        super(col + 0.5, row + 0.5);
        this.col = col;
        this.row = row;
        this.type = type;
        this.modifier = modifier;
        invested = modifier.buildCost(type, type.getCost());
        this.interval = interval;
    }

    /** Advances the cooldown and attacks if a living enemy is within range. */
    @Override
    public void update(double dt, World world) {
        if (isFrozen()) {
            return;
        }
        cooldown = Math.max(0, cooldown - dt);
        advanceAppearance(dt);
        List<Enemy> inRange = new ArrayList<>();
        for (Enemy enemy : world.getEnemies()) {
            if (enemy.isTargetable() && Math.hypot(enemy.getX() - getX(), enemy.getY() - getY()) <= getRange()) {
                inRange.add(enemy);
            }
        }
        if (inRange.isEmpty()) {
            return;
        }
        if (cooldown <= GameConfig.TIME_EPSILON) {
            attack(inRange, world);
            cooldown = getInterval();
            if (aimsAtTargets()) {
                recoilLeft = GameConfig.RECOIL_TIME;
            }
        } else if (aimsAtTargets()) {
            targeting.select(inRange, this).ifPresent(this::aimAt);
        }
    }

    /** Advances the build and firing animations. */
    protected void advanceAppearance(double dt) {
        buildAge = Math.min(GameConfig.BUILD_POP_TIME, buildAge + dt);
        recoilLeft = Math.max(0, recoilLeft - dt);
    }

    /** Starts the turret recoil animation. */
    protected void recoil() {
        recoilLeft = GameConfig.RECOIL_TIME;
    }

    /** Sets the current target-selection rule. */
    protected void setTargeting(Targeting mode) {
        targeting = mode;
    }

    /** Assigns the next placement or fusion ID at installation. */
    public void assignCreationId(int id) {
        creationId = id;
    }

    /** Returns the placement order on this floor. */
    public int getCreationId() {
        return creationId;
    }

    /** Returns the number of frozen fixed steps remaining. */
    public int getFrozenTicks() {
        return frozenTicks;
    }

    /** Carries both parents' remaining freeze state into the result. */
    protected void inheritFreeze(Tower first, Tower second) {
        frozenTicks = Math.max(first.frozenTicks, second.frozenTicks);
    }

    /** Suspends attacks and aura projection for the longest remaining freeze. */
    public void freeze(double seconds) {
        frozenTicks = Math.max(frozenTicks, ClimbConfig.ticks(seconds));
    }

    /** Advances the freeze clock by one fixed simulation step. */
    public void advanceFreeze() {
        frozenTicks = Math.max(0, frozenTicks - 1);
    }

    /** Returns whether attacks and auras are currently disabled. */
    public boolean isFrozen() {
        return frozenTicks > 0;
    }

    /** Reports whether an aura belonging to this tower can affect its neighbours. */
    public boolean canProjectAura() {
        return isAlive() && !isFrozen();
    }

    /** Performs the tower's attack on the enemies currently in range. */
    protected abstract void attack(List<Enemy> inRange, World world);

    /** Turns the turret towards the selected enemy. */
    protected double aimAt(Enemy enemy) {
        aimAngle = Math.atan2(enemy.getY() - getY(), enemy.getX() - getX());
        return aimAngle;
    }

    /** Returns whether the turret tracks targets and recoils when firing. */
    public boolean aimsAtTargets() {
        return true;
    }

    /** Returns whether the player can change this tower's targeting strategy. */
    public boolean hasTargetModes() { return aimsAtTargets(); }

    /** Returns the selected targeting mode. */
    public Targeting getTargeting() {
        return targeting;
    }

    /** Advances the targeting mode of a directional turret. */
    public void cycleTargeting() {
        if (aimsAtTargets()) {
            targeting = targeting.next();
        }
    }

    /** Draws the platform and tracking turret with their build and recoil offsets. */
    @Override
    public void render(Graphics2D g) {
        double scale = buildScale();
        double recoil = GameConfig.RECOIL_DISTANCE * recoilLeft / GameConfig.RECOIL_TIME;
        type.getBaseSprite().draw(g, getX(), getY(), 0, scale);
        Sprite turret = usesUpgradedSprite() ? type.getEliteTurretSprite() : type.getTurretSprite();
        turret.draw(g, getX() - recoil * Math.cos(aimAngle),
                getY() - recoil * Math.sin(aimAngle), aimAngle, scale);
        int center = (int) Math.round(getX() * GameConfig.TILE_SIZE);
        int top = (row + 1) * GameConfig.TILE_SIZE - 8;
        drawRank(g, center, top);
    }

    /** Selects the upgraded sprite variant. */
    protected boolean usesUpgradedSprite() { return isElite(); }

    /** Draws the rank indicator beneath the tower. */
    protected void drawRank(Graphics2D g, int center, int top) {
        if (isElite()) {
            drawStar(g, center, top + 1);
            return;
        }
        for (int i = 0; i < level; i++) {
            int left = center - (level - 1) * 3 + i * 6 - 2;
            g.setColor(Color.DARK_GRAY);
            g.fillOval(left - 1, top - 1, 6, 6);
            g.setColor(Color.WHITE);
            g.fillOval(left, top, 4, 4);
        }
    }

    private void drawStar(Graphics2D g, int x, int y) {
        Polygon star = new Polygon();
        for (int i = 0; i < 10; i++) {
            double angle = i * Math.PI / 5 - Math.PI / 2;
            int radius = i % 2 == 0 ? 6 : 3;
            star.addPoint(x + (int) Math.round(radius * Math.cos(angle)),
                    y + (int) Math.round(radius * Math.sin(angle)));
        }
        g.setColor(new Color(255, 204, 60));
        g.fillPolygon(star);
        g.setColor(Color.DARK_GRAY);
        g.drawPolygon(star);
    }

    private double buildScale() {
        if (buildAge < GameConfig.BUILD_POP_PEAK_TIME) {
            double progress = buildAge / GameConfig.BUILD_POP_PEAK_TIME;
            return GameConfig.BUILD_START_SCALE + progress * (GameConfig.BUILD_PEAK_SCALE - GameConfig.BUILD_START_SCALE);
        }
        double remaining = (GameConfig.BUILD_POP_TIME - buildAge)
                / (GameConfig.BUILD_POP_TIME - GameConfig.BUILD_POP_PEAK_TIME);
        return 1 + remaining * (GameConfig.BUILD_PEAK_SCALE - 1);
    }

    /** Returns the occupied column. */
    public int getCol() {
        return col;
    }

    /** Returns the occupied row. */
    public int getRow() {
        return row;
    }

    /** Returns the tower's current level. */
    public int getLevel() {
        return level;
    }

    /** Returns the attack range in tiles. */
    public double getRange() {
        return modifier.towerRange(type, rangeAt(level));
    }

    protected abstract double rangeAt(int level);

    /** Returns the preview range for an available upgrade. */
    public double getNextRange() {
        return modifier.towerRange(type, rangeAt(level + 1));
    }

    /** Returns the seconds between attacks. */
    public double getInterval() {
        return modifier.towerInterval(type, interval);
    }

    /** Describes this tower's current attack strength for the HUD. */
    public abstract String getStatsLine();

    protected abstract int upgradeCostAt(int level);

    /** Returns the price of the next upgrade for a tower below maximum level. */
    public int getUpgradeCost() {
        return modifier.upgradeCost(type, upgradeCostAt(level));
    }

    /** Returns whether this tower has reached its final level. */
    public boolean isMaxLevel() {
        return level >= GameConfig.MAX_TOWER_LEVEL;
    }

    /** Returns whether this tower has gained its Elite level through fusion. */
    public boolean isElite() {
        return level == GameConfig.ELITE_LEVEL;
    }

    /** Combines both towers' investments after World approves fusion. */
    public void fuseWith(Tower partner) {
        invested += partner.invested;
        level = GameConfig.ELITE_LEVEL;
    }

    /** Returns the refund based on purchase and upgrade payments. */
    public int getSellValue() {
        return invested * modifier.sellPercent(GameConfig.SELL_REFUND_PERCENT) / 100;
    }

    /** Returns the rules used by this tower. */
    protected Modifier getModifier() {
        return modifier;
    }

    /** Returns the type of this tower. */
    public TowerType getType() {
        return type;
    }

    /** Captures the tower and the remaining time before its next attack. */
    public SavedTower snapshot() {
        return new SavedTower(type.name(), col, row, level, targeting.name(), invested, cooldown);
    }

    /** Rebuilds a tower without charging the player for past purchases. */
    public static Tower fromSave(SavedTower saved, Modifier modifier) {
        Tower tower = TowerType.valueOf(saved.getType()).create(saved.getCol(), saved.getRow(), modifier);
        tower.level = saved.getLevel();
        tower.targeting = Targeting.valueOf(saved.getTargeting());
        tower.invested = saved.getInvested();
        tower.cooldown = saved.getCooldown();
        tower.buildAge = GameConfig.BUILD_POP_TIME;
        return tower;
    }

    /** Records an upgrade after World approves it and collects payment. */
    public void upgrade() {
        invested += getUpgradeCost();
        level++;
    }
}
