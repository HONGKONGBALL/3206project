/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-02
 * Description: Handles map controls and draws the game, placement preview and results.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.util.function.LongSupplier;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import towerdefense.core.GameConfig;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.CommandAction;
import towerdefense.core.GameState;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.entity.tower.TowerType;
import towerdefense.exception.GameException;
import towerdefense.exception.InvalidPlacementException;

/** The Swing drawing surface for the map area. */
public final class GamePanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final Color MAP_BACKGROUND = new Color(30, 53, 35);
    private final World world;
    private final SidePanel sidePanel;
    private final BuildMenu menu;
    private final ClimbTowerMenu towerMenu;
    private final FusionPicker fusion;
    private final ClimbMapOptions options;
    private final BattleOrders orders;
    private final MapCursor cursor;
    private int lastWave;
    private boolean citadel;
    private Point pointer;
    /** The mouse in panel pixels, before the map scale; the pause overlay is laid out in these. */
    private Point mouse;
    private final BattlePainter painter;

    GamePanel(World world, SidePanel sidePanel, ClimbRun run) {
        this(world, sidePanel, run, System::nanoTime);
    }

    GamePanel(World world, SidePanel sidePanel, ClimbRun run, LongSupplier animationNanos) {
        orders = new BattleOrders(world, run, sidePanel::showMessage);
        cursor = new MapCursor(world.getMap());
        this.world = world;
        this.sidePanel = sidePanel;
        menu = new BuildMenu(world, animationNanos);
        towerMenu = new ClimbTowerMenu(world);
        options = new ClimbMapOptions(world, menu, towerMenu, sidePanel::showMessage);
        fusion = new FusionPicker(world, orders, sidePanel::showMessage);
        painter = new BattlePainter(world, menu, towerMenu, animationNanos);
        setBackground(MAP_BACKGROUND);
        setFocusable(true);
        setPreferredSize(new Dimension(GameConfig.MAP_COLS * GameConfig.TILE_SIZE,
                GameConfig.MAP_ROWS * GameConfig.TILE_SIZE));
        new MapInput(this);
    }

    /** Lets battle cut-ins hold the game loop. */
    void holdWith(java.util.function.LongConsumer hold) {
        painter.holdWith(hold);
    }

    WallBreach breach() {
        return painter.breach();
    }

    void pointer(Point pixel) {
        synchronized (world) {
            double scale = world.getMap().scale();
            mouse = pixel == null ? null : new Point(pixel);
            pointer = pixel == null ? null : new Point((int) Math.floor(pixel.x / scale),
                    (int) Math.floor(pixel.y / scale));
            options.describe(pointer);
            boolean overResume = paused() && mouse != null && PauseMenu.RESUME.bounds(this).contains(mouse);
            int cursorType = overResume ? java.awt.Cursor.HAND_CURSOR : java.awt.Cursor.DEFAULT_CURSOR;
            if (getCursor().getType() != cursorType) setCursor(java.awt.Cursor.getPredefinedCursor(cursorType));
        }
    }

    static Point tileAt(Point pointer) {
        return new Point(Math.floorDiv(pointer.x, GameConfig.TILE_SIZE),
                Math.floorDiv(pointer.y, GameConfig.TILE_SIZE));
    }

    void handlePress(MouseEvent event) {
        if (SwingUtilities.isRightMouseButton(event)) {
            synchronized (world) { closeMenus(); }
        } else if (SwingUtilities.isLeftMouseButton(event)) {
            synchronized (world) {
                checkWaveStart();
                if (!buildingAllowed()) {
                    if (world.getState() == GameState.PAUSED) {
                        if (PauseMenu.RESUME.bounds(this).contains(event.getPoint())) togglePause();
                        else options.inspect(tileAt(pointer), cursor);
                    }
                    return;
                }
                if (fusion.active()) {
                    fusion.click(pointer);
                    return;
                }
                TowerType option = menu.optionAt(pointer);
                ClimbTowerMenu.Action action = towerMenu.optionAt(pointer);
                if (action != null) {
                    useTowerAction(action);
                } else if (option != null) {
                    build(option);
                } else {
                    selectTile(tileAt(pointer));
                }
            }
        }
    }

    void handleKey(int key) {
        if (key == KeyEvent.VK_R) return;
        synchronized (world) {
            checkWaveStart();
            if (paused() && options.inspectKey(key, cursor)) return;
            if (buildingAllowed() && options.navigate(key)) {
                pointer = null;
                return;
            }
            if (buildingAllowed() && key == KeyEvent.VK_ENTER) {
                if (menu.getTile() != null) { build(menu.focus()); return; }
                if (towerMenu.getSelected() != null) { useTowerAction(towerMenu.focus()); return; }
            }
            if (fusion.active() && key != KeyEvent.VK_B && key != KeyEvent.VK_SPACE && key != KeyEvent.VK_F) {
                fusion.key(key);
                return;
            }
            if (buildingAllowed() && towerMenu.getSelected() == null && menu.getTile() == null) {
                if (cursor.move(key)) return;
                if (key == KeyEvent.VK_ENTER) {
                    selectTile(cursor.tile());
                    return;
                }
            }
            if (key == KeyEvent.VK_ESCAPE && (menu.getTile() != null || towerMenu.getSelected() != null)) {
                closeMenus();
                return;
            }
            handleMapKey(key);
        }
    }

    private boolean paused() { return world.getState() == GameState.PAUSED; }

    private void handleMapKey(int key) {
        int index = key - KeyEvent.VK_1;
        if (index >= 0 && index < world.getBuildTypes().size() && buildingAllowed()) {
            if (menu.getTile() == null && pointer != null) openBuildMenu(tileAt(pointer));
            if (menu.getTile() != null) build(world.getBuildTypes().get(index));
        } else if (key == KeyEvent.VK_ESCAPE) togglePause();
        else if (key == KeyEvent.VK_F) sidePanel.toggleSpeed();
        else if (key == KeyEvent.VK_SPACE) startWave();
        else {
            ClimbTowerMenu.Action action = ClimbTowerMenu.Action.fromKey(key);
            if (action != null && buildingAllowed() && towerMenu.getSelected() != null) useTowerAction(action);
        }
    }

    private void checkWaveStart() {
        boolean inner = !world.getMap().traps().isEmpty();
        if (lastWave != world.getCurrentWave() || inner != citadel) {
            citadel = inner;
            closeMenus();
            lastWave = world.getCurrentWave();
        }
    }

    private boolean buildingAllowed() {
        return world.getState() == GameState.BUILD || world.getState() == GameState.WAVE;
    }

    Tower getSelectedTower() {
        return world.getTowerAt(cursor.tile().x, cursor.tile().y);
    }

    void closeMenus() {
        menu.close();
        towerMenu.close();
        fusion.cancel();
    }

    private void selectTile(Point tile) {
        cursor.select(tile);
        if (world.getMap().traps().stream().anyMatch(trap -> trap.contains(tile))) {
            orders.send(CommandAction.TRAP, "Trap triggered.", tile.x, tile.y);
            closeMenus();
            return;
        }
        Tower tower = world.getTowerAt(tile.x, tile.y);
        if (tower == null) {
            openBuildMenu(tile);
        } else {
            menu.close();
            towerMenu.select(tower);
            options.first();
        }
    }

    Point cursorTile() { return cursor.tile(); }

    private void openBuildMenu(Point tile) {
        cursor.select(tile);
        towerMenu.close();
        try {
            world.checkPlacement(tile.x, tile.y);
            menu.open(tile);
            options.first();
        } catch (InvalidPlacementException e) {
            closeMenus();
            painter.reject(tile);
            sidePanel.showMessage(e.getMessage());
        }
    }

    private void build(TowerType type) {
        Point tile = menu.getTile();
        orders.send(CommandAction.BUILD, type.getDisplayName() + " built.", type.name(), tile.x, tile.y);
        closeMenus();
    }

    private void useTowerAction(ClimbTowerMenu.Action action) {
        try {
            towerMenu.handle(action, fusion, orders, sidePanel::showMessage);
        } catch (GameException e) {
            sidePanel.showMessage(e.getMessage());
        }
    }

    void startWave() {
        synchronized (world) {
            if (paused()) sidePanel.showMessage("Resume the battle to call a wave.");
            if (world.getState() == GameState.BUILD) {
                orders.send(CommandAction.CALL, "Wave called.");
                closeMenus();
            }
        }
    }

    void togglePause() {
        synchronized (world) {
            orders.submit(CommandAction.PAUSE, sidePanel::showBuildHint);
            closeMenus();
            setCursor(java.awt.Cursor.getDefaultCursor());
        }
    }

    /** Paints the map, objects and overlays from the same simulation frame. */
    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);
        synchronized (world) {
            checkWaveStart();
            Graphics2D field = (Graphics2D) graphics.create();
            java.awt.geom.AffineTransform screen = field.getTransform();
            field.scale(world.getMap().scale(), world.getMap().scale());
            painter.draw(field, this, pointer);
            if (!buildingAllowed()) {
                java.awt.geom.AffineTransform terrain = field.getTransform();
                field.setTransform(screen);
                painter.drawStateOverlay(field, this, mouse);
                field.setTransform(terrain);
            }
            if (buildingAllowed()) {
                if (!fusion.active()) cursor.draw(field);
                fusion.draw(field);
            }
            else {
                fusion.cancel();
                if (paused()) cursor.draw(field);
            }
            field.dispose();
        }
    }
}
