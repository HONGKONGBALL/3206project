/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Navigates the climb's build and tower choices and describes their effects.
 */
package towerdefense.ui;

import java.awt.Point;
import java.awt.event.KeyEvent;
import java.util.List;
import java.util.function.Consumer;
import towerdefense.climb.tower.Mastery;
import towerdefense.core.World;
import towerdefense.entity.tower.TowerType;

/** Keyboard focus and pointer inspection for options on the map. */
final class ClimbMapOptions {
    private final World world;
    private final BuildMenu build;
    private final ClimbTowerMenu tower;
    private final Consumer<String> message;

    ClimbMapOptions(World world, BuildMenu build, ClimbTowerMenu tower, Consumer<String> message) {
        this.world = world;
        this.build = build;
        this.tower = tower;
        this.message = message;
    }

    void inspect(Point tile, MapCursor cursor) {
        cursor.select(tile);
        if (world.getTowerAt(tile.x, tile.y) == null) message.accept("Resume the battle to build.");
    }

    boolean inspectKey(int key, MapCursor cursor) {
        if (cursor.move(key)) return true;
        if (key == KeyEvent.VK_ENTER) {
            inspect(cursor.tile(), cursor);
            return true;
        }
        if (ClimbTowerMenu.Action.fromKey(key) != null || key >= KeyEvent.VK_1 && key <= KeyEvent.VK_6) {
            message.accept("Resume the battle first.");
            return true;
        }
        return false;
    }

    void first() {
        if (build.getTile() != null) build.focus(world.getBuildTypes().get(0));
        else tower.focus(tower.actions().get(0));
        describe(null);
    }

    boolean navigate(int key) {
        boolean building = build.getTile() != null;
        if (!building && tower.getSelected() == null) return false;
        int stride = building ? ClimbMapLayout.buildColumns() : 1;
        int step;
        if (key == KeyEvent.VK_LEFT) step = -1;
        else if (key == KeyEvent.VK_RIGHT) step = 1;
        else if (key == KeyEvent.VK_UP) step = -stride;
        else if (key == KeyEvent.VK_DOWN) step = stride;
        else return false;
        if (building) advance(build, world.getBuildTypes(), step);
        else advance(tower, tower.actions(), step);
        describe(null);
        return true;
    }

    private <E extends Enum<E>> void advance(MapMenu<E> menu, List<E> options, int step) {
        int index = options.indexOf(menu.focus());
        menu.focus(options.get(Math.floorMod(index + step, options.size())));
    }

    void describe(Point pointer) {
        if (build.getTile() != null) {
            TowerType type = build.displayed(pointer);
            if (type != null) message.accept(buildText(type));
        } else if (tower.getSelected() != null) {
            ClimbTowerMenu.Action action = tower.displayed(pointer);
            if (action != null) message.accept(tower.description(action));
        }
    }

    private String buildText(TowerType type) {
        String stats = type.create(build.getTile().x, build.getTile().y, world.getModifier()).getStatsLine();
        int price = world.getBuildCost(type);
        String cost = price > world.getPlayer().getGold() ? "Needs " + price + " gold. " : "";
        return type.getDisplayName() + " · " + cost + stats;
    }

    static String effect(Mastery mastery) {
        return switch (mastery) {
            case SIEGE_BOLT -> "A heavier bolt pierces every enemy on its line.";
            case REPEATER -> "Fires faster, with lighter single-target bolts.";
            case STORM_COIL -> "Lightning hits more enemies and retains more damage per jump.";
            case OVERLOAD -> "One powerful strike stuns its target.";
            case DEEP_FREEZE -> "Periodically freezes enemies throughout the aura.";
            case BRITTLE -> "Enemies inside the aura take more damage.";
            case NAPALM -> "Shells leave a damaging fire patch.";
            case CLUSTER -> "Three overlapping blasts strike along the lane.";
            case PLAGUE -> "A dying poisoned enemy spreads its dose to neighbours.";
            case CORROSION -> "Stronger poison removes armor and prevents shield refill.";
            case WAR_DRUMS -> "Nearby towers gain extra range.";
            case TITHE -> "Kills by nearby towers pay extra gold.";
        };
    }
}
