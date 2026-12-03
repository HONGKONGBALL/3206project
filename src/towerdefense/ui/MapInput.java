/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Dispatches mouse and keyboard input to the battle map.
 */
package towerdefense.ui;

import java.awt.Component;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Mouse position, selection and keyboard dispatch for one map surface. */
final class MapInput extends MouseAdapter {
    private final GamePanel panel;
    private boolean holdingR;

    MapInput(GamePanel panel, SidePanel side) {
        this.panel = panel;
        panel.addMouseListener(this);
        panel.addMouseMotionListener(this);
        KeyAdapter keys = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent event) {
                int key = event.getKeyCode();
                if (key == KeyEvent.VK_R) {
                    if (!holdingR) panel.handleKey(key);
                    holdingR = true;
                } else if (event.getComponent() == panel) panel.handleKey(key);
            }

            @Override
            public void keyReleased(KeyEvent event) {
                if (event.getKeyCode() == KeyEvent.VK_R) holdingR = false;
            }
        };
        FocusAdapter focus = new FocusAdapter() {
            @Override
            public void focusLost(FocusEvent event) {
                holdingR = false;
            }
        };
        panel.addFocusListener(focus);
        panel.addKeyListener(keys);
        side.addKeyListener(keys);
        side.addFocusListener(focus);
        for (Component control : side.getComponents()) {
            control.addKeyListener(keys);
            control.addFocusListener(focus);
        }
    }

    /** Focuses the map and selects the tile beneath the pointer. */
    @Override
    public void mousePressed(MouseEvent event) {
        if (panel.isShowing()) panel.requestFocusInWindow();
        panel.pointer(event.getPoint());
        panel.handlePress(event);
    }

    /** Updates the placement preview. */
    @Override
    public void mouseMoved(MouseEvent event) { panel.pointer(event.getPoint()); }

    /** Tracks the pointer while the mouse button is held. */
    @Override
    public void mouseDragged(MouseEvent event) {
        panel.pointer(panel.contains(event.getPoint()) ? event.getPoint() : null);
    }

    /** Clears the preview when the mouse leaves the map. */
    @Override
    public void mouseExited(MouseEvent event) { panel.pointer(null); }
}
