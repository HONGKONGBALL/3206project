/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Stages seeded map and interaction frames on the normal battle surface.
 */
package towerdefense.ui;

import java.awt.BorderLayout;
import java.awt.Point;
import java.awt.event.KeyEvent;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import javax.swing.JPanel;
import towerdefense.audio.MusicPlayer;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.Relic;
import towerdefense.core.GameConfig;
import towerdefense.test.ClimbShotReadability;
import towerdefense.test.ClimbShotWorld;
import towerdefense.core.GameLoop;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;

/** Builds reproducible board compositions on real maps and advances real attacks. */
final class ClimbShotBattle {
    private final ClimbShotGallery gallery;
    private final ClimbRun run;
    private final World original;
    private long clock = 1_000_000_000L;
    private MusicPlayer music;
    private GamePanel panel;
    private SidePanel side;
    private JPanel battle;

    ClimbShotBattle(ClimbShotGallery gallery, ClimbRun run, World original) {
        this.gallery = gallery;
        this.run = run;
        this.original = original;
    }

    void capture(String map) throws Exception {
        String slug = map.toLowerCase(Locale.ROOT).replace(' ', '-');
        World world = ClimbShotWorld.board(run, original);
        synchronized (world) {
            ClimbShotWorld.populate(world, run.getFloor());
            show(world);
            try {
                save("battle-" + slug);
                if (run.getFloor() == 10) {
                    world.togglePause();
                    Tower tower = world.getTowers().get(0);
                    click(new Point(tower.getCol(), tower.getRow()));
                    save("pause");
                    world.togglePause();
                    side.showInventory(run.getDifficulty(), world.getBuildTypes(), List.of(Relic.values()));
                    save("inventory-full");
                }
            } finally { close(); }
        }
        if (run.getFloor() % 3 == 1) {
            World art = ClimbShotWorld.board(run, original);
            synchronized (art) {
                ClimbShotReadability.stage(art, run.getFloor());
                show(art);
                try { save("readability-" + slug); }
                finally { close(); }
            }
        }
        if (run.getFloor() == 1) menus();
    }

    private void show(World world) {
        music = new MusicPlayer(new File(GameConfig.MUSIC_DIR));
        music.setMuted(true);
        side = new SidePanel(world, music, run);
        panel = new GamePanel(world, side, run, () -> clock);
        battle = new JPanel(new BorderLayout());
        battle.add(panel, BorderLayout.CENTER);
        battle.add(side, BorderLayout.EAST);
        side.connectControls(panel, new GameLoop(world, panel::repaint), won -> {});
        side.connectPreview(battle);
    }

    private void close() {
        side.removeNotify();
        music.close();
    }

    private void save(String name) throws IOException {
        clock += 1_000_000_000L;
        side.refresh();
        gallery.save(name, battle);
    }

    private void menus() throws Exception {
        World world = ClimbShotWorld.board(run, original);
        synchronized (world) {
            Tower selected = ClimbShotWorld.fusionParents(world);
            show(world);
            try {
                click(ClimbShotWorld.corner(world));
                panel.handleKey(KeyEvent.VK_DOWN);
                save("build-six-corner");
                panel.handleKey(KeyEvent.VK_ESCAPE);
                click(new Point(selected.getCol(), selected.getRow()));
                panel.handleKey(KeyEvent.VK_DOWN);
                save("tower-level-three");
                panel.handleKey(KeyEvent.VK_M);
                save("fusion-partners");
                panel.handleKey(KeyEvent.VK_ENTER);
                save("fusion-confirm");
            } finally { close(); }
        }
    }

    private void click(Point tile) {
        int size = GameConfig.TILE_SIZE;
        Point pixel = new Point((int) ((tile.x + 0.5) * size), (int) ((tile.y + 0.5) * size));
        panel.pointer(pixel);
        panel.handlePress(new MouseEvent(panel, MouseEvent.MOUSE_PRESSED, 0L, 0, pixel.x, pixel.y,
                pixel.x, pixel.y, 1, false, MouseEvent.BUTTON1));
    }

}
