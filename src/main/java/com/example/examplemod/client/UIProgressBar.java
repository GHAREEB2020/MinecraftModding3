package com.example.examplemod.client;

import net.minecraft.client.gui.GuiGraphics;

/**
 * Unified progress bar rendering for HP, Qi, Cultivation, Breakthrough, and Mentor trial progress.
 * Supports animated fill, custom colors, labels, and multiple size presets.
 */
public final class UIProgressBar {
    private UIProgressBar() {}

    /** Compact height (6px) - for tight spaces */
    public static final int HEIGHT_COMPACT = 6;
    /** Standard height (10px) - default for most bars */
    public static final int HEIGHT_STANDARD = 10;
    /** Featured height (16px) - for prominent bars with internal label */
    public static final int HEIGHT_FEATURED = 16;

    /** Standard border width */
    public static final int BORDER_WIDTH = 1;

    /**
     * Draw a progress bar with border, background, fill, and optional label.
     *
     * @param graphics GuiGraphics context
     * @param x Left position
     * @param y Top position
     * @param width Total width including border
     * @param height Bar height (use HEIGHT_* constants)
     * @param value Current value
     * @param max Maximum value
     * @param fillColor Fill color (ARGB)
     * @param backgroundColor Background/track color (ARGB)
     * @param borderColor Border color (ARGB), typically UIColor.GOLD_PRIMARY
     * @param label Optional label to draw right-aligned (e.g., "HP 120/200"), null to skip
     * @param font Minecraft font for label
     * @param labelColor Label color
     */
    public static void draw(GuiGraphics graphics, int x, int y, int width, int height,
                            double value, double max, int fillColor, int backgroundColor,
                            int borderColor, String label, net.minecraft.client.gui.Font font, int labelColor) {
        if (width <= 0 || height <= 0) return;

        // Border (outer)
        graphics.fill(x, y, x + width, y + height, borderColor);

        // Inner content area
        int innerX = x + BORDER_WIDTH;
        int innerY = y + BORDER_WIDTH;
        int innerWidth = width - BORDER_WIDTH * 2;
        int innerHeight = height - BORDER_WIDTH * 2;

        if (innerWidth <= 0 || innerHeight <= 0) return;

        // Background track
        graphics.fill(innerX, innerY, innerX + innerWidth, innerY + innerHeight, backgroundColor);

        // Fill
        if (max > 0 && value > 0) {
            double ratio = Math.min(1.0, value / max);
            int filledWidth = (int) Math.round(innerWidth * ratio);
            if (filledWidth > 0) {
                // Subtract 1 from edges for a slight inset look
                graphics.fill(innerX + 1, innerY + 1, innerX + Math.max(1, filledWidth - 1), innerY + innerHeight - 1, fillColor);
            }
        }

        // Top highlight line (subtle)
        graphics.fill(innerX, innerY, innerX + innerWidth, innerY + 1, 0x44FFFFFF);

        // Label (right-aligned)
        if (label != null && font != null) {
            int labelWidth = font.width(label);
            int labelX = x + width - labelWidth - 4;
            int labelY = y + (height - 8) / 2;
            // Draw label background for readability
            graphics.fill(labelX - 2, labelY - 1, labelX + labelWidth + 2, labelY + 9, 0x88000000);
            graphics.drawString(font, label, labelX, labelY, labelColor, false);
        }
    }

    /**
     * Draw a progress bar with centered label (for featured bars like breakthrough).
     */
    public static void drawCentered(GuiGraphics graphics, int x, int y, int width, int height,
                                    double value, double max, int fillColor, int backgroundColor,
                                    int borderColor, String label, net.minecraft.client.gui.Font font, int labelColor) {
        if (width <= 0 || height <= 0) return;

        graphics.fill(x, y, x + width, y + height, borderColor);

        int innerX = x + BORDER_WIDTH;
        int innerY = y + BORDER_WIDTH;
        int innerWidth = width - BORDER_WIDTH * 2;
        int innerHeight = height - BORDER_WIDTH * 2;

        if (innerWidth <= 0 || innerHeight <= 0) return;

        graphics.fill(innerX, innerY, innerX + innerWidth, innerY + innerHeight, backgroundColor);

        if (max > 0 && value > 0) {
            double ratio = Math.min(1.0, value / max);
            int filledWidth = (int) Math.round(innerWidth * ratio);
            if (filledWidth > 0) {
                graphics.fill(innerX + 1, innerY + 1, innerX + Math.max(1, filledWidth - 1), innerY + innerHeight - 1, fillColor);
            }
        }

        graphics.fill(innerX, innerY, innerX + innerWidth, innerY + 1, 0x44FFFFFF);

        if (label != null && font != null) {
            int labelWidth = font.width(label);
            int labelX = x + (width - labelWidth) / 2;
            int labelY = y + (height - 8) / 2;
            graphics.fill(labelX - 2, labelY - 1, labelX + labelWidth + 2, labelY + 9, 0x88000000);
            graphics.drawString(font, label, labelX, labelY, labelColor, false);
        }
    }

    /**
     * Draw an animated gradient progress bar (for cultivation/breakthrough).
     * Uses multiple fill passes to simulate gradient.
     */
    public static void drawGradient(GuiGraphics graphics, int x, int y, int width, int height,
                                    double value, double max, int startColor, int endColor,
                                    int backgroundColor, int borderColor,
                                    String label, net.minecraft.client.gui.Font font, int labelColor) {
        if (width <= 0 || height <= 0) return;

        graphics.fill(x, y, x + width, y + height, borderColor);

        int innerX = x + BORDER_WIDTH;
        int innerY = y + BORDER_WIDTH;
        int innerWidth = width - BORDER_WIDTH * 2;
        int innerHeight = height - BORDER_WIDTH * 2;

        if (innerWidth <= 0 || innerHeight <= 0) return;

        graphics.fill(innerX, innerY, innerX + innerWidth, innerY + innerHeight, backgroundColor);

        if (max > 0 && value > 0) {
            double ratio = Math.min(1.0, value / max);
            int filledWidth = (int) Math.round(innerWidth * ratio);
            if (filledWidth > 0) {
                // Draw gradient by interpolating color per column (simplified: 4 segments)
                int segments = Math.min(4, filledWidth);
                int segmentWidth = filledWidth / segments;
                for (int i = 0; i < segments; i++) {
                    float t = (float) i / Math.max(1, segments - 1);
                    int color = UIAnimation.lerpColor(startColor, endColor, t);
                    int segX = innerX + i * segmentWidth;
                    int segW = (i == segments - 1) ? (filledWidth - i * segmentWidth) : segmentWidth;
                    graphics.fill(segX + 1, innerY + 1, segX + Math.max(1, segW - 1), innerY + innerHeight - 1, color);
                }
            }
        }

        graphics.fill(innerX, innerY, innerX + innerWidth, innerY + 1, 0x44FFFFFF);

        if (label != null && font != null) {
            int labelWidth = font.width(label);
            int labelX = x + (width - labelWidth) / 2;
            int labelY = y + (height - 8) / 2;
            graphics.fill(labelX - 2, labelY - 1, labelX + labelWidth + 2, labelY + 9, 0x88000000);
            graphics.drawString(font, label, labelX, labelY, labelColor, false);
        }
    }

    /**
     * Preset: HP Bar (Red fill, Gold border)
     */
    public static void drawHP(GuiGraphics graphics, int x, int y, int width, int height,
                              double hp, double maxHp, String label, net.minecraft.client.gui.Font font) {
        draw(graphics, x, y, width, height, hp, maxHp,
                UIColor.HEALTH_RED, 0xFF522F38, UIColor.GOLD_PRIMARY,
                label, font, 0xFFFFE6E4);
    }

    /**
     * Preset: Qi Bar (Cyan fill, Gold border)
     */
    public static void drawQi(GuiGraphics graphics, int x, int y, int width, int height,
                              double qi, double maxQi, String label, net.minecraft.client.gui.Font font) {
        draw(graphics, x, y, width, height, qi, maxQi,
                UIColor.QI_CYAN, 0xFF294D4A, UIColor.GOLD_PRIMARY,
                label, font, 0xFFD6FFF1);
    }

    /**
     * Preset: Cultivation Progress (Gold->Pink gradient, Gold border)
     */
    public static void drawCultivation(GuiGraphics graphics, int x, int y, int width, int height,
                                       double progress, double maxProgress, String label, net.minecraft.client.gui.Font font) {
        drawGradient(graphics, x, y, width, height, progress, maxProgress,
                UIColor.GOLD_PRIMARY, UIColor.PINK_PRIMARY,
                UIColor.GOLD_MUTED, UIColor.GOLD_PRIMARY,
                label, font, UIColor.GOLD_HIGHLIGHT);
    }

    /**
     * Preset: Breakthrough Progress (Pink->Gold gradient, Gold border)
     */
    public static void drawBreakthrough(GuiGraphics graphics, int x, int y, int width, int height,
                                        double progress, double maxProgress, String label, net.minecraft.client.gui.Font font) {
        drawGradient(graphics, x, y, width, height, progress, maxProgress,
                UIColor.PINK_DARK, UIColor.GOLD_PRIMARY,
                UIColor.PINK_DARK, UIColor.GOLD_PRIMARY,
                label, font, UIColor.GOLD_HIGHLIGHT);
    }

    /**
     * Preset: Mentor Trial Progress (Gold fill, Gold border)
     */
    public static void drawMentorTrial(GuiGraphics graphics, int x, int y, int width, int height,
                                       double progress, double target, String label, net.minecraft.client.gui.Font font) {
        draw(graphics, x, y, width, height, progress, target,
                UIColor.GOLD_PRIMARY, 0xFF263B32, UIColor.GOLD_PRIMARY,
                label, font, UIColor.TEXT_PRIMARY);
    }

    /**
     * Preset: Skill XP Bar (Pink fill, Gold Muted border)
     */
    public static void drawSkillXP(GuiGraphics graphics, int x, int y, int width, int height,
                                   double xp, double maxXp, String label, net.minecraft.client.gui.Font font) {
        draw(graphics, x, y, width, height, xp, maxXp,
                UIColor.PINK_PRIMARY, UIColor.PANEL_LIGHT, UIColor.GOLD_MUTED,
                label, font, UIColor.TEXT_SECONDARY);
    }
}