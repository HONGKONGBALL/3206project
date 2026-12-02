/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Implements the ElderTreant climb form.
 */
package towerdefense.climb.enemy;

import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.ClimbConfig;
import towerdefense.climb.WaveStats;
import towerdefense.core.World;
import towerdefense.core.GameConfig;
import towerdefense.entity.enemy.Control;
import towerdefense.map.PathRoute;

/** The ElderTreant form of the climb roster. */
public final class ElderTreant extends ClimbEnemy {
    /** Spawns this form with its wave statistics. */
    public ElderTreant(PathRoute route, WaveStats stats) {
        super(Form.ELDER_TREANT, route, stats);
    }

    /** Restores health before impacts on each active tick after spawn. */
    @Override
    public void resolveAbility(World world) {
        if (ageTicks() > 0) heal(ClimbConfig.REGEN * GameConfig.STEP);
    }

    /** Resists freezing and knockback. */
    @Override
    public boolean isImmune(Control control) {
        return control == Control.FREEZE || control == Control.KNOCKBACK;
    }
}
