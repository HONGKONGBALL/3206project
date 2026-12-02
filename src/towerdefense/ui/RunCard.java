/*
 * Name:        TODO
 * Student ID:  TODO
 * Section:     TODO
 * Date:        2026-12-03
 * Description: Presents a numbered run choice and its enabled state.
 */
package towerdefense.ui;

import towerdefense.entity.Sprite;

/** The content and action of one card on a climb choice screen. */
final class RunCard {
    private final Sprite icon;
    private final String title;
    private final String description;
    private final boolean enabled;
    private final Runnable action;

    RunCard(Sprite icon, String title, String description, boolean enabled, Runnable action) {
        this.icon = icon;
        this.title = title;
        this.description = description;
        this.enabled = enabled;
        this.action = action;
    }

    Sprite getIcon() { return icon; }
    String getTitle() { return title; }
    String getDescription() { return description; }
    boolean isEnabled() { return enabled; }
    void choose() { action.run(); }
}
