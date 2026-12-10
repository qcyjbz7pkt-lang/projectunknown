package com.projectunknown.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.input.InputWithModifiers;
import net.minecraft.network.chat.Component;

import java.util.function.BooleanSupplier;

/** A flat, dark button that replaces the vanilla stone look. */
class TerminalButton extends AbstractButton {
    private final Runnable action;
    private final BooleanSupplier selected;

    TerminalButton(int x, int y, int width, int height, String label, BooleanSupplier selected, Runnable action) {
        super(x, y, width, height, Component.literal(label));
        this.selected = selected;
        this.action = action;
    }

    @Override
    public void onPress(InputWithModifiers input) {
        action.run();
    }

    @Override
    protected void renderContents(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        boolean active = selected.getAsBoolean();
        int background = active ? 0xFF2A1838 : isHoveredOrFocused() ? 0xFF1E1E28 : 0xFF121218;
        g.fill(getX(), getY(), getX() + width, getY() + height, background);
        if (active) g.fill(getX(), getY(), getX() + 2, getY() + height, 0xFFC0304A);
        g.drawString(Minecraft.getInstance().font, getMessage(), getX() + 7, getY() + (height - 8) / 2,
                active ? 0xFFFFFFFF : 0xFF9A9AA8, false);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        defaultButtonNarrationText(output);
    }
}
