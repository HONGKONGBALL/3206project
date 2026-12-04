/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Highlights eligible grid partners and confirms a quoted fusion.
 */
package towerdefense.ui;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import towerdefense.core.FusionQuote;
import towerdefense.climb.run.CommandAction;
import towerdefense.core.GameConfig;
import towerdefense.core.World;
import towerdefense.entity.tower.Tower;
import towerdefense.exception.GameException;

/** The selection and confirmation steps of a climb fusion. */
final class FusionPicker {
    private static final Rectangle BOX = new Rectangle(80, 110, 640, 240);
    private static final Rectangle CONFIRM = new Rectangle(225, 304, 165, 30);
    private static final Rectangle CANCEL = new Rectangle(410, 304, 165, 30);
    private final World world;
    private final BattleOrders orders;
    private final Consumer<String> message;
    private Tower selected;
    private List<Tower> partners = List.of();
    private final List<FusionQuote> quotes = new ArrayList<>();
    private int index;
    private boolean confirming;

    FusionPicker(World world, BattleOrders orders, Consumer<String> message) {
        this.world = world;
        this.orders = orders;
        this.message = message;
    }

    void open(Tower tower) throws GameException {
        selected = tower;
        partners = world.getTowerActions().fusionPartners(tower);
        quotes.clear();
        for (Tower partner : partners) quotes.add(world.getTowerActions().getFusionQuote(tower, partner));
        index = 0;
        confirming = false;
        message.accept("Choose a highlighted partner or use the arrow keys and Enter.");
    }

    boolean active() { return selected != null; }

    void cancel() {
        selected = null;
        confirming = false;
        quotes.clear();
        partners = List.of();
    }

    void key(int key) {
        if (key == KeyEvent.VK_ESCAPE) cancel();
        else if (key == KeyEvent.VK_ENTER) choose();
        else if (!confirming) {
            if (key == KeyEvent.VK_LEFT || key == KeyEvent.VK_UP) index = Math.floorMod(index - 1, partners.size());
            if (key == KeyEvent.VK_RIGHT || key == KeyEvent.VK_DOWN) index = (index + 1) % partners.size();
        }
    }

    void click(Point pixel) {
        if (confirming) {
            if (CONFIRM.contains(pixel)) choose();
            else if (CANCEL.contains(pixel)) cancel();
            return;
        }
        Point tile = GamePanel.tileAt(pixel);
        for (int i = 0; i < partners.size(); i++) {
            Tower partner = partners.get(i);
            if (tile.x == partner.getCol() && tile.y == partner.getRow()) {
                index = i;
                choose();
                return;
            }
        }
    }

    private void choose() {
        if (!confirming) {
            confirming = true;
            return;
        }
        Tower partner = partners.get(index);
        orders.send(CommandAction.FUSE, "Fusion complete.", selected.getCol(), selected.getRow(),
                partner.getCol(), partner.getRow());
        cancel();
    }

    void draw(Graphics2D g) {
        if (!active()) return;
        int tile = GameConfig.TILE_SIZE;
        g.setFont(HudStyle.labelFont());
        for (int i = 0; i < partners.size(); i++) {
            Tower partner = partners.get(i);
            int x = partner.getCol() * tile;
            int y = partner.getRow() * tile;
            g.setColor(i == index ? Color.YELLOW : Color.CYAN);
            g.drawRect(x + 1, y + 1, tile - 2, tile - 2);
            FusionQuote quote = quotes.get(i);
            String name = quote.getResultType().getDisplayName() + (quote.isStandard() ? " Standard" : "");
            int width = g.getFontMetrics().stringWidth(name) + 6;
            int left = Math.max(0, Math.min(world.getMap().cols() * tile - width, x + (tile - width) / 2));
            int top = y < 16 ? y + tile : y - 16;
            g.setColor(HudStyle.outline());
            g.fillRect(left, top, width, 16);
            g.setColor(i == index ? Color.YELLOW : Color.WHITE);
            g.drawString(name, left + 3, top + 12);
        }
        if (confirming) drawConfirmation(g);
    }

    String confirmationText() { return confirming ? quotes.get(index).getDescription() : ""; }

    private void drawConfirmation(Graphics2D g) {
        g.setColor(HudStyle.outline());
        g.fill(BOX);
        g.setColor(HudStyle.dim());
        g.draw(BOX);
        HudStyle.value(g);
        g.drawString("Confirm fusion", BOX.x + 18, BOX.y + 27);
        g.setFont(HudStyle.labelFont());
        int y = BOX.y + 54;
        for (String paragraph : confirmationText().split("\n")) {
            String line = "";
            for (String word : paragraph.split(" ")) {
                if (g.getFontMetrics().stringWidth(line + " " + word) > BOX.width - 36) {
                    g.drawString(line, BOX.x + 18, y);
                    y += 18;
                    line = "";
                }
                line = line.isEmpty() ? word : line + " " + word;
            }
            g.drawString(line, BOX.x + 18, y);
            y += 23;
        }
        drawButton(g, CONFIRM, "Confirm (Enter)");
        drawButton(g, CANCEL, "Cancel (Esc)");
    }

    private void drawButton(Graphics2D g, Rectangle box, String label) {
        g.setColor(HudStyle.light());
        g.fill(box);
        g.setColor(HudStyle.outline());
        g.drawString(label, box.x + (box.width - g.getFontMetrics().stringWidth(label)) / 2, box.y + 20);
    }
}
