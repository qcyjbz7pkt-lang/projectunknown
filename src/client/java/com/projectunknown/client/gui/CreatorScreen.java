package com.projectunknown.client.gui;

import net.minecraft.client.gui.GuiGraphics;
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

    private CreatorTab tab = CreatorTab.DASHBOARD;

    public CreatorScreen() {
        super(Component.literal("Project: UNKNOWN"));
    }

    @Override
    protected void init() {
        int rowHeight = Math.min(20, (height - HEADER - 2 * MARGIN) / CreatorTab.values().length);
        int y = MARGIN + HEADER;
        for (CreatorTab entry : CreatorTab.values()) {
            addRenderableWidget(new TerminalButton(MARGIN, y, SIDEBAR - 4, rowHeight - 2, entry.title,
                    () -> tab == entry, () -> tab = entry));
            y += rowHeight;
        }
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

        String[] lines = {
                "World: " + (server != null ? server.getWorldData().getLevelName() : "Multiplayer server"),
                "Dimension: " + minecraft.level.dimension().identifier(),
                "Position: " + minecraft.player.blockPosition().toShortString(),
                "Day " + (time / 24000) + ", tick " + (time % 24000) + ", " + weather,
                "Events / anomalies / entities: not built yet"
        };
        for (String line : lines) {
            y = drawWrapped(g, line, x, y, textWidth, TEXT);
        }

        y += 6;
        g.drawString(font, "ACTIVITY LOG", x, y, PURPLE, false);
        y += 12;
        for (String entry : ActivityLog.entries()) {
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
