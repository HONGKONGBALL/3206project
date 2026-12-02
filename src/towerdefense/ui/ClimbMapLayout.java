/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Sizes the climb's map menus in logical viewport pixels.
 */
package towerdefense.ui;

/** Dimensions shared by keyboard navigation, map-menu painting and hit testing. */
final class ClimbMapLayout {
    private static final int BUILD_COLUMNS = 3;
    private static final int TOWER_WIDTH = 280;
    private static final int ACTION_HEIGHT = 32;

    private ClimbMapLayout() { }

    static int buildColumns() { return BUILD_COLUMNS; }
    static int towerWidth() { return TOWER_WIDTH; }
    static int actionHeight() { return ACTION_HEIGHT; }
}
