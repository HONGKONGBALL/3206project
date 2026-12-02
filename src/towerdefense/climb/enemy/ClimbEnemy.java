/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Shares lane, scaling and spawn rules across climb forms.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.WaveStats;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.enemy.Enemy;
import towerdefense.map.PathRoute;

/** An enemy created from a climb roster entry and its wave's multipliers. */
public abstract class ClimbEnemy extends Enemy {
    private final WaveStats stats;
    private final Form form;
    private boolean summoned;
    private double remainingTime;

    /** Spawns this form at its lane entrance. */
    protected ClimbEnemy(Form form, PathRoute route, WaveStats stats) {
        super(route, stats.hp(form), stats.speed(form), form.getGold(), form.getLives(), form.getSprite());
        this.stats = stats;
        this.form = form;
    }

    /** Advances an individual enemy through the same fixed steps as the world's combat loop. */
    @Override
    public void update(double dt, World world) {
        remainingTime += dt;
        while (isAlive() && remainingTime + GameConfig.TIME_EPSILON >= GameConfig.STEP) {
            remainingTime -= GameConfig.STEP;
            super.update(GameConfig.STEP, world);
        }
    }

    @Override
    protected final boolean turnsWithPath() {
        return false;
    }

    @Override
    protected final boolean fitsBarsToSprite() {
        return true;
    }

    /** Returns the roster entry for this enemy. */
    public Form getForm() {
        return form;
    }

    /** Returns whether this form is a boss. */
    @Override
    public boolean isBoss() {
        return form.isBoss();
    }

    /** Reports the origin of the spawn for gold and score accounting. */
    @Override
    public boolean isSummoned() {
        return summoned;
    }

    /** Returns the bounty for a scheduled or split enemy. */
    @Override
    public int getReward() {
        return summoned ? 0 : super.getReward();
    }

    /** Returns the kill score basis for a regular, split or summoned spawn. */
    @Override
    public int getScoreGold() {
        return getReward();
    }

    @Override
    protected boolean usesCampaignSlow() {
        return false;
    }

    @Override
    protected double championHp() {
        return stats.hp(form, ClimbConfig.CHAMPION_HP);
    }

    @Override
    protected double afterArmor(double amount) {
        return Math.max(GameConfig.MIN_ARMORED_DAMAGE, amount - armor());
    }

    protected double armor() {
        return 0;
    }

    protected void spawnPair(World world, Form childForm, double hp, boolean summon) {
        for (int i = 0; i < ClimbConfig.CHILD_COUNT; i++) {
            ClimbEnemy child = childForm.create(getRoute(), stats);
            child.startBeside(this);
            child.setSpawnHp(hp);
            child.summoned = summon;
            world.queueEnemy(child);
        }
    }

    protected double childHp(Form child) {
        return stats.hp(child);
    }
}
