package com.projectunknown.client.gui;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Short in-memory log shown on the dashboard. Not saved to disk yet. */
public final class ActivityLog {
    private static final List<String> ENTRIES = new ArrayList<>();
    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm:ss");

    private ActivityLog() {}

    public static void add(String message) {
        ENTRIES.add(0, LocalTime.now().format(TIME) + "  " + message);
        if (ENTRIES.size() > 20) ENTRIES.remove(ENTRIES.size() - 1);
    }

    public static List<String> entries() {
        return List.copyOf(ENTRIES);
    }

    public static void clear() {
        ENTRIES.clear();
    }
}
