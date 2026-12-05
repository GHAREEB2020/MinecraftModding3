package com.example.examplemod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;

/**
 * Reusable card and outline rendering with rarity styling support.
 * Provides consistent card backgrounds, borders, and content layout.
 */
public final class UICard {
    private UICard() {}

    // ===== CARD DIMENSIONS =====
    public static final int PADDING = 12;
    public static final int ICON_SIZE_SMALL = 16;
    public static final int ICON_SIZE_MEDIUM = 24;
    public static final int ICON_SIZE_LARGE = 32;
    public static final int ICON_SIZE_FEATURED = 48;

    // ===== RARITY BORDER WIDTHS =====
    public static final int BORDER_COMMON = 1;
    public static final int BORDER_UNCOMMON = 2;
    public static final int BORDER_RARE = 2;
    public static final int BORDER_EPIC = 2;
    public static final int BORDER_LEGENDARY = 3;
    public static final int BORDER_ANCIENT = 3;

    /**
     * Draw a standard card panel with nine-slice frame.
     * Uses CultivationUi.drawPanel internally.
     */
    public static void drawCard(GuiGraphics graphics, int x, int y, int width, int height, int tint) {
        CultivationUi.drawPanel(graphics, x, y, width, height, tint);
    }

    /**
     * Draw a card with a simple colored border (no nine-slice).
     * Lighter weight for list items and grid cards.
     */
    public static void drawSimpleCard(GuiGraphics graphics, int x, int y, int width, int height,
                                      int backgroundColor, int borderColor, int borderWidth) {
        if (width <= 0 || height <= 0) return;

        // Background
        graphics.fill(x, y, x + width, y + height, backgroundColor);

        // Border
        if (borderWidth > 0) {
            int bw = borderWidth;
            graphics.fill(x, y, x + width, y + bw, borderColor); // Top
            graphics.fill(x, y + height - bw, x + width, y + height, borderColor); // Bottom
            graphics.fill(x, y, x + bw, y + height, borderColor); // Left
            graphics.fill(x + width - bw, y, x + width, y + height, borderColor); // Right
        }
    }

    /**
     * Draw a card with rarity-styled border.
     * @param rarity 0=Common, 1=Uncommon, 2=Rare, 3=Epic, 4=Legendary, 5=Ancient
     */
    public static void drawRarityCard(GuiGraphics graphics, int x, int y, int width, int height,
                                      int backgroundColor, int rarity, boolean animated, long animationTime) {
        int borderColor;
        int borderWidth;

        switch (rarity) {
            case 1 -> { // Uncommon
                borderColor = UIColor.RARITY_UNCOMMON;
                borderWidth = BORDER_UNCOMMON;
            }
            case 2 -> { // Rare
                borderColor = UIColor.RARITY_RARE;
                borderWidth = BORDER_RARE;
            }
            case 3 -> { // Epic
                borderColor = UIColor.RARITY_EPIC;
                borderWidth = BORDER_EPIC;
            }
            case 4 -> { // Legendary - animated gold/pink
                if (animated) {
                    float pulse = (float) (Math.sin(animationTime / 500.0) * 0.5 + 0.5);
                    borderColor = UIAnimation.lerpColor(UIColor.RARITY_LEGENDARY_GOLD, UIColor.RARITY_LEGENDARY_PINK, pulse);
                } else {
                    borderColor = UIColor.RARITY_LEGENDARY_GOLD;
                }
                borderWidth = BORDER_LEGENDARY;
            }
            case 5 -> { // Ancient - animated fire/gold
                if (animated) {
                    float pulse = (float) (Math.sin(animationTime / 300.0) * 0.5 + 0.5);
                    borderColor = UIAnimation.lerpColor(UIColor.RARITY_ANCIENT_START, UIColor.RARITY_ANCIENT_END, pulse);
                } else {
                    borderColor = UIColor.RARITY_ANCIENT_END;
                }
                borderWidth = BORDER_ANCIENT;
            }
            default -> { // Common
                borderColor = UIColor.RARITY_COMMON;
                borderWidth = BORDER_COMMON;
            }
        }

        drawSimpleCard(graphics, x, y, width, height, backgroundColor, borderColor, borderWidth);
    }

    /**
     * Draw a simple outline rectangle (for selection highlights, focus rings).
     */
    public static void drawOutline(GuiGraphics graphics, int x, int y, int width, int height, int color, int thickness) {
        if (width <= 0 || height <= 0 || thickness <= 0) return;
        int t = thickness;
        graphics.fill(x, y, x + width, y + t, color);
        graphics.fill(x, y + height - t, x + width, y + height, color);
        graphics.fill(x, y, x + t, y + height, color);
        graphics.fill(x + width - t, y, x + width, y + height, color);
    }

    /**
     * Draw a focus ring (pink) around an element.
     */
    public static void drawFocusRing(GuiGraphics graphics, int x, int y, int width, int height) {
        drawOutline(graphics, x - 2, y - 2, width + 4, height + 4, UIColor.PINK_PRIMARY, 2);
    }

    /**
     * Draw a locked overlay (gold muted with lock icon).
     * Call after drawing the card content.
     */
    public static void drawLockedOverlay(GuiGraphics graphics, int x, int y, int width, int height, Font font) {
        // Semi-transparent dark overlay
        graphics.fill(x, y, x + width, y + height, 0xCC0A050A);
        // Lock icon (using text as placeholder)
        if (font != null) {
            String lock = ""; // Unicode lock symbol, fallback to text
            int lockWidth = font.width(lock);
            graphics.drawString(font, lock, x + (width - lockWidth) / 2, y + (height - 8) / 2, UIColor.GOLD_MUTED, false);
        }
    }

    /**
     * Draw an item/fruit card with icon, name, and metadata.
     * Used for Age Fruit tooltips and inventory displays.
     */
    public static void drawItemCard(GuiGraphics graphics, int x, int y, int width, int height,
                                    net.minecraft.world.item.ItemStack stack,
                                    String name, String metadata, int rarity,
                                    boolean isAncient, Font font, long animationTime) {
        // Card background
        drawRarityCard(graphics, x, y, width, height, UIColor.PANEL_DARK, rarity, isAncient, animationTime);

        // Icon area (top portion)
        int iconSize = Math.min(ICON_SIZE_LARGE, height / 2 - 4);
        int iconX = x + (width - iconSize) / 2;
        int iconY = y + PADDING;
        // Note: Actual item rendering should use GuiGraphics.renderItem() or renderFakeItem()
        // This is a placeholder for the icon bounds

        // Name
        if (name != null && font != null) {
            int nameY = iconY + iconSize + 8;
            int nameWidth = font.width(name);
            int nameX = x + (width - nameWidth) / 2;
            int nameColor = (rarity >= 4) ? UIColor.GOLD_PRIMARY : (rarity >= 2 ? UIColor.PINK_PRIMARY : UIColor.TEXT_PRIMARY);
            graphics.drawString(font, name, nameX, nameY, nameColor, false);
        }

        // Metadata (age, gain, etc.)
        if (metadata != null && font != null) {
            int metaY = y + height - PADDING - 10;
            int metaWidth = font.width(metadata);
            int metaX = x + (width - metaWidth) / 2;
            graphics.drawString(font, metadata, metaX, metaY, UIColor.TEXT_SECONDARY, false);
        }

        // Ancient badge
        if (isAncient && font != null) {
            String badge = "Ancient Treasure";
            int badgeWidth = font.width(badge);
            int badgeX = x + (width - badgeWidth) / 2;
            int badgeY = y + height - PADDING - 22;
            // Badge background
            graphics.fill(badgeX - 4, badgeY - 1, badgeX + badgeWidth + 4, badgeY + 9, 0xFF2A1A0A);
            graphics.drawString(font, badge, badgeX, badgeY, UIColor.GOLD_PRIMARY, false);
        }
    }

    /**
     * Draw a horizontal divider line (gold muted).
     */
    public static void drawDivider(GuiGraphics graphics, int x, int y, int width) {
        graphics.fill(x, y, x + width, y + 1, UIColor.GOLD_MUTED);
    }

    /**
     * Draw a major section divider (gold primary, 2px).
     */
    public static void drawMajorDivider(GuiGraphics graphics, int x, int y, int width) {
        graphics.fill(x, y, x + width, y + 2, UIColor.GOLD_PRIMARY);
    }

    /**
     * Draw a section header with gold underline.
     */
    public static void drawSectionHeader(GuiGraphics graphics, Font font, String text, int x, int y) {
        graphics.drawString(font, text, x, y, UIColor.GOLD_PRIMARY, false);
        int width = font.width(text);
        graphics.fill(x, y + 10, x + width, y + 12, UIColor.GOLD_PRIMARY);
    }
}