package com.example.examplemod.client;

import com.example.examplemod.ExampleMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Premium Cultivation Panel - Imperial Cultivation Interface.
 * Compact, elegant dark panel with refined gold framing and subtle ornamental details.
 * Designed for the Cultivation Profile screen (Cultivation tab).
 */
public final class UICultivationPanel {
    private UICultivationPanel() {}

    // ===== TEXTURE RESOURCES =====
    private static final ResourceLocation PANEL_FRAME =
            new ResourceLocation(ExampleMod.MODID, "textures/gui/cultivation_frame.png");
    private static final ResourceLocation CORNER_ORNAMENT =
            new ResourceLocation(ExampleMod.MODID, "textures/gui/corner_ornament.png");

    // ===== NINE-SLICE CONSTANTS =====
    private static final int FRAME_TEXTURE_SIZE = 256;
    private static final int FRAME_SOURCE_EDGE = 24;
    private static final int ORNAMENT_SIZE = 32;
    private static final int ORNAMENT_TEXTURE_SIZE = 32;

    // ===== LAYOUT CONSTANTS =====
    /** Preferred panel width (GUI scaled coordinates) */
    public static final int PREF_WIDTH = 420;
    /** Preferred panel height (GUI scaled coordinates) */
    public static final int PREF_HEIGHT = 280;
    /** Minimum panel width */
    public static final int MIN_WIDTH = 380;
    /** Minimum panel height */
    public static final int MIN_HEIGHT = 240;
    /** Maximum panel width */
    public static final int MAX_WIDTH = 480;
    /** Maximum panel height */
    public static final int MAX_HEIGHT = 320;

    /** Inner content padding from panel edges */
    public static final int CONTENT_PADDING = 16;
    /** Top content offset (below title bar) */
    public static final int CONTENT_TOP_OFFSET = 44;
    /** Bottom content offset (above close hint) */
    public static final int CONTENT_BOTTOM_OFFSET = 22;

    // ===== ANIMATION =====
    private static long lastAnimationTime = 0;
    private static float ambientPulsePhase = 0f;

    /**
     * Draw the complete cultivation panel with frame, title, and content area.
     *
     * @param graphics GuiGraphics context
     * @param x Left position
     * @param y Top position
     * @param width Panel width
     * @param height Panel height
     * @param titleKey Translation key for main title
     * @param subtitleKey Translation key for subtitle (or null)
     * @param font Minecraft font
     * @param partialTick Partial tick for animation
     */
    public static void drawPanel(GuiGraphics graphics, int x, int y, int width, int height,
                                  String titleKey, String subtitleKey,
                                  Font font, float partialTick) {
        updateAnimations(partialTick);

        // Clamp to valid ranges
        width = Mth.clamp(width, MIN_WIDTH, MAX_WIDTH);
        height = Mth.clamp(height, MIN_HEIGHT, MAX_HEIGHT);

        // 1. Void overlay shadow (depth)
        graphics.fill(x + 3, y + 5, x + width + 3, y + height + 5, 0xA00A050A);

        // 2. Main panel background (Ink Black with subtle purple undertone)
        graphics.fill(x, y, x + width, y + height, UIColor.INK_BLACK);

        // 3. Subtle inner glow at top (catch light)
        graphics.fill(x + 1, y + 1, x + width - 1, y + 2, 0x30E6C300);

        // 4. Refined gold frame (nine-slice, thin)
        drawGoldFrame(graphics, x, y, width, height);

        // 5. Corner ornaments (subtle, elegant)
        drawCornerOrnaments(graphics, x, y, width, height);

        // 6. Title bar area
        drawTitleBar(graphics, x, y, width, titleKey, subtitleKey, font);

        // 7. Title divider (thin gold line)
        int dividerY = y + 36;
        graphics.fill(x + CONTENT_PADDING, dividerY, x + width - CONTENT_PADDING, dividerY + 1, UIColor.IMPERIAL_GOLD);
        // Subtle fade at ends
        graphics.fill(x + CONTENT_PADDING, dividerY + 1, x + CONTENT_PADDING + 20, dividerY + 2, 0x60E6C300);
        graphics.fill(x + width - CONTENT_PADDING - 20, dividerY + 1, x + width - CONTENT_PADDING, dividerY + 2, 0x60E6C300);
    }

    /**
     * Draw the content area background (inside the panel, below title bar).
     */
    public static void drawContentArea(GuiGraphics graphics, int x, int y, int width, int height) {
        int contentX = x + CONTENT_PADDING;
        int contentY = y + CONTENT_TOP_OFFSET;
        int contentWidth = width - CONTENT_PADDING * 2;
        int contentHeight = height - CONTENT_TOP_OFFSET - CONTENT_BOTTOM_OFFSET;

        // Subtle layered background - slightly lighter than panel
        graphics.fill(contentX, contentY, contentX + contentWidth, contentY + contentHeight, 0xE0180C18);

        // Very subtle vertical texture lines (procedural)
        for (int i = 0; i < contentWidth; i += 24) {
            int alpha = 0x08 + (int) (Math.sin(i * 0.25) * 0x06);
            graphics.fill(contentX + i, contentY, contentX + i + 1, contentY + contentHeight,
                    (alpha << 24) | 0x2A102A);
        }
    }

    /**
     * Draw a compact section header with gold accent line.
     */
    public static void drawSectionHeader(GuiGraphics graphics, Font font, String labelKey,
                                         int x, int y, int width, int textColor) {
        String label = net.minecraft.network.chat.Component.translatable(labelKey).getString();
        int labelWidth = font.width(label);

        // Gold accent line on left
        graphics.fill(x, y + 2, x + 3, y + 10, UIColor.IMPERIAL_GOLD);

        // Label text
        graphics.drawString(font, label, x + 7, y + 1, textColor, false);
    }

    /**
     * Draw a key-value pair (label + value) in a compact row.
     */
    public static void drawInfoRow(GuiGraphics graphics, Font font, String labelKey, String value,
                                   int x, int y, int width, int labelColor, int valueColor) {
        String label = net.minecraft.network.chat.Component.translatable(labelKey).getString();
        graphics.drawString(font, label, x, y, labelColor, false);

        int valueWidth = font.width(value);
        int valueX = x + width - valueWidth;
        graphics.drawString(font, value, valueX, y, valueColor, false);
    }

    /**
     * Draw a compact progress bar with label.
     */
    public static void drawProgressBar(GuiGraphics graphics, Font font, String labelKey,
                                       int x, int y, int width, int height,
                                       double current, double max,
                                       int fillColor, int backgroundColor,
                                       int borderColor, int labelColor, int valueColor,
                                       float partialTick) {
        if (width <= 0 || height <= 0) return;

        // Label (left)
        if (labelKey != null) {
            String label = net.minecraft.network.chat.Component.translatable(labelKey).getString();
            graphics.drawString(font, label, x, y - 12, labelColor, false);
        }

        // Value (right)
        if (font != null && max > 0) {
            String value = String.format("%,d / %,d", (long) current, (long) max);
            int valueWidth = font.width(value);
            int valueX = x + width - valueWidth;
            graphics.drawString(font, value, valueX, y - 12, valueColor, false);
        }

        // Bar background
        graphics.fill(x, y, x + width, y + height, borderColor);

        int innerX = x + 1;
        int innerY = y + 1;
        int innerW = width - 2;
        int innerH = height - 2;

        if (innerW <= 0 || innerH <= 0) return;

        graphics.fill(innerX, innerY, innerX + innerW, innerY + innerH, backgroundColor);

        // Fill
        if (max > 0 && current > 0) {
            double ratio = Math.min(1.0, current / max);
            int filledW = (int) Math.round(innerW * ratio);

            // Subtle animated highlight on fill
            if (filledW > 0) {
                // Base fill
                graphics.fill(innerX, innerY, innerX + filledW, innerY + innerH, fillColor);

                // Highlight line at top of fill (animated shimmer)
                float shimmer = (partialTick * 0.3f) % 1.0f;
                int shimmerX = innerX + (int) (filledW * shimmer);
                int shimmerW = Math.min(20, filledW / 4);
                if (shimmerW > 0) {
                    graphics.fill(shimmerX, innerY, shimmerX + shimmerW, innerY + 1, 0x80FFFFFF);
                }
            }
        }

        // Threshold marks (subtle gold)
        for (double threshold : new double[]{0.25, 0.5, 0.75}) {
            int markX = x + (int) (width * threshold);
            graphics.fill(markX, y, markX + 1, y + height, 0x80E6C300);
        }
    }

    /**
     * Draw a breakthrough progress bar (gold to cinnabar gradient).
     */
    public static void drawBreakthroughBar(GuiGraphics graphics, Font font, String labelKey,
                                           int x, int y, int width, int height,
                                           double progress, double max,
                                           int labelColor, int valueColor) {
        if (width <= 0 || height <= 0) return;

        // Label
        if (labelKey != null) {
            String label = net.minecraft.network.chat.Component.translatable(labelKey).getString();
            graphics.drawString(font, label, x, y - 12, labelColor, false);
        }

        // Percentage value
        if (font != null && max > 0) {
            String value = String.format("%.0f%%", progress / max * 100);
            int valueWidth = font.width(value);
            int valueX = x + width - valueWidth;
            graphics.drawString(font, value, valueX, y - 12, valueColor, false);
        }

        // Bar background
        graphics.fill(x, y, x + width, y + height, UIColor.IMPERIAL_GOLD);

        int innerX = x + 1;
        int innerY = y + 1;
        int innerW = width - 2;
        int innerH = height - 2;

        if (innerW <= 0 || innerH <= 0) return;

        graphics.fill(innerX, innerY, innerX + innerW, innerY + innerH, 0xFF1A0510);

        // Gradient fill (gold -> cinnabar)
        if (max > 0 && progress > 0) {
            double ratio = Math.min(1.0, progress / max);
            int filledW = (int) Math.round(innerW * ratio);

            if (filledW > 0) {
                int segments = Math.min(6, Math.max(1, filledW / 6));
                for (int i = 0; i < segments; i++) {
                    float t = segments > 1 ? (float) i / (segments - 1) : 1f;
                    int color = lerpColor(UIColor.IMPERIAL_GOLD, UIColor.CINNABAR, t);
                    int segX = innerX + (int) (filledW * (i / (float) segments));
                    int segW = (int) (filledW * ((i + 1) / (float) segments)) - (int) (filledW * (i / (float) segments));
                    if (i == segments - 1) segW = filledW - (segX - innerX);
                    graphics.fill(segX, innerY, segX + segW, innerY + innerH, color);
                }
            }
        }
    }

    /**
     * Draw a simple thin divider line.
     */
    public static void drawDivider(GuiGraphics graphics, int x, int y, int width) {
        graphics.fill(x, y, x + width, y + 1, 0x60E6C300);
    }

    /**
     * Draw a compact status badge.
     */
    public static void drawStatusBadge(GuiGraphics graphics, Font font, String text,
                                       int x, int y, int bgColor, int textColor) {
        int textWidth = font.width(text);
        int pad = 6;
        int w = textWidth + pad * 2;
        int h = 12;

        graphics.fill(x, y, x + w, y + h, bgColor);
        graphics.fill(x, y, x + w, y + 1, UIColor.IMPERIAL_GOLD);
        graphics.drawString(font, text, x + pad, y + 2, textColor, false);
    }

    // ===== PRIVATE HELPER METHODS =====

    private static void updateAnimations(float partialTick) {
        long now = System.currentTimeMillis();
        if (lastAnimationTime == 0) {
            lastAnimationTime = now;
        }
        float delta = (now - lastAnimationTime + partialTick * 16.66f) / 1000f;
        lastAnimationTime = now;
        ambientPulsePhase += delta * 1.2f; // Slow ambient pulse
    }

    private static void drawGoldFrame(GuiGraphics graphics, int x, int y, int width, int height) {
        int edge = Math.min(FRAME_SOURCE_EDGE, Math.min(width, height) / 2);
        int midW = width - edge * 2;
        int midH = height - edge * 2;

        int srcEdge = FRAME_SOURCE_EDGE;
        int srcMid = FRAME_TEXTURE_SIZE - srcEdge * 2;

        // Corners
        blit(graphics, PANEL_FRAME, x, y, edge, edge, 0, 0, srcEdge, srcEdge, FRAME_TEXTURE_SIZE, FRAME_TEXTURE_SIZE);
        blit(graphics, PANEL_FRAME, x + width - edge, y, edge, edge, FRAME_TEXTURE_SIZE - srcEdge, 0, srcEdge, srcEdge, FRAME_TEXTURE_SIZE, FRAME_TEXTURE_SIZE);
        blit(graphics, PANEL_FRAME, x, y + height - edge, edge, edge, 0, FRAME_TEXTURE_SIZE - srcEdge, srcEdge, srcEdge, FRAME_TEXTURE_SIZE, FRAME_TEXTURE_SIZE);
        blit(graphics, PANEL_FRAME, x + width - edge, y + height - edge, edge, edge, FRAME_TEXTURE_SIZE - srcEdge, FRAME_TEXTURE_SIZE - srcEdge, srcEdge, srcEdge, FRAME_TEXTURE_SIZE, FRAME_TEXTURE_SIZE);

        // Edges
        if (midW > 0) {
            blit(graphics, PANEL_FRAME, x + edge, y, midW, edge, srcEdge, 0, srcMid, srcEdge, FRAME_TEXTURE_SIZE, FRAME_TEXTURE_SIZE);
            blit(graphics, PANEL_FRAME, x + edge, y + height - edge, midW, edge, srcEdge, FRAME_TEXTURE_SIZE - srcEdge, srcMid, srcEdge, FRAME_TEXTURE_SIZE, FRAME_TEXTURE_SIZE);
        }
        if (midH > 0) {
            blit(graphics, PANEL_FRAME, x, y + edge, edge, midH, 0, srcEdge, srcEdge, srcMid, FRAME_TEXTURE_SIZE, FRAME_TEXTURE_SIZE);
            blit(graphics, PANEL_FRAME, x + width - edge, y + edge, edge, midH, FRAME_TEXTURE_SIZE - srcEdge, srcEdge, srcEdge, srcMid, FRAME_TEXTURE_SIZE, FRAME_TEXTURE_SIZE);
        }

        // Center (very subtle)
        if (midW > 0 && midH > 0) {
            blit(graphics, PANEL_FRAME, x + edge, y + edge, midW, midH, srcEdge, srcEdge, srcMid, srcMid, FRAME_TEXTURE_SIZE, FRAME_TEXTURE_SIZE);
        }
    }

    private static void drawCornerOrnaments(GuiGraphics graphics, int x, int y, int width, int height) {
        int ornamentSize = 16;
        int offset = 4;

        // Top-left
        graphics.blit(CORNER_ORNAMENT, x + offset, y + offset, ornamentSize, ornamentSize,
                0, 0, ORNAMENT_TEXTURE_SIZE, ORNAMENT_TEXTURE_SIZE, ORNAMENT_TEXTURE_SIZE, ORNAMENT_TEXTURE_SIZE);
        // Top-right
        graphics.blit(CORNER_ORNAMENT, x + width - ornamentSize - offset, y + offset, ornamentSize, ornamentSize,
                0, 0, ORNAMENT_TEXTURE_SIZE, ORNAMENT_TEXTURE_SIZE, ORNAMENT_TEXTURE_SIZE, ORNAMENT_TEXTURE_SIZE);
        // Bottom-left
        graphics.blit(CORNER_ORNAMENT, x + offset, y + height - ornamentSize - offset, ornamentSize, ornamentSize,
                0, 0, ORNAMENT_TEXTURE_SIZE, ORNAMENT_TEXTURE_SIZE, ORNAMENT_TEXTURE_SIZE, ORNAMENT_TEXTURE_SIZE);
        // Bottom-right
        graphics.blit(CORNER_ORNAMENT, x + width - ornamentSize - offset, y + height - ornamentSize - offset, ornamentSize, ornamentSize,
                0, 0, ORNAMENT_TEXTURE_SIZE, ORNAMENT_TEXTURE_SIZE, ORNAMENT_TEXTURE_SIZE, ORNAMENT_TEXTURE_SIZE);
    }

    private static void drawTitleBar(GuiGraphics graphics, int x, int y, int width,
                                     String titleKey, String subtitleKey, Font font) {
        String title = net.minecraft.network.chat.Component.translatable(titleKey).getString();

        // Compact letter spacing for title
        StringBuilder spaced = new StringBuilder();
        for (int i = 0; i < title.length(); i++) {
            if (i > 0) spaced.append(" ");
            spaced.append(title.charAt(i));
        }
        String spacedTitle = spaced.toString();

        int titleWidth = font.width(spacedTitle);
        int titleX = x + (width - titleWidth) / 2;
        int titleY = y + 10;

        // Title in Imperial Gold
        graphics.drawString(font, spacedTitle, titleX, titleY, UIColor.IMPERIAL_GOLD, false);

        // Subtitle
        if (subtitleKey != null) {
            String subtitle = net.minecraft.network.chat.Component.translatable(subtitleKey).getString();
            int subWidth = font.width(subtitle);
            int subX = x + (width - subWidth) / 2;
            int subY = titleY + 12;
            graphics.drawString(font, subtitle, subX, subY, UIColor.INK_GRAY, false);
        }
    }

    private static void blit(GuiGraphics graphics, ResourceLocation texture,
                             int x, int y, int w, int h,
                             int u, int v, int uw, int vh,
                             int texW, int texH) {
        if (w <= 0 || h <= 0) return;
        graphics.blit(texture, x, y, w, h, u, v, uw, vh, texW, texH);
    }

    private static int lerpColor(int start, int end, float t) {
        int sr = (start >> 16) & 0xFF;
        int sg = (start >> 8) & 0xFF;
        int sb = start & 0xFF;
        int er = (end >> 16) & 0xFF;
        int eg = (end >> 8) & 0xFF;
        int eb = end & 0xFF;
        int r = (int) (sr + (er - sr) * t);
        int g = (int) (sg + (eg - sg) * t);
        int b = (int) (sb + (eb - sb) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}