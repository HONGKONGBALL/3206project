/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Exercises climb controls and fixed-size Swing layouts on the EDT.
 */
package towerdefense.ui;

import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Graphics2D;
import java.awt.KeyboardFocusManager;
import java.awt.Point;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashSet;
import java.util.List;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import towerdefense.audio.MusicPlayer;
import towerdefense.audio.RecordingMusic;
import towerdefense.climb.ClimbConfig.Form;
import towerdefense.climb.ClimbConfig.Act;
import towerdefense.climb.run.ClimbRun;
import towerdefense.climb.run.Difficulty;
import towerdefense.core.GameConfig;
import towerdefense.core.GameLoop;
import towerdefense.core.GameState;
import towerdefense.core.Modifier;
import towerdefense.core.SpawnGroup;
import towerdefense.core.World;
import towerdefense.entity.Sprite;
import towerdefense.entity.enemy.EnemyFactory;
import towerdefense.entity.tower.TowerType;
import towerdefense.io.ClimbHighScoreStore;
import towerdefense.io.MapLoader;
import towerdefense.map.GameMap;

/** Off-screen control and painting fixtures for the climb at its shipped resolution. */
public final class ClimbUiChecks {
    private static final List<TowerType> SIX = List.of(TowerType.BALLISTA, TowerType.TESLA_COIL,
            TowerType.CHILL_BEACON, TowerType.BOMBARD, TowerType.VENOM_SPIRE, TowerType.WAR_BANNER);

    private ClimbUiChecks() { }

    /** Runs the standalone regression checks. */
    public static void main(String[] args) throws Exception {
        Sprite.loadAll(new File(GameConfig.SPRITE_DIR));
        run();
    }

    /** Dispatches actual map and choice bindings on the Swing event thread. */
    public static void run() throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            try {
                ClimbStageChecks.run();
                keyboardFusion();
                BattleInteractionChecks.run();
                RestartChecks.run();
                BattleQuoteChecks.run();
                musicTransitions();
                towerdefense.audio.ClimbMusicChecks.run();
                towerdefense.audio.MusicCodecChecks.run();
                ClimbResultChecks.run();
                previewTraversal();
                previewLanes();
                edgeBuilds();
                trapInputs();
                choices();
                recordName();
            } catch (Exception e) {
                throw new AssertionError(e);
            }
        });
        MusicOverlapChecks.run();
        RecordingMusic.checkPageBridge();
        ClimbPointerChecks.run();
        assert MusicPlayer.realLoopsStarted() == 0 : "checks played real audio";
        System.out.println("C91 PASS");
    }

    private static void keyboardFusion() throws Exception {
        ClimbRun run = new ClimbRun(Difficulty.KNIGHT, 0);
        int slot = 0;
        while (!run.getDoors().get(slot).getMapName().equals("Mill Stream")) slot++;
        World world = run.enterDoor(slot);
        world.getPlayer().earn(465 - world.getPlayer().getGold());
        SidePanel side = new SidePanel(world, MusicPlayer.silent(new File("assets/music")), run);
        GamePanel panel = new GamePanel(world, side, run);
        panel.setSize(800, 480);
        GameLoop loop = new GameLoop(world, panel::repaint, run.getCommands());
        assert panel.cursorTile().equals(new Point(0, 1));
        press(panel, KeyEvent.VK_DOWN, KeyEvent.VK_ENTER, KeyEvent.VK_1);
        loop.stepWorld();
        press(panel, KeyEvent.VK_RIGHT, KeyEvent.VK_ENTER, KeyEvent.VK_2);
        loop.stepWorld();
        press(panel, KeyEvent.VK_ENTER, KeyEvent.VK_U, KeyEvent.VK_U, KeyEvent.VK_ESCAPE);
        loop.stepWorld();
        press(panel, KeyEvent.VK_LEFT, KeyEvent.VK_ENTER, KeyEvent.VK_U, KeyEvent.VK_U, KeyEvent.VK_ESCAPE);
        loop.stepWorld();
        assert world.getPlayer().getGold() == 60;
        press(panel, KeyEvent.VK_ENTER, KeyEvent.VK_M, KeyEvent.VK_RIGHT, KeyEvent.VK_ENTER);
        paint(panel, 800, 480);
        assert world.getTowers().size() == 2;
        press(panel, KeyEvent.VK_ENTER);
        loop.stepWorld();
        assert world.getPlayer().getGold() == 0 && world.getTowerAt(1, 2) == null;
        assert world.getTowerAt(0, 2).getType() == TowerType.RAILGUN;
        assert panel.cursorTile().equals(new Point(0, 2));
    }

    private static void musicTransitions() throws Exception {
        GameMap map = MapLoader.loadClimb(new File("data/maps/climb/mill_stream.txt"));
        World world = World.climb(map, List.of(group(Form.ELDER_TREANT)), Modifier.NONE, 3, 20, false, SIX);
        synchronized (world) {
            assert ClimbMusic.track(Act.GREENWOOD, world).equals("greenwood");
            assert ClimbMusic.track(Act.FROSTPASS, world).equals("frostpass");
            assert ClimbMusic.track(Act.CINDERLANDS, world).equals("cinder");
            assert ClimbMusic.track(Act.SUMMIT, world).equals("boss");
            world.startNextWave();
            assert ClimbMusic.track(Act.GREENWOOD, world).equals("boss");
            world.togglePause();
            assert ClimbMusic.track(Act.GREENWOOD, world).equals("boss");
            world.togglePause();
            world.update(GameConfig.STEP);
            world.damageEnemy(world.getEnemies().get(0), Integer.MAX_VALUE);
            world.update(GameConfig.STEP);
            assert world.getState() == GameState.VICTORY;
            assert ClimbMusic.track(Act.GREENWOOD, world).equals(ClimbMusic.camp());
            assert ClimbMusic.track(Act.SUMMIT, world).equals(ClimbMusic.camp());
        }
        GameMap gate = MapLoader.loadClimb(new File("data/maps/climb/spire_gate.txt"));
        World summit = World.climb(gate, List.of(group(Form.SPIRE_WARDEN)), Modifier.NONE, 10, 20, false, SIX);
        synchronized (summit) {
            summit.startNextWave();
            assert ClimbMusic.track(Act.SUMMIT, summit).equals("boss");
            while (summit.getState() == GameState.WAVE) summit.update(GameConfig.STEP);
            assert summit.getState() == GameState.GAME_OVER;
            assert ClimbMusic.track(Act.SUMMIT, summit).equals(ClimbMusic.camp());
        }
    }

    static void press(GamePanel panel, int... keys) {
        for (int code : keys) {
            KeyEvent event = new KeyEvent(panel, KeyEvent.KEY_PRESSED, 0, 0, code, KeyEvent.CHAR_UNDEFINED);
            KeyboardFocusManager keyboard = KeyboardFocusManager.getCurrentKeyboardFocusManager();
            keyboard.redispatchEvent(panel, event);
            keyboard.redispatchEvent(panel, new KeyEvent(panel, KeyEvent.KEY_RELEASED, 0, 0, code, KeyEvent.CHAR_UNDEFINED));
        }
    }

    private static void previewLanes() throws Exception {
        GameMap map = MapLoader.loadClimb(new File("data/maps/climb/twin_passes.txt"));
        var lanes = map.getLanes();
        var factory = new EnemyFactory(lanes, Modifier.NONE, 0);
        for (int wave = 1; wave <= 3; wave++) {
            for (Form type : List.of(Form.GOBLIN, Form.ELDER_TREANT)) {
                SpawnGroup group = new SpawnGroup(wave, type, 4, .5, 0, 1, false);
                for (int g = 0; g < 2; g++) {
                    var marks = new LinkedHashSet<String>();
                    for (int i = 0; i < group.getCount(); i++) {
                        int lane = lanes.indexOf(factory.create(group, i, g).getRoute());
                        int expected = wave <= 2 ? wave - 1 : (i + g) % 2;
                        assert lane == (type.isBoss() ? 0 : expected);
                        marks.add(Integer.toString(lane + 1));
                    }
                    assert WavePreview.laneLabel(group, g, lanes).equals("Lane " + String.join("/", marks));
                }
            }
        }

        var forkLanes = MapLoader.loadClimb(new File("data/maps/climb/caldera_fork.txt")).getLanes();
        var forkFactory = new EnemyFactory(forkLanes, Modifier.NONE, 0);
        SpawnGroup opening = new SpawnGroup(1, Form.GOBLIN, 4, .5, 0, 1, false);
        for (int i = 0; i < opening.getCount(); i++) {
            assert forkFactory.create(opening, i, 0).getRoute() == forkLanes.get(i % 2);
        }
        assert WavePreview.laneLabel(opening, 0, forkLanes).equals("Lane 1/2");
    }

    private static void previewTraversal() throws Exception {
        GameMap map = MapLoader.loadClimb(new File("data/maps/climb/mill_stream.txt"));
        List<SpawnGroup> groups = List.of(group(Form.GOBLIN), group(Form.DIRE_WOLF), group(Form.SHAMAN));
        World world = World.climb(map, groups, Modifier.NONE, 1, 20, false, SIX);
        ClimbRun run = new ClimbRun(Difficulty.KNIGHT, 0);
        JPanel battle = new JPanel(new BorderLayout());
        SidePanel side = new SidePanel(world, MusicPlayer.silent(new File("assets/music")), run);
        GamePanel mapPanel = new GamePanel(world, side, run);
        battle.add(mapPanel, BorderLayout.CENTER);
        battle.add(side, BorderLayout.EAST);
        side.connectControls(mapPanel, won -> {});
        side.connectPreview(battle);
        paint(battle, 1000, 480);
        JTextArea message = null;
        WavePreview preview = null;
        for (Component item : side.getComponents()) {
            if (item instanceof JTextArea) message = (JTextArea) item;
            if (item instanceof WavePreview) preview = (WavePreview) item;
        }
        assert message != null && preview != null;
        String initial = message.getText();
        key(battle, "TAB"); assert message.getText().startsWith("Goblin");
        key(battle, "TAB"); assert message.getText().startsWith("Dire Wolf");
        key(battle, "TAB"); assert message.getText().startsWith("Shaman");
        key(battle, "TAB"); assert message.getText().equals(initial);
        key(battle, "shift TAB"); assert message.getText().startsWith("Shaman");
        key(battle, "shift TAB"); assert message.getText().startsWith("Dire Wolf");
        key(battle, "shift TAB"); assert message.getText().startsWith("Goblin");
        key(battle, "shift TAB"); assert message.getText().equals(initial);
        key(battle, "TAB"); key(preview, "ESCAPE"); assert message.getText().equals(initial);
        side.removeNotify();
    }

    private static SpawnGroup group(Form form) {
        return new SpawnGroup(1, form, 1, 1, 0, 1, false);
    }

    static void key(JComponent panel, String stroke) {
        panel.getActionForKeyStroke(KeyStroke.getKeyStroke(stroke)).actionPerformed(new ActionEvent(panel, 0, stroke));
    }

    private static void trapInputs() throws Exception {
        GameMap map = MapLoader.loadClimb(new File("data/maps/climb/spire_gate.txt"));
        var waiting = new SpawnGroup(4, Form.GOBLIN, 1, 0, 120, 10, false);
        ClimbRun run = ClimbRun.standalone(Difficulty.KNIGHT, 0, 10, map, List.of(waiting), List.of());
        World world = run.getWorld();
        for (int wave = 1; wave <= 4; wave++) {
            world.startNextWave();
            world.update(GameConfig.STEP);
        }
        var side = new SidePanel(world, MusicPlayer.silent(new File("assets/music")), run);
        var panel = new GamePanel(world, side, run);
        // Click the west portcullis, then move the cursor to the rune below the keep.
        double tile = map.tilePixels();
        panel.dispatchEvent(new java.awt.event.MouseEvent(panel, java.awt.event.MouseEvent.MOUSE_PRESSED,
                0, 0, (int) (3.5 * tile), (int) (9.5 * tile), 1, false, java.awt.event.MouseEvent.BUTTON1));
        for (int col = 3; col < 15; col++) press(panel, KeyEvent.VK_RIGHT);
        press(panel, KeyEvent.VK_UP);
        press(panel, KeyEvent.VK_ENTER);
        world.update(GameConfig.STEP);
        var traps = run.getCommands().getHistory().stream()
                .filter(record -> record.getAction() == towerdefense.climb.run.CommandAction.TRAP).toList();
        assert traps.size() == 2 && traps.get(0).getArguments().equals(List.of("3", "9"));
        assert traps.get(1).getArguments().equals(List.of("15", "8"));
        side.removeNotify();
    }

    private static void edgeBuilds() throws Exception {
        for (String name : List.of("mill_stream", "old_crossroads", "frozen_lake", "twin_passes",
                "lava_switchback", "caldera_fork", "spire_gate")) {
            GameMap map = MapLoader.loadClimb(new File("data/maps/climb/" + name + ".txt"));
            World world = World.climb(map, List.of(), Modifier.NONE, 1, 20, false, SIX);
            if (name.equals("spire_gate")) {
                ClimbRun run = new ClimbRun(Difficulty.KNIGHT, 0);
                SidePanel side = new SidePanel(world, MusicPlayer.silent(new File("assets/music")), run);
                GamePanel panel = new GamePanel(world, side, run);
                panel.dispatchEvent(new java.awt.event.MouseEvent(panel, java.awt.event.MouseEvent.MOUSE_PRESSED,
                        0, 0, 400, 240, 1, false, java.awt.event.MouseEvent.BUTTON1));
                // The panel centre falls on the south approach on the scaled summit map.
                assert panel.cursorTile().equals(new Point(map.cols() / 2, map.rows() / 2));
                side.removeNotify();
            }
            synchronized (world) { checkCorners(world); }
        }
    }

    private static void checkCorners(World world) {
        BuildMenu menu = new BuildMenu(world);
        for (int x : List.of(0, world.getMap().cols() - 1)) {
            for (int y : List.of(0, world.getMap().rows() - 1)) {
                Point corner = new Point(x, y);
                checkOptions(menu, corner, world.getMap().scale());
                Point nearest = null;
                double gap = Double.POSITIVE_INFINITY;
                for (int row = 0; row < world.getMap().rows(); row++) {
                    for (int col = 0; col < world.getMap().cols(); col++) {
                        if (world.canPlace(col, row) && corner.distanceSq(col, row) < gap) {
                            gap = corner.distanceSq(col, row);
                            nearest = new Point(col, row);
                        }
                    }
                }
                checkOptions(menu, nearest, world.getMap().scale());
            }
        }
    }

    private static void checkOptions(BuildMenu menu, Point anchor, double scale) {
        menu.open(anchor);
        java.util.EnumSet<TowerType> seen = java.util.EnumSet.noneOf(TowerType.class);
        for (int y = 0; y < 480; y += 5) {
            for (int x = 0; x < 800; x += 5) {
                TowerType choice = menu.optionAt(new Point((int) (x / scale), (int) (y / scale)));
                if (choice != null) seen.add(choice);
            }
        }
        assert seen.containsAll(SIX);
        BufferedImage image = new BufferedImage(840, 520, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.translate(20, 20);
        g.scale(scale, scale);
        menu.draw(g, 1000, null);
        g.dispose();
        for (int y = 0; y < 520; y++) for (int x = 0; x < 840; x++) {
            if (x < 20 || x >= 820 || y < 20 || y >= 500) assert image.getRGB(x, y) == 0;
        }
    }

    private static void choices() {
        int[] taken = {0};
        RunCard locked = new RunCard(Sprite.SHARD, "Locked", "18 shards", false, () -> taken[0]++);
        RunCard offer = new RunCard(Sprite.SHARD, "Mend", "Restore lives", true, () -> taken[0]++);
        ChoicePanel panel = new ChoicePanel("Camp", "6 shards", List.of(locked, locked, locked, offer));
        panel.action("R", "Reroll", false, () -> taken[0]++);
        panel.action("ENTER", "Continue", true, () -> taken[0]++);
        paint(panel, 1000, 480);
        key(panel, "1");
        key(panel, "R");
        assert taken[0] == 0;
        key(panel, "4");
        key(panel, "ENTER");
        assert taken[0] == 2;
        for (Component card : panel.getComponents()) {
            assert card.getX() >= 0 && card.getX() + card.getWidth() <= panel.getWidth();
        }
    }

    private static void recordName() throws Exception {
        Path root = Files.createTempDirectory("climb-result-");
        Path file = root.resolve("data/climb-scores.txt");
        ClimbRun run = new ClimbRun(Difficulty.KNIGHT, 1);
        World world = run.enterDoor(0);
        world.startNextWave();
        while (world.getState() != GameState.GAME_OVER) world.update(1);
        try {
            RunResultPanel result = new RunResultPanel(run, root.resolve("data/climb-scores.txt").toFile(), () -> {});
            paint(result, 1000, 480);
            int speed = run.getCommands().getSpeedMultiplier();
            boolean music = run.getCommands().isMusicToggled();
            int wave = world.getCurrentWave();
            boolean foundName = false;
            for (Component item : result.getComponents()) {
                if (!(item instanceof JTextField)) continue;
                JTextField field = (JTextField) item;
                foundName = true;
                assert field.isVisible();
                field.setText("UI");
                for (char c : new char[]{'b', ' ', 'f'}) {
                    KeyboardFocusManager.getCurrentKeyboardFocusManager().redispatchEvent(field,
                            new KeyEvent(field, KeyEvent.KEY_PRESSED, 0, 0, KeyEvent.getExtendedKeyCodeForChar(c), c));
                    KeyboardFocusManager.getCurrentKeyboardFocusManager().redispatchEvent(field,
                            new KeyEvent(field, KeyEvent.KEY_TYPED, 0, 0, KeyEvent.VK_UNDEFINED, c));
                }
                KeyboardFocusManager.getCurrentKeyboardFocusManager().redispatchEvent(field,
                        new KeyEvent(field, KeyEvent.KEY_PRESSED, 0, 0, KeyEvent.VK_ESCAPE, KeyEvent.CHAR_UNDEFINED));
                assert field.getText().contains("b f");
                field.postActionEvent();
                assert field.isVisible() && !field.isEditable() && !field.isEnabled();
                field.postActionEvent();
            }
            assert foundName;
            assert new ClimbHighScoreStore(file.toFile()).load().size() == 1;
            assert run.getCommands().getSpeedMultiplier() == speed && run.getCommands().isMusicToggled() == music;
            assert world.getCurrentWave() == wave && world.getState() == GameState.GAME_OVER;
        } finally {
            Files.deleteIfExists(file);
            Files.deleteIfExists(root.resolve("data"));
            Files.deleteIfExists(root);
        }
    }

    static void paint(JPanel panel, int width, int height) {
        panel.setSize(width, height);
        panel.doLayout();
        BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        panel.paint(g);
        g.dispose();
    }
}
