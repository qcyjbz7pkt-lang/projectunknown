package com.projectunknown.client.gui;

import com.projectunknown.anomaly.Anomaly;
import com.projectunknown.entity.EntityConfig;
import com.projectunknown.entity.WatcherEntity;
import com.projectunknown.networking.EntityActionPayload;
import com.projectunknown.networking.AnomalyActionPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;

/** The main creator terminal. */
public class CreatorScreen extends Screen {
    private static final int MARGIN = 8;
    private static final int SIDEBAR = 96;
    private static final int HEADER = 24;
    private static final int TEXT = 0xFFD0D0DA;
    private static final int DIM = 0xFF77778A;
    private static final int RED = 0xFFC0304A;
    private static final int PURPLE = 0xFF9A6CD0;

    private static final int ROWS = 4;

    private CreatorTab tab = CreatorTab.DASHBOARD;
    private String selected = "";
    private int page;
    private boolean confirmDelete;
    private String selectedEntity = "";
    private int entityPage;
    private final EventPanel eventPanel = new EventPanel();

    public CreatorScreen() {
        super(Component.literal("Project: UNKNOWN"));
    }

    @Override
    protected void init() {
        int rowHeight = Math.min(20, (height - HEADER - 2 * MARGIN) / CreatorTab.values().length);
        int y = MARGIN + HEADER;
        for (CreatorTab entry : CreatorTab.values()) {
            addRenderableWidget(new TerminalButton(MARGIN, y, SIDEBAR - 4, rowHeight - 2, entry.title,
                    () -> tab == entry, () -> {
                        tab = entry;
                        send("list", "", "");
                        sendEntity("list", "", "");
                        EventPanel.send("list", "", "");
                        refresh();
                    }));
            y += rowHeight;
        }
        if (tab == CreatorTab.ANOMALIES) addAnomalyWidgets();
        if (tab == CreatorTab.ENTITIES) addEntityWidgets();
        if (tab == CreatorTab.EVENTS) {
            int left = MARGIN + SIDEBAR + 8;
            eventPanel.build(this, left, MARGIN + HEADER + 22, width - MARGIN - 8 - left);
        }
    }

    /** Rebuilds the buttons, for example after the server sends new data. */
    public void refresh() {
        rebuildWidgets();
    }

    private void send(String action, String id, String value) {
        ClientPlayNetworking.send(new AnomalyActionPayload(action, id, value));
    }

    private void addAnomalyWidgets() {
        int x = MARGIN + SIDEBAR + 8;
        int w = width - MARGIN - 8 - x;
        int top = MARGIN + HEADER + 22;

        button(x, top, w / 3 - 2, "+ Steps", () -> send("create", "", "footsteps"));
        button(x + w / 3, top, w / 3 - 2, "+ Distort", () -> send("create", "", "distortion"));
        button(x + 2 * (w / 3), top, w / 3, "+ Watcher", () -> send("create", "", "watcher"));

        java.util.List<Anomaly> all = AnomalyCache.list();
        int pages = Math.max(1, (all.size() + ROWS - 1) / ROWS);
        page = Math.min(page, pages - 1);
        for (int i = 0; i < ROWS && page * ROWS + i < all.size(); i++) {
            Anomaly a = all.get(page * ROWS + i);
            String status = !a.enabled ? "OFF" : a.active ? "ACTIVE" : "ON";
            addRenderableWidget(new TerminalButton(x, top + 18 + i * 16, w - 22, 15, a.name + " [" + status + "]",
                    () -> a.id.equals(selected), () -> {
                        selected = a.id;
                        confirmDelete = false;
                        refresh();
                    }));
        }
        if (pages > 1) {
            button(x + w - 20, top + 18, 20, "^", () -> { page = Math.max(0, page - 1); refresh(); });
            button(x + w - 20, top + 66, 20, "v", () -> { page++; refresh(); });
        }

        Anomaly a = selectedAnomaly();
        if (a == null) return;
        int y = top + 86;
        EditBox nameBox = new EditBox(font, x, y, w - 58, 15, Component.literal("Name"));
        nameBox.setMaxLength(40);
        nameBox.setValue(a.name);
        addRenderableWidget(nameBox);
        button(x + w - 54, y, 54, "Rename", () -> send("rename", a.id, nameBox.getValue()));

        y += 18;
        int columns = a.type.equals("watcher") ? 3 : 2;
        button(x, y, w / columns - 2, a.enabled ? "Disable" : "Enable", () -> send("toggle", a.id, ""));
        button(x + w / columns, y, w / columns - 2, "Time: " + a.time, () -> send("time", a.id, ""));
        if (columns == 3) button(x + 2 * (w / 3), y, w / 3, a.entity, () -> send("entity", a.id, ""));

        y += 18;
        int quarter = w / 4;
        button(x, y, quarter - 2, "Range -", () -> send("radius_down", a.id, ""));
        button(x + quarter, y, quarter - 2, "Range +", () -> send("radius_up", a.id, ""));
        button(x + 2 * quarter, y, quarter - 2, "Wait -", () -> send("cooldown_down", a.id, ""));
        button(x + 3 * quarter, y, quarter - 2, "Wait +", () -> send("cooldown_up", a.id, ""));

        y += 18;
        int third = w / 3;
        button(x, y, third - 2, "Move here", () -> send("move", a.id, ""));
        button(x + third, y, third - 2, "Reset", () -> send("reset", a.id, ""));
        button(x + 2 * third, y, third - 2, confirmDelete ? "Sure?" : "Delete", () -> {
            if (confirmDelete) send("delete", a.id, "");
            confirmDelete = !confirmDelete;
            refresh();
        });
    }

    private void sendEntity(String action, String id, String value) {
        ClientPlayNetworking.send(new EntityActionPayload(action, id, value));
    }

    private void addEntityWidgets() {
        int x = MARGIN + SIDEBAR + 8;
        int w = width - MARGIN - 8 - x;
        int top = MARGIN + HEADER + 22;

        button(x, top, w / 2 - 2, "+ New entity", () -> sendEntity("create", "", ""));
        button(x + w / 2, top, w / 2, "Remove spawned", () -> sendEntity("remove_all", "", ""));

        java.util.List<EntityConfig> all = EntityCache.list();
        int pages = Math.max(1, (all.size() + 3 - 1) / 3);
        entityPage = Math.min(entityPage, pages - 1);
        for (int i = 0; i < 3 && entityPage * 3 + i < all.size(); i++) {
            EntityConfig c = all.get(entityPage * 3 + i);
            addRenderableWidget(new TerminalButton(x, top + 18 + i * 16, w - 22, 15, c.name,
                    () -> c.id.equals(selectedEntity), () -> {
                        selectedEntity = c.id;
                        confirmDelete = false;
                        refresh();
                    }));
        }
        if (pages > 1) {
            button(x + w - 20, top + 18, 20, "^", () -> { entityPage = Math.max(0, entityPage - 1); refresh(); });
            button(x + w - 20, top + 50, 20, "v", () -> { entityPage++; refresh(); });
        }

        EntityConfig c = null;
        for (EntityConfig entry : all) {
            if (entry.id.equals(selectedEntity)) c = entry;
        }
        if (c == null) return;
        String id = c.id;
        int y = top + 68;
        EditBox nameBox = new EditBox(font, x, y, w - 58, 15, Component.literal("Name"));
        nameBox.setMaxLength(40);
        nameBox.setValue(c.name);
        addRenderableWidget(nameBox);
        button(x + w - 54, y, 54, "Rename", () -> sendEntity("rename", id, nameBox.getValue()));

        pair(x, y += 18, w, "Look: " + c.look, "look", "Mode: " + c.behaviour, "behaviour", id);
        stepper(x, y += 18, w, "Size " + String.format(java.util.Locale.ROOT, "%.1f", c.scale), "scale",
                "Speed " + String.format(java.util.Locale.ROOT, "%.2f", c.speed), "speed", id);
        stepper(x, y += 18, w, "Hide " + c.vanishDistance, "vanish", "Life " + c.lifetimeSeconds, "life", id);
        y += 18;
        int third = w / 3;
        button(x, y, third - 2, "Spawn", () -> sendEntity("spawn", id, ""));
        button(x + third, y, third - 2, c.sound ? "Sound on" : "Sound off", () -> sendEntity("sound", id, ""));
        button(x + 2 * third, y, third, confirmDelete ? "Sure?" : "Delete", () -> {
            if (confirmDelete) sendEntity("delete", id, "");
            confirmDelete = !confirmDelete;
            refresh();
        });
    }

    private void pair(int x, int y, int w, String left, String leftAction, String right, String rightAction, String id) {
        button(x, y, w / 2 - 2, left, () -> sendEntity(leftAction, id, ""));
        button(x + w / 2, y, w / 2, right, () -> sendEntity(rightAction, id, ""));
    }

    /** Two "label - +" controls on one row. */
    private void stepper(int x, int y, int w, String left, String leftKey, String right, String rightKey, String id) {
        int half = w / 2;
        button(x, y, 14, "-", () -> sendEntity(leftKey + "_down", id, ""));
        button(x + 15, y, half - 32, left, () -> {});
        button(x + half - 16, y, 14, "+", () -> sendEntity(leftKey + "_up", id, ""));
        button(x + half, y, 14, "-", () -> sendEntity(rightKey + "_down", id, ""));
        button(x + half + 15, y, half - 32, right, () -> {});
        button(x + w - 16, y, 14, "+", () -> sendEntity(rightKey + "_up", id, ""));
    }

    void button(int x, int y, int w, String label, Runnable action) {
        button(x, y, w, label, () -> false, action);
    }

    void button(int x, int y, int w, String label, java.util.function.BooleanSupplier highlighted, Runnable action) {
        addRenderableWidget(new TerminalButton(x, y, w, 15, label, highlighted, action));
    }

    EditBox field(int x, int y, int w, String value) {
        EditBox box = new EditBox(font, x, y, w, 15, Component.literal("Value"));
        box.setMaxLength(100);
        box.setValue(value);
        return addRenderableWidget(box);
    }

    private Anomaly selectedAnomaly() {
        for (Anomaly a : AnomalyCache.list()) {
            if (a.id.equals(selected)) return a;
        }
        return null;
    }

    /** Draws everything behind the buttons. Skipping super also skips the vanilla blur. */
    @Override
    public void renderBackground(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, width, height, 0xE6060609);
        g.drawString(font, "PROJECT: UNKNOWN", MARGIN, MARGIN + 3, RED, false);
        g.fill(MARGIN, MARGIN + 16, width - MARGIN, MARGIN + 17, 0xFF3A2250);

        int left = MARGIN + SIDEBAR;
        int top = MARGIN + HEADER;
        g.fill(left, top, width - MARGIN, height - MARGIN, 0xFF0E0E14);

        int x = left + 8;
        int y = top + 8;
        int textWidth = width - MARGIN - x - 8;
        g.drawString(font, tab.title.toUpperCase(java.util.Locale.ROOT), x, y, PURPLE, false);
        y += 14;

        if (tab == CreatorTab.DASHBOARD) {
            drawDashboard(g, x, y, textWidth);
        } else if (tab == CreatorTab.ANOMALIES) {
            Anomaly a = selectedAnomaly();
            if (AnomalyCache.brokenFiles() > 0) {
                g.drawString(font, AnomalyCache.brokenFiles() + " bad file(s)", x + 70, y - 14, RED, false);
            }
            if (a != null) {
                String info = "Range " + a.radius + ", wait " + a.cooldownSeconds + "s, at " + a.x + " " + a.y + " " + a.z;
                g.drawString(font, font.plainSubstrByWidth(info, textWidth), x, MARGIN + HEADER + 180, DIM, false);
            }
        } else if (tab == CreatorTab.EVENTS) {
            // EventPanel draws this page with its widgets.
        } else if (tab == CreatorTab.ENTITIES) {
            // The buttons are the whole page.
        } else {
            y = drawWrapped(g, tab.description, x, y, textWidth, TEXT);
            drawWrapped(g, "OFFLINE: planned for Milestone " + tab.milestone + ".", x, y + 6, textWidth, DIM);
        }
    }

    private void drawDashboard(GuiGraphics g, int x, int y, int textWidth) {
        if (minecraft.level == null || minecraft.player == null) return;
        IntegratedServer server = minecraft.getSingleplayerServer();
        long time = minecraft.level.getDayTime();
        String weather = minecraft.level.isThundering() ? "Thunder" : minecraft.level.isRaining() ? "Rain" : "Clear";

        int loaded = 0;
        for (net.minecraft.world.entity.Entity entity : minecraft.level.entitiesForRendering()) {
            if (entity instanceof WatcherEntity) loaded++;
        }

        String[] lines = {
                "World: " + (server != null ? server.getWorldData().getLevelName() : "Multiplayer server"),
                "Dimension: " + minecraft.level.dimension().identifier(),
                "Position: " + minecraft.player.blockPosition().toShortString(),
                "Day " + (time / 24000) + ", tick " + (time % 24000) + ", " + weather,
                "Anomalies: " + AnomalyCache.list().size() + " (" + AnomalyCache.activeCount() + " active)",
                "Custom entities loaded: " + loaded,
                "Events: " + EventCache.events().size() + " (" + EventCache.running().size() + " running)"
        };
        for (String line : lines) {
            y = drawWrapped(g, line, x, y, textWidth, TEXT);
        }

        y += 6;
        g.drawString(font, "ACTIVITY LOG", x, y, PURPLE, false);
        y += 12;
        java.util.List<String> entries = new java.util.ArrayList<>(EventCache.log());
        entries.addAll(ActivityLog.entries());
        for (String entry : entries) {
            if (y > height - MARGIN - 12) break;
            g.drawString(font, font.plainSubstrByWidth(entry, textWidth), x, y, DIM, false);
            y += 11;
        }
    }

    private int drawWrapped(GuiGraphics g, String text, int x, int y, int textWidth, int color) {
        for (FormattedCharSequence line : font.split(Component.literal(text), textWidth)) {
            g.drawString(font, line, x, y, color, false);
            y += 11;
        }
        return y;
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
