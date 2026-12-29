package com.neighborsbear.forgedtofit.client;

import com.neighborsbear.forgedtofit.item.SheathContents;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;

/** The blades in a sheath, one of each kind with how many there are, and a frame around the chosen kind. */
record SheathTooltip(SheathContents contents) implements ClientTooltipComponent {
    private static final int COLUMNS = 6;
    private static final int CELL = 20;

    @Override
    public int getHeight() {
        return Math.ceilDiv(this.contents.entries().size(), COLUMNS) * CELL + 2;
    }

    @Override
    public int getWidth(Font font) {
        return Math.min(COLUMNS, this.contents.entries().size()) * CELL;
    }

    @Override
    public void renderImage(Font font, int left, int top, GuiGraphics graphics) {
        for (int i = 0; i < this.contents.entries().size(); i++) {
            SheathContents.Entry entry = this.contents.entries().get(i);
            int x = left + i % COLUMNS * CELL;
            int y = top + i / COLUMNS * CELL;
            graphics.fill(x, y, x + CELL - 2, y + CELL - 2, i == this.contents.selected() ? 0x60FFFFFF : 0x20FFFFFF);
            if (i == this.contents.selected()) {
                graphics.renderOutline(x, y, CELL - 2, CELL - 2, 0xFFFFFFFF);
            }
            graphics.renderItem(entry.item(), x + 1, y + 1);
            graphics.renderItemDecorations(font, entry.item(), x + 1, y + 1, entry.count() > 1 ? String.valueOf(entry.count()) : null);
        }
    }
}
