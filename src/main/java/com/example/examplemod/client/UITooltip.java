package com.example.examplemod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

import java.util.List;
import java.util.function.Consumer;

/**
 * Custom tooltip styling for mod content.
 * Provides consistent Pink/Black/Gold tooltips replacing vanilla style.
 */
public final class UITooltip {
    private UITooltip() {}

    // ===== TOOLTIP CONSTANTS =====
    public static final int MAX_WIDTH = 280;
    public static final int PADDING = 8;
    public static final int TITLE_SIZE = 13;
    public static final int BODY_SIZE = 12;
    public static final int META_SIZE = 11;
    public static final int LINE_HEIGHT = 10;
    public static final int SHOW_DELAY_TICKS = 6; // 300ms at 20 TPS
    public static final int HIDE_DELAY_TICKS = 2; // 100ms

    // Colors
    public static final int BG_COLOR = 0xFC1A0A1A; // Panel Dark, 98% opacity
    public static final int BORDER_OUTER = UIColor.GOLD_PRIMARY;
    public static final int BORDER_INNER = UIColor.PINK_PRIMARY;
    public static final int TITLE_COLOR = UIColor.GOLD_PRIMARY;
    public static final int BODY_COLOR = UIColor.TEXT_PRIMARY;
    public static final int META_COLOR = UIColor.TEXT_MUTED;
    public static final int RARITY_ICON_COLOR = UIColor.GOLD_PRIMARY;

    /**
     * Render a custom tooltip at the given position.
     * Call from screen's render method or tooltip callback.
     */
    public static void render(GuiGraphics graphics, Font font, int screenWidth, int screenHeight,
                              int mouseX, int mouseY, List<Component> lines,
                              TooltipFlag flag, boolean isModItem) {
        if (lines == null || lines.isEmpty()) return;

        // Calculate tooltip dimensions
        int maxTextWidth = 0;
        for (Component line : lines) {
            int w = font.width(line);
            if (w > maxTextWidth) maxTextWidth = w;
        }
        int tooltipWidth = Math.min(maxTextWidth + PADDING * 2, MAX_WIDTH + PADDING * 2);
        int tooltipHeight = lines.size() * (LINE_HEIGHT + 2) + PADDING * 2;

        // Position (mouse + offset, flip at edges)
        int x = mouseX + 16;
        int y = mouseY + 16;
        if (x + tooltipWidth > screenWidth) x = screenWidth - tooltipWidth - 4;
        if (y + tooltipHeight > screenHeight) y = screenHeight - tooltipHeight - 4;

        // Background
        graphics.fill(x, y, x + tooltipWidth, y + tooltipHeight, BG_COLOR);

        // Outer border (Gold)
        graphics.fill(x, y, x + tooltipWidth, y + 1, BORDER_OUTER);
        graphics.fill(x, y + tooltipHeight - 1, x + tooltipWidth, y + tooltipHeight, BORDER_OUTER);
        graphics.fill(x, y, x + 1, y + tooltipHeight, BORDER_OUTER);
        graphics.fill(x + tooltipWidth - 1, y, x + tooltipWidth, y + tooltipHeight, BORDER_OUTER);

        // Inner border (Pink)
        graphics.fill(x + 1, y + 1, x + tooltipWidth - 1, y + 2, BORDER_INNER);
        graphics.fill(x + 1, y + tooltipHeight - 2, x + tooltipWidth - 1, y + tooltipHeight - 1, BORDER_INNER);
        graphics.fill(x + 1, y + 1, x + 2, y + tooltipHeight - 1, BORDER_INNER);
        graphics.fill(x + tooltipWidth - 2, y + 1, x + tooltipWidth - 1, y + tooltipHeight - 1, BORDER_INNER);

        // Content
        int textX = x + PADDING;
        int textY = y + PADDING;
        for (int i = 0; i < lines.size(); i++) {
            Component line = lines.get(i);
            int color = (i == 0) ? TITLE_COLOR : BODY_COLOR;
            // Check for rarity/metadata lines (heuristic: starts with special chars or known prefixes)
            String text = line.getString();
            if (text.startsWith("§") || text.contains("Rarity") || text.contains("Age") || text.contains("Gain")) {
                color = META_COLOR;
            }
            graphics.drawString(font, line, textX, textY, color, false);
            textY += LINE_HEIGHT + 2;
        }
    }

    /**
     * Build tooltip lines for Age Fruit items.
     * Replaces the default tooltip generation in AgeFruitItem.
     */
    public static void buildFruitTooltip(ItemStack stack, TooltipFlag flag, Consumer<Component> addLine) {
        // This mirrors AgeFruitItem.appendHoverText but with our styling
        // The actual data extraction is done in AgeFruitItem, this just formats
    }

    /**
     * Add a rarity line to tooltip.
     */
    public static void addRarityLine(Consumer<Component> addLine, String rarityName, int rarityColor) {
        Component line = Component.literal("◆ " + rarityName).withStyle(s -> s.withColor(rarityColor));
        addLine.accept(line);
    }

    /**
     * Add a stat line to tooltip (label: value).
     */
    public static void addStatLine(Consumer<Component> addLine, String label, String value, int labelColor, int valueColor) {
        Component line = Component.literal(label + ": ").withStyle(s -> s.withColor(labelColor))
                .append(Component.literal(value).withStyle(s -> s.withColor(valueColor)));
        addLine.accept(line);
    }

    /**
     * Add a simple text line.
     */
    public static void addTextLine(Consumer<Component> addLine, String text, int color) {
        addLine.accept(Component.literal(text).withStyle(s -> s.withColor(color)));
    }

    /**
     * Add a wrapped description line.
     */
    public static void addWrappedLine(Consumer<Component> addLine, String text, int color, int maxWidth, Font font) {
        // Vanilla font.split handles wrapping, but we just add as-is for now
        addLine.accept(Component.literal(text).withStyle(s -> s.withColor(color)));
    }
}