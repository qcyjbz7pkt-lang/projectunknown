package com.projectunknown.client.gui;

import com.projectunknown.event.EventScript;
import com.projectunknown.networking.EventActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.components.EditBox;

import java.util.List;

/** The Event Editor tab: a list of events, then an editor for the chosen one. */
final class EventPanel {
    private String selected = "";
    private int page;
    private int step;
    private boolean confirmDelete;

    static void send(String action, String id, String value) {
        ClientPlayNetworking.send(new EventActionPayload(action, id, value));
    }

    void build(CreatorScreen screen, int x, int y, int w) {
        for (EventScript e : EventCache.events()) {
            if (e.id.equals(selected)) {
                editor(screen, e, x, y, w);
                return;
            }
        }
        list(screen, x, y, w);
    }

    private void list(CreatorScreen screen, int x, int y, int w) {
        int third = w / 3;
        screen.button(x, y, third - 2, "+ New", () -> send("create", "", ""));
        screen.button(x + third, y, third - 2, "Stop all", () -> send("stop_all", "", ""));
        screen.button(x + 2 * third, y, third, "Reset", () -> send("reset_progress", "", ""));

        List<EventScript> all = EventCache.events();
        int pages = Math.max(1, (all.size() + 7) / 8);
        page = Math.min(page, pages - 1);
        for (int i = 0; i < 8 && page * 8 + i < all.size(); i++) {
            EventScript e = all.get(page * 8 + i);
            String status = EventCache.running().contains(e.id) ? "RUNNING" : e.enabled ? e.trigger : "OFF";
            screen.button(x, y + 18 + i * 16, w - 22, e.name + " [" + status + "]", () -> {
                selected = e.id;
                step = 0;
                confirmDelete = false;
                screen.refresh();
            });
        }
        if (pages > 1) {
            screen.button(x + w - 20, y + 18, 20, "^", () -> { page = Math.max(0, page - 1); screen.refresh(); });
            screen.button(x + w - 20, y + 34, 20, "v", () -> { page++; screen.refresh(); });
        }
    }

    private void editor(CreatorScreen screen, EventScript e, int x, int y, int w) {
        String id = e.id;
        int third = w / 3;
        step = Math.max(0, Math.min(step, e.steps.size() - 1));

        screen.button(x, y, 34, "Back", () -> { selected = ""; screen.refresh(); });
        EditBox name = screen.field(x + 36, y, w - 82, e.name);
        screen.button(x + w - 44, y, 44, "Save", () -> send("rename", id, name.getValue()));

        y += 16;
        screen.button(x, y, third - 2, e.trigger, () -> send("trigger", id, ""));
        screen.button(x + third, y, third - 2, e.enabled ? "On" : "Off", () -> send("enabled", id, ""));
        screen.button(x + 2 * third, y, third, e.once ? "Once" : "Repeats", () -> send("once", id, ""));

        y += 16;
        int quarter = w / 4;
        screen.button(x, y, quarter - 2, "Here", () -> send("move", id, ""));
        screen.button(x + quarter, y, quarter - 2, "R- " + e.radius, () -> send("radius_down", id, ""));
        screen.button(x + 2 * quarter, y, quarter - 2, "R+", () -> send("radius_up", id, ""));
        screen.button(x + 3 * quarter, y, quarter, "Run", () -> send("run", id, ""));

        y += 16;
        EditBox triggerValue = screen.field(x, y, w - 74, e.triggerValue);
        screen.button(x + w - 72, y, 72, "Set trigger", () -> send("trigger_value", id, triggerValue.getValue()));

        y += 16;
        screen.button(x, y, third - 2, e.time, () -> send("time", id, ""));
        screen.button(x + third, y, third - 2, e.weather, () -> send("weather", id, ""));
        screen.button(x + 2 * third, y, third, confirmDelete ? "Sure?" : "Delete", () -> {
            if (confirmDelete) send("delete", id, "");
            confirmDelete = !confirmDelete;
            screen.refresh();
        });

        // Three steps are visible, following the selected one.
        y += 18;
        int first = Math.max(0, Math.min(step - 1, e.steps.size() - 3));
        for (int i = first; i < Math.min(first + 3, e.steps.size()); i++) {
            int index = i;
            EventScript.Step s = e.steps.get(i);
            screen.button(x, y + (i - first) * 16, w, (i + 1) + ". " + s.type + " " + s.value,
                    () -> index == step, () -> { step = index; screen.refresh(); });
        }

        y += 50;
        screen.button(x, y, third - 2, "Add step", () -> {
            step = e.steps.size();
            send("add_step", id, "");
        });
        screen.button(x + third, y, third - 2, "Remove", () -> send("step_remove", id, "" + step));
        screen.button(x + 2 * third, y, third, "Move up", () -> {
            send("step_up", id, "" + step);
            step = Math.max(0, step - 1);
        });

        if (e.steps.isEmpty()) return;
        EventScript.Step current = e.steps.get(step);
        y += 16;
        screen.button(x, y, 70, current.type, () -> send("step_type", id, "" + step));
        EditBox value = screen.field(x + 72, y, w - 106, current.value);
        screen.button(x + w - 32, y, 32, "Set", () -> send("step_value", id, step + "|" + value.getValue()));
    }
}
