package com.projectunknown.client.gui;

/** Every tab, its description, and the milestone that will build it. */
public enum CreatorTab {
    DASHBOARD("Dashboard", "World status and activity.", 1),
    ANOMALIES("Anomalies", "Create and control anomalies.", 3),
    ENTITIES("Entities", "Configure ARG entities.", 4),
    EVENTS("Event Editor", "Triggers, conditions and actions.", 5),
    CINEMATICS("Cinematics", "Camera paths, effects and timelines.", 6),
    WORLD("World Editor", "Fog, lighting, weather and zones.", 6),
    STRUCTURES("Structures", "Save and place structures.", 7),
    LORE("Lore Manager", "Documents, clues and codes.", 7),
    AUDIO("Audio Manager", "Sounds and audio sequences.", 6),
    SETTINGS("Settings", "Keybinds, permissions and performance.", 8);

    final String title;
    final String description;
    final int milestone;

    CreatorTab(String title, String description, int milestone) {
        this.title = title;
        this.description = description;
        this.milestone = milestone;
    }
}
