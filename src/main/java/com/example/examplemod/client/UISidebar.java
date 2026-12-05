package com.example.examplemod.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.function.Consumer;

/**
 * Reusable sidebar navigation component extracted from CultivationScreen.
 * Supports 8 tabs with keyboard navigation, hover states, and customizable tabs.
 * Provides both default (wide) and compact (icon-only) variants.
 */
public final class UISidebar {
    private UISidebar() {}

    // ===== DEFAULT SIDEBAR CONSTANTS =====
    public static final int WIDTH = 96;
    public static final int TAB_HEIGHT = 24;
    public static final int TAB_ICON_SIZE = 12;
    public static final int DIVIDER_X = WIDTH + 14; // Position of vertical divider
    public static final int DIVIDER_WIDTH = 1;

    // ===== COMPACT SIDEBAR CONSTANTS =====
    public static final int COMPACT_WIDTH = 56;
    public static final int COMPACT_TAB_HEIGHT = 28;
    public static final int COMPACT_DIVIDER_X = COMPACT_WIDTH - 2;

    /** Tab definition */
    public static class Tab {
        public final int index;          // 0-7
        public final Component label;    // Tab text (e.g., "01 Cultivation")
        public final Component tooltip;  // Hover tooltip
        public final boolean enabled;    // Whether tab is clickable

        public Tab(int index, Component label, Component tooltip, boolean enabled) {
            this.index = index;
            this.label = label;
            this.tooltip = tooltip;
            this.enabled = enabled;
        }

        public static Tab enabled(int index, Component label, Component tooltip) {
            return new Tab(index, label, tooltip, true);
        }

        public static Tab disabled(int index, Component label, Component tooltip) {
            return new Tab(index, label, tooltip, false);
        }
    }

    // ===== DEFAULT TABS (matching CultivationScreen) =====
    public static final List<Tab> DEFAULT_TABS = List.of(
        new Tab(0, Component.literal("01 Cultivation"), Component.translatable("sidebar.examplemod.cultivation"), true),
        new Tab(1, Component.literal("02 Skill Tree"), Component.translatable("sidebar.examplemod.skills"), true),
        new Tab(2, Component.literal("03 Story"), Component.translatable("sidebar.examplemod.story"), false),
        new Tab(3, Component.literal("04 Sect"), Component.translatable("sidebar.examplemod.sect"), false),
        new Tab(4, Component.literal("05 Arts"), Component.translatable("sidebar.examplemod.arts"), false),
        new Tab(5, Component.literal("06 Quests"), Component.translatable("sidebar.examplemod.quests"), false),
        new Tab(6, Component.literal("07 Talents"), Component.translatable("sidebar.examplemod.talents"), true),
        new Tab(7, Component.literal("08 Relics"), Component.translatable("sidebar.examplemod.relics"), false)
    );

    // ===== COMPACT TABS (icon/number only) =====
    public static final List<Tab> COMPACT_TABS = List.of(
        new Tab(0, Component.literal("01"), Component.translatable("screen.examplemod.menu.cultivation"), true),
        new Tab(1, Component.literal("02"), Component.translatable("screen.examplemod.menu.skills"), true),
        new Tab(2, Component.literal("03"), Component.translatable("screen.examplemod.menu.story"), false),
        new Tab(3, Component.literal("04"), Component.translatable("screen.examplemod.menu.sect"), false),
        new Tab(4, Component.literal("05"), Component.translatable("screen.examplemod.menu.techniques"), false),
        new Tab(5, Component.literal("06"), Component.translatable("screen.examplemod.menu.quests"), false),
        new Tab(6, Component.literal("07"), Component.translatable("screen.examplemod.menu.talents"), true),
        new Tab(7, Component.literal("08"), Component.translatable("screen.examplemod.menu.relics"), false)
    );

    /**
     * Render the sidebar.
     * @param graphics GuiGraphics context
     * @param font Minecraft font
     * @param left Left position of sidebar
     * @param top Top position of sidebar
     * @param height Height of sidebar
     * @param selectedIndex Currently selected tab index (0-7)
     * @param hoveredIndex Currently hovered tab index (-1 if none)
     * @param tabs List of tab definitions
     * @param mouseX Mouse X for hover detection
     * @param mouseY Mouse Y for hover detection
     * @return The tab index that was hovered (or -1)
     */
    public static int render(GuiGraphics graphics, Font font, int left, int top, int height,
                             int selectedIndex, int hoveredIndex, List<Tab> tabs,
                             int mouseX, int mouseY) {
        // Sidebar background
        graphics.fill(left, top, left + WIDTH, top + height, UIColor.PANEL_DARK);

        // Vertical divider (Gold Muted)
        graphics.fill(DIVIDER_X, top, DIVIDER_X + DIVIDER_WIDTH, top + height, UIColor.GOLD_MUTED);

        int newHoveredIndex = -1;

        for (Tab tab : tabs) {
            int tabY = top + 8 + tab.index * (TAB_HEIGHT + 4);
            int tabRight = left + WIDTH - 4;
            boolean isSelected = tab.index == selectedIndex;
            boolean isHovered = mouseX >= left && mouseX < tabRight && mouseY >= tabY && mouseY < tabY + TAB_HEIGHT;

            if (isHovered && tab.enabled) {
                newHoveredIndex = tab.index;
            }

            // Background
            if (isSelected) {
                // Selected: Panel Medium bg + Pink left bar
                graphics.fill(left + 2, tabY, left + WIDTH - 4, tabY + TAB_HEIGHT, UIColor.PANEL_MEDIUM);
                graphics.fill(left + 2, tabY, left + 5, tabY + TAB_HEIGHT, UIColor.PINK_PRIMARY);
            } else if (isHovered && tab.enabled) {
                // Hover: Panel Light bg + Pink Dark left bar
                graphics.fill(left + 2, tabY, left + WIDTH - 4, tabY + TAB_HEIGHT, UIColor.PANEL_LIGHT);
                graphics.fill(left + 2, tabY, left + 3, tabY + TAB_HEIGHT, UIColor.PINK_DARK);
            }
            // Inactive: transparent bg, no left bar

            // Text
            int textColor;
            if (!tab.enabled) {
                textColor = UIColor.TEXT_MUTED;
            } else if (isSelected) {
                textColor = UIColor.GOLD_PRIMARY;
            } else if (isHovered) {
                textColor = UIColor.GOLD_HIGHLIGHT;
            } else {
                textColor = UIColor.TEXT_MUTED;
            }

            graphics.drawString(font, tab.label, left + 10, tabY + 6, textColor, false);
        }

        return newHoveredIndex;
    }

    /**
     * Check if a mouse click is on a tab.
     * @return Tab index if clicked on enabled tab, -1 otherwise
     */
    public static int handleClick(int left, int top, int height, List<Tab> tabs, double mouseX, double mouseY) {
        for (Tab tab : tabs) {
            if (!tab.enabled) continue;
            int tabY = top + 8 + tab.index * (TAB_HEIGHT + 4);
            int tabRight = left + WIDTH - 4;
            if (mouseX >= left && mouseX < tabRight && mouseY >= tabY && mouseY < tabY + TAB_HEIGHT) {
                return tab.index;
            }
        }
        return -1;
    }

    /**
     * Handle keyboard navigation (number keys 1-8, Tab/Shift+Tab, Enter/Space).
     * @param key Key code
     * @param selectedIndex Current selection
     * @param tabs Tab list
     * @return New selected index, or -1 if not handled
     */
    public static int handleKey(int key, int selectedIndex, List<Tab> tabs) {
        // Number keys 1-8
        if (key >= 49 && key <= 56) { // GLFW_KEY_1 to GLFW_KEY_8
            int idx = key - 49;
            if (idx < tabs.size() && tabs.get(idx).enabled) {
                return idx;
            }
        }
        // TODO: Tab/Shift+Tab, Enter/Space handling would need screen context
        return -1;
    }

    // ===== COMPACT SIDEBAR VARIANT =====

    /**
     * Render the compact sidebar (icon/number only, Imperial style).
     * @param graphics GuiGraphics context
     * @param font Minecraft font
     * @param left Left position of sidebar
     * @param top Top position of sidebar
     * @param height Height of sidebar
     * @param width Width of sidebar (COMPACT_WIDTH)
     * @param selectedIndex Currently selected tab index (0-7)
     * @param hoveredIndex Currently hovered tab index (-1 if none)
     * @param tabs List of tab definitions
     * @param mouseX Mouse X for hover detection
     * @param mouseY Mouse Y for hover detection
     * @return The tab index that was hovered (or -1)
     */
    public static int renderCompact(GuiGraphics graphics, Font font, int left, int top, int height,
                                     int width, int selectedIndex, int hoveredIndex, List<Tab> tabs,
                                     int mouseX, int mouseY) {
        // Sidebar background (Ink Black, very subtle)
        graphics.fill(left, top, left + width, top + height, UIColor.INK_BLACK);

        // Subtle right divider (Imperial Gold)
        graphics.fill(left + width - 2, top, left + width - 1, top + height, 0x80E6C300);

        int newHoveredIndex = -1;
        int tabGap = 4;

        for (Tab tab : tabs) {
            int tabY = top + 8 + tab.index * (COMPACT_TAB_HEIGHT + tabGap);
            int tabRight = left + width - 4;
            boolean isSelected = tab.index == selectedIndex;
            boolean isHovered = mouseX >= left && mouseX < tabRight && mouseY >= tabY && mouseY < tabY + COMPACT_TAB_HEIGHT;

            if (isHovered && tab.enabled) {
                newHoveredIndex = tab.index;
            }

            // Background and active indicator
            if (isSelected) {
                // Selected: Full highlight bar (Imperial Gold) + subtle glow
                graphics.fill(left + 2, tabY, left + width - 4, tabY + COMPACT_TAB_HEIGHT, 0x60E6C300);
                // Left accent bar (Imperial Gold - distinctive active indicator)
                graphics.fill(left, tabY, left + 3, tabY + COMPACT_TAB_HEIGHT, UIColor.IMPERIAL_GOLD);
                // Top and bottom gold lines for selected
                graphics.fill(left + 2, tabY, left + width - 4, tabY + 1, UIColor.IMPERIAL_GOLD);
                graphics.fill(left + 2, tabY + COMPACT_TAB_HEIGHT - 1, left + width - 4, tabY + COMPACT_TAB_HEIGHT, UIColor.IMPERIAL_GOLD);
            } else if (isHovered && tab.enabled) {
                // Hover: Subtle highlight
                graphics.fill(left + 2, tabY, left + width - 4, tabY + COMPACT_TAB_HEIGHT, 0x30E6C300);
                // Left accent (Antique Gold)
                graphics.fill(left, tabY, left + 2, tabY + COMPACT_TAB_HEIGHT, UIColor.ANTIQUE_GOLD);
            }

            // Text (compact number)
            int textColor;
            if (!tab.enabled) {
                textColor = UIColor.STONE_GRAY;
            } else if (isSelected) {
                textColor = UIColor.IMPERIAL_GOLD;
            } else if (isHovered) {
                textColor = UIColor.GOLD_HIGHLIGHT;
            } else {
                textColor = UIColor.INK_GRAY;
            }

            // Center the number in the compact tab
            int textWidth = font.width(tab.label);
            int textX = left + (width - textWidth) / 2;
            int textY = tabY + (COMPACT_TAB_HEIGHT - 9) / 2;
            graphics.drawString(font, tab.label, textX, textY, textColor, false);
        }

        return newHoveredIndex;
    }

    /**
     * Check if a mouse click is on a compact tab.
     * @return Tab index if clicked on enabled tab, -1 otherwise
     */
    public static int handleClickCompact(int left, int top, int height, int width, List<Tab> tabs, double mouseX, double mouseY) {
        int tabGap = 4;
        for (Tab tab : tabs) {
            if (!tab.enabled) continue;
            int tabY = top + 8 + tab.index * (COMPACT_TAB_HEIGHT + tabGap);
            int tabRight = left + width - 4;
            if (mouseX >= left && mouseX < tabRight && mouseY >= tabY && mouseY < tabY + COMPACT_TAB_HEIGHT) {
                return tab.index;
            }
        }
        return -1;
    }
}