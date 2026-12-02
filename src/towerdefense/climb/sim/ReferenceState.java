/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Installs each legal reference tower through countdown purchase operations.
 */
package towerdefense.climb.sim;

import java.util.ArrayList;
import java.util.List;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.GameException;
import static towerdefense.entity.tower.TowerType.*;

final class ReferenceState {
    private final TowerType first;
    private final TowerType second;
    private final int level;
    private final Mastery mastery;

    ReferenceState(TowerType first, int level, Mastery mastery, TowerType second) {
        this.first = first;
        this.second = second;
        this.level = level;
        this.mastery = mastery;
    }

    static List<ReferenceState> all() {
        List<ReferenceState> states = new ArrayList<>();
        for (TowerType type : TowerType.values()) {
            if (!type.isClimbBase()) continue;
            for (int i = 1; i <= 3; i++) states.add(new ReferenceState(type, i, null, null));
            for (Mastery m : Mastery.values()) {
                if (m.getType() == type) states.add(new ReferenceState(type, 3, m, null));
            }
        }
        states.add(new ReferenceState(BALLISTA, 3, null, TESLA_COIL));
        states.add(new ReferenceState(BALLISTA, 3, null, BOMBARD));
        states.add(new ReferenceState(TESLA_COIL, 3, null, VENOM_SPIRE));
        states.add(new ReferenceState(CHILL_BEACON, 3, null, BOMBARD));
        states.add(new ReferenceState(CHILL_BEACON, 3, null, VENOM_SPIRE));
        for (ReferenceState state : new ArrayList<>(states)) {
            if (state.second == null && state.level == 3 && state.first != WAR_BANNER) {
                states.add(new ReferenceState(state.first, 3, state.mastery, WAR_BANNER));
            }
        }
        return states;
    }

    static Tower place(World world, TowerType type, int col, int level) throws GameException {
        Tower tower = world.placeTower(type, col, 4);
        while (tower.getLevel() < level) world.upgradeTower(tower);
        return tower;
    }

    Tower install(World world) throws GameException {
        Tower tower = place(world, first, 9, level);
        if (mastery != null) world.masterTower(tower, mastery);
        if (second == null) return tower;
        return world.fuseTowers(tower, place(world, second, 8, 3));
    }
}
