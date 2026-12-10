package com.projectunknown.client.gui;

import com.google.gson.Gson;
import com.projectunknown.event.EventScript;

import java.util.List;

/** The screen's copy of the server's events. */
public final class EventCache {
    private static Snapshot snapshot = new Snapshot();

    private static class Snapshot {
        List<EventScript> events = List.of();
        List<String> running = List.of();
        List<String> log = List.of();
    }

    private EventCache() {}

    public static void update(String json) {
        snapshot = new Gson().fromJson(json, Snapshot.class);
    }

    public static void clear() {
        snapshot = new Snapshot();
    }

    static List<EventScript> events() {
        return snapshot.events;
    }

    static List<String> running() {
        return snapshot.running;
    }

    static List<String> log() {
        return snapshot.log;
    }
}
