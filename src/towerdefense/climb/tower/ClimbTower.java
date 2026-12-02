/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Tracks a climb tower's specialization, aim and fixed-tick firing clock.
 */
package towerdefense.climb.tower;

import static towerdefense.entity.tower.TowerType.*;
import java.awt.Graphics2D;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import towerdefense.core.GameConfig;
import towerdefense.core.GameState;
import towerdefense.core.Modifier;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.entity.tower.Targeting;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;

/** A climb roster tower or fusion product occupying one build site. */
public final class ClimbTower extends Tower {
    private Mastery mastery;
    private boolean standard;
    private double speedBonus;
    private double rangeBonus;
    private int cooldown;
    private int titheKills;

    /** Records a qualifying paid kill credited to this Tithe mastery. */
    public void creditTitheKill() { titheKills++; }

    /** Returns the lifetime count of Tithe payments earned by this tower. */
    public int getTitheKills() { return titheKills; }
    private Enemy focus;
    private World purchaseWorld;

    /** Constructs a fresh tower on its destination tile. */
    public ClimbTower(int col, int row, TowerType type, Modifier modifier) {
        super(col, row, type, type.stats().interval(), modifier);
    }

    /** Returns the permanent specialization, or null at the base levels. */
    public Mastery getMastery() { return mastery; }

    /** Returns whether this tower carries a fused banner. */
    public boolean isStandard() { return standard; }

    /** Returns whether this tower is a terminal fusion product. */
    public boolean isHybrid() { return standard || getType().isHybrid(); }

    /** Returns the name of the tower or its Standard variant. */
    public String getDisplayName() { return getType().getDisplayName() + (standard ? " Standard" : ""); }

    /** Sets a compatible mastery on an unmastered level-three base tower. */
    public void selectMastery(Mastery choice) {
        if (choice.getType() != getType() || mastery != null || isHybrid()
                || getLevel() != GameConfig.MAX_TOWER_LEVEL) {
            throw new IllegalArgumentException("This tower cannot take that mastery.");
        }
        mastery = choice;
        if (choice == Mastery.DEEP_FREEZE) cooldown = periodTicks();
    }

    /** Checks adjacency, parent levels and the recipe. */
    public static boolean canFuse(ClimbTower selected, Tower partner) {
        if (!(partner instanceof ClimbTower) || !selected.isAlive() || !partner.isAlive()) {
            return false;
        }
        ClimbTower other = (ClimbTower) partner;
        return !selected.isHybrid() && !other.isHybrid()
                && selected.isMaxLevel() && other.isMaxLevel()
                && Math.abs(selected.getCol() - other.getCol()) + Math.abs(selected.getRow() - other.getRow()) == 1
                && FusionRecipe.product(selected.getType(), other.getType()) != null;
    }

    /** Builds the product at the selected site with fresh targeting and carried mastery. */
    public static ClimbTower fusionOf(ClimbTower selected, ClimbTower partner) {
        if (!canFuse(selected, partner)) throw new IllegalArgumentException("These towers cannot fuse.");
        TowerType product = FusionRecipe.product(selected.getType(), partner.getType());
        ClimbTower result = new ClimbTower(selected.getCol(), selected.getRow(), product, selected.getModifier());
        result.inheritFreeze(selected, partner);
        if (product.isClimbBase()) {
            ClimbTower carrier = selected.getType() == WAR_BANNER ? partner : selected;
            while (result.getLevel() < carrier.getLevel()) result.upgrade();
            result.mastery = carrier.mastery;
            if (result.mastery == Mastery.DEEP_FREEZE) result.cooldown = carrier.cooldown;
            result.standard = true;
            result.receiveBanner(ClimbTowerConfig.banner(result.getLevel()), 0);
        }
        return result;
    }

    /** Returns whether this tower has finished its level progression. */
    @Override
    public boolean isMaxLevel() { return isHybrid() || super.isMaxLevel(); }

    /** Requires climb fusions to construct their recipe result on the selected tile. */
    @Override
    public void fuseWith(Tower partner) {
        throw new IllegalStateException("Choose a climb fusion recipe.");
    }

    /** Advances one level on a base tower. */
    @Override
    public void upgrade() {
        if (isMaxLevel()) throw new IllegalStateException("This tower is at its final level.");
        super.upgrade();
    }

    @Override
    protected double rangeAt(int level) { return getType().stats().range(level) + rangeBonus; }

    @Override
    protected int upgradeCostAt(int level) { return getType().stats().upgrade(level); }

    /** Returns the effective outer radius of this tower. */
    @Override
    public double getRange() {
        return effectiveRange(getLevel());
    }

    /** Returns the next level's effective radius. */
    @Override
    public double getNextRange() {
        return effectiveRange(getLevel() + 1);
    }

    private double effectiveRange(int level) {
        if (getType() == WAR_BANNER) return ClimbAuras.bannerRadius(this);
        if (isChill()) return getModifier().auraRadius(getType(), rangeAt(level));
        return getModifier().towerRange(getType(), rangeAt(level));
    }

    Modifier rules() { return getModifier(); }

    boolean isChill() { return getType() == CHILL_BEACON || getType() == FROSTBITE_SPIRE; }

    void receiveBanner(double speed, double range) {
        speedBonus = Math.max(standard ? ClimbTowerConfig.banner(GameConfig.MAX_TOWER_LEVEL) : 0, speed);
        rangeBonus = range;
    }

    private double basePeriod() {
        double period = getType().stats().interval();
        if (mastery == Mastery.SIEGE_BOLT) period = ClimbTowerConfig.SIEGE_INTERVAL;
        if (mastery == Mastery.REPEATER) period = ClimbTowerConfig.REPEATER_INTERVAL;
        if (mastery == Mastery.DEEP_FREEZE) return ClimbTowerConfig.PULSE_INTERVAL;
        return getModifier().towerInterval(getType(), period);
    }

    /** Returns the effective attack or pulse interval in seconds. */
    @Override
    public double getInterval() { return basePeriod() / (1 + attackSpeedBonus()); }

    private double attackSpeedBonus() {
        return mastery == Mastery.DEEP_FREEZE ? 0 : speedBonus;
    }

    private int periodTicks() {
        return BigDecimal.valueOf(basePeriod()).multiply(BigDecimal.valueOf(Math.round(1 / GameConfig.STEP)))
                .divide(BigDecimal.ONE.add(BigDecimal.valueOf(attackSpeedBonus())), 0, RoundingMode.CEILING).intValueExact();
    }

    /** Applies the build-phase or wave-phase clock rule after a purchase. */
    public void resetClock(World world, boolean inWave) {
        purchaseWorld = world;
        ClimbAuras.refreshBanner(world, this);
        if (mastery != Mastery.DEEP_FREEZE) cooldown = inWave ? periodTicks() : 0;
    }

    /** Returns the current shop refund for this installed tower. */
    @Override
    public int getSellValue() {
        if (purchaseWorld == null) return super.getSellValue();
        return purchaseWorld.getTowerAt(getCol(), getRow()) == this ? purchaseWorld.getTowerActions().getRefund(this) : 0;
    }

    /** Returns the outstanding fixed steps until the next shot. */
    public int getCooldownTicks() { return cooldown; }

    /** Returns the enemy the tower currently tracks, including a damaging aura's focus. */
    public Enemy getFocus() { return focus; }

    /** Reports whether this tower offers the climb's four targeting modes. */
    @Override
    public boolean hasTargetModes() {
        return getType() != WAR_BANNER && (getType() != CHILL_BEACON || mastery == Mastery.DEEP_FREEZE && standard)
                && (getType() != VENOM_SPIRE || standard);
    }

    /** Advances the selected mode for a weapon or damaging aura. */
    @Override
    public void cycleTargeting() {
        if (hasTargetModes()) setTargeting(getTargeting().nextClimb());
    }

    /** Returns whether the tower rotates towards an enemy. */
    @Override
    public boolean aimsAtTargets() { return getType().stats().interval() > 0; }

    /** Finds legal candidates and applies the weapon's tie-breaking priorities. */
    public Optional<Enemy> selectTarget(List<Enemy> enemies) {
        List<Enemy> legal = new ArrayList<>();
        double outer = getRange();
        for (Enemy enemy : enemies) {
            double gap = Math.hypot(enemy.getX() - getX(), enemy.getY() - getY());
            if (enemy.isTargetable() && gap >= getType().stats().minimum() && gap <= outer) legal.add(enemy);
        }
        legal.sort(Comparator.comparingInt(Enemy::getSpawnId));
        Targeting mode = getTargeting();
        if (getType() == VENOM_SPIRE && !legal.isEmpty()) {
            double strength = ClimbWeapons.doseRate(this, purchaseWorld);
            legal.removeIf(e -> e.getStatus().getPoisonRate() > strength);
            if (legal.isEmpty()) return Optional.empty();
            double shortest = legal.stream().mapToDouble(e -> e.getStatus().getPoisonLeft()).min().orElseThrow();
            legal.removeIf(e -> e.getStatus().getPoisonLeft() > shortest);
            if (!standard) {
                if (shortest > 0) return Optional.of(legal.get(0));
                mode = Targeting.NEAREST;
            }
        }
        return mode.select(legal, this);
    }

    /** Holds a ready weapon until a legal living target enters range. */
    @Override
    public void update(double dt, World world) {
        if (isFrozen()) return;
        advanceAppearance(dt);
        if (mastery == Mastery.DEEP_FREEZE && world.getState() != GameState.WAVE) return;
        boolean due = cooldown == 0;
        if (!due) cooldown--;
        if (!aimsAtTargets() && !isChill()) return;
        if (world.isOffscreenPlayback() && (!due || !aimsAtTargets() && mastery != Mastery.DEEP_FREEZE)) return;
        focus = selectTarget(world.getEnemies()).orElse(null);
        if (mastery == Mastery.DEEP_FREEZE && due) {
            ClimbAuras.pulse(world, this);
            cooldown = periodTicks() - 1;
        }
        if (!aimsAtTargets() || focus == null) return;
        aimAt(focus);
        if (due) {
            attack(List.of(focus), world);
            recoil();
            cooldown = periodTicks() - 1;
        }
    }

    @Override
    protected void attack(List<Enemy> enemies, World world) {
        ClimbWeapons.fire(this, enemies.get(0), world);
    }

    /** Describes the weapon, effective range and cadence. */
    @Override
    public String getStatsLine() {
        String strength = isChill() || getType() == WAR_BANNER ? ClimbAuras.describe(this) : ClimbWeapons.describe(this);
        if (standard) strength += " · Standard +30% speed · +" + Math.round(100 * ClimbAuras.projectedSpeed(this))
                + "% banner";
        return strength + " · range " + String.format(java.util.Locale.ROOT, "%.2f", getRange())
                + (getInterval() > 0 ? String.format(java.util.Locale.ROOT, " · %.2f s", getInterval()) : "");
    }

    @Override
    protected boolean usesUpgradedSprite() { return mastery != null; }

    @Override
    protected void drawRank(Graphics2D g, int center, int top) {
        if (mastery != null) TowerMarkers.gem(g, center, top + 2, mastery);
        else super.drawRank(g, center, top);
    }

    /** Draws the tower and its frozen, mastery and Standard markers. */
    @Override
    public void render(Graphics2D g) {
        TowerMarkers.rings(g, this);
        super.render(g);
        TowerMarkers.draw(g, this);
    }
}
