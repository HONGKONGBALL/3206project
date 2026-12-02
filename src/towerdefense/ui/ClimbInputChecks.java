/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Checks which game controls can forward pointer events to an input context.
 */
package towerdefense.ui;

import java.awt.AWTEvent;
import java.awt.Component;
import java.awt.Container;
import java.awt.event.KeyAdapter;
import java.awt.event.MouseEvent;
import java.awt.im.InputContext;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.text.JTextComponent;

/** Observes AWT dispatch using the same mouse event that reaches the browser input context. */
final class ClimbInputChecks {
    private static Component forwarded;
    private static final InputContext CONTEXT = new InputContext() {
        @Override
        public void dispatchEvent(AWTEvent event) { forwarded = (Component) event.getSource(); }
    };

    private ClimbInputChecks() { }

    static InputContext context() { return CONTEXT; }

    static void positiveControl() {
        JPanel host = host();
        JTextField field = new JTextField();
        host.add(field);
        field.enableInputMethods(true);
        assert forwards(field) : "Input context did not receive the control event";
        field.enableInputMethods(false);
        assert !forwards(field);
        NameField name = new NameField();
        host.add(name);
        assert !forwards(name) : "New name editor forwarded a mouse event";
    }

    static void check(Component component) {
        if (component.getParent() == null) {
            JPanel host = host();
            host.add(component);
            try { checkTree(component); }
            finally { host.remove(component); }
        } else {
            checkTree(component);
        }
    }

    private static JPanel host() {
        return new JPanel() {
            @Override
            public InputContext getInputContext() { return CONTEXT; }
        };
    }

    private static void checkTree(Component component) {
        assert component.getInputContext() == CONTEXT;
        if (!(component instanceof JTextComponent)) {
            assert component.getInputMethodRequests() == null : component.getClass().getName();
        }
        assert !forwards(component) : component.getClass().getName();
        if (component instanceof Container container) {
            for (Component child : container.getComponents()) checkTree(child);
        }
    }

    private static boolean forwards(Component component) {
        // AWT consults the input context for mouse events on components that receive keys.
        KeyAdapter keys = new KeyAdapter() {};
        component.addKeyListener(keys);
        forwarded = null;
        try {
            component.dispatchEvent(new MouseEvent(component, MouseEvent.MOUSE_EXITED,
                    0, 0, 0, 0, 0, 0, 0, false, MouseEvent.NOBUTTON));
            return forwarded == component;
        } finally {
            component.removeKeyListener(keys);
        }
    }
}
