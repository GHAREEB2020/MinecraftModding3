package com.example.examplemod.client;

/**
 * Centralized color constants for the Xianxia UI design system.
 * Official Visual Identity: Pink + Void Black + Gold
 */
public final class UIColor {
    private UIColor() {}

    // ===== VOID BLACK PALETTE =====
    /** Deepest background, full-screen overlay: #0A050A */
    public static final int VOID_BLACK = 0xFF0A050A;
    /** Main panel fill (95% opacity): #1A0A1A */
    public static final int PANEL_DARK = 0xFF1A0A1A;
    /** Card backgrounds, content areas: #2A102A */
    public static final int PANEL_MEDIUM = 0xFF2A102A;
    /** Hover states, inner panels: #3A1A3A */
    public static final int PANEL_LIGHT = 0xFF3A1A3A;
    /** Card outlines, panel borders: #3A1A3A */
    public static final int OUTLINE = 0xFF3A1A3A;

    // ===== GOLD PALETTE =====
    /** Borders, titles, selected elements: #FFD700 */
    public static final int GOLD_PRIMARY = 0xFFFFD700;
    /** Dividers, inactive icons: #FFA000 */
    public static final int GOLD_MUTED = 0xFFFFA000;
    /** Text on dark, pressed buttons: #FFECB3 */
    public static final int GOLD_HIGHLIGHT = 0xFFFFECB3;

    // ===== PINK PALETTE (IDENTITY) =====
    /** Accents, focus, selection, energy: #E91E63 */
    public static final int PINK_PRIMARY = 0xFFE91E63;
    /** Hover glows, particle tints: #F06292 */
    public static final int PINK_LIGHT = 0xFFF06292;
    /** Pressed states, dark accents: #C2185B */
    public static final int PINK_DARK = 0xFFC2185B;

    // ===== TEXT PALETTE =====
    /** Body text, values: #F5F0F5 */
    public static final int TEXT_PRIMARY = 0xFFF5F0F5;
    /** Descriptions, hints: #B8A8B8 */
    public static final int TEXT_SECONDARY = 0xFFB8A8B8;
    /** Disabled, locked, metadata: #887888 */
    public static final int TEXT_MUTED = 0xFF887888;

    // ===== INK & CINNABAR DESIGN SYSTEM (NEW) =====
    /** Imperial Gold - borders, titles, dividers: #E6C300 */
    public static final int IMPERIAL_GOLD = 0xFFE6C300;
    /** Antique Gold - muted dividers, secondary: #C9A83C */
    public static final int ANTIQUE_GOLD = 0xFFC9A83C;
    /** Cinnabar - spiritual energy, breakthrough: #D6336C */
    public static final int CINNABAR = 0xFFD6336C;
    /** Rose Quartz - hover glows, qi residue: #F8BBD9 */
    public static final int ROSE_QUARTZ = 0xFFF8BBD9;
    /** Spirit Cyan - Qi flow, meridians: #00E5FF */
    public static final int SPIRIT_CYAN = 0xFF00E5FF;
    /** Paper White - primary text: #F5F0F5 */
    public static final int PAPER_WHITE = 0xFFF5F0F5;
    /** Ink Gray - secondary text: #B8A8B8 */
    public static final int INK_GRAY = 0xFFB8A8B8;
    /** Stone Gray - disabled/metadata: #887888 */
    public static final int STONE_GRAY = 0xFF887888;
    /** Dark Jade - jade tablet base: #0D1A14 */
    public static final int DARK_JADE = 0xFF0D1A14;
    /** Ink Black - primary panels: #140814 */
    public static final int INK_BLACK = 0xFF140814;

    // ===== GAMEPLAY COLORS (NON-NEGOTIABLE) =====
    /** HP bars, damage numbers, danger: #E53935 */
    public static final int HEALTH_RED = 0xFFE53935;
    /** Qi bars, cultivation progress, skills: #00E5FF */
    public static final int QI_CYAN = 0xFF00E5FF;

    // ===== RARITY COLORS =====
    /** Common: #3A1A3A */
    public static final int RARITY_COMMON = 0xFF3A1A3A;
    /** Uncommon: #E91E63 */
    public static final int RARITY_UNCOMMON = 0xFFE91E63;
    /** Rare: #FFD700 */
    public static final int RARITY_RARE = 0xFFFFD700;
    /** Epic: #AA00FF */
    public static final int RARITY_EPIC = 0xFFAA00FF;
    /** Legendary: Gradient Gold->Pink */
    public static final int RARITY_LEGENDARY_GOLD = 0xFFFFD700;
    public static final int RARITY_LEGENDARY_PINK = 0xFFE91E63;
    /** Ancient (1000+ yr): #FF6B35 -> #FFD700 */
    public static final int RARITY_ANCIENT_START = 0xFFFF6B35;
    public static final int RARITY_ANCIENT_END = 0xFFFFD700;

    // ===== LEGACY COLORS (for migration reference) =====
    @Deprecated public static final int JADE_PRIMARY = 0xFF5BA88C;
    @Deprecated public static final int JADE_MUTED = 0xFF34483F;
    @Deprecated public static final int JADE_DARK = 0xFF192C27;
    @Deprecated public static final int INK_OLD = 0xF012211E;
    @Deprecated public static final int GOLD_OLD = 0xFFE2BD72;
    @Deprecated public static final int PAPER_OLD = 0xFFE9E3D5;
    @Deprecated public static final int MUTED_OLD = 0xFF9BAAA1;
    @Deprecated public static final int HP_FILL_OLD = 0xFFBA5261;
    @Deprecated public static final int HP_BG_OLD = 0xFF522F38;
    @Deprecated public static final int QI_FILL_OLD = 0xFF55C9AD;
    @Deprecated public static final int QI_BG_OLD = 0xFF294D4A;
    @Deprecated public static final int TITLE_GOLD_OLD = 0xFFE6D4A2;
    @Deprecated public static final int SUBTITLE_MUTED_OLD = 0xFFB9C8BE;
    @Deprecated public static final int DRAG_HINT_OLD = 0xFFFFD875;
    @Deprecated public static final int SHADOW_OLD = 0xC0080710;
    @Deprecated public static final int DIVIDER_OLD = 0xFF9C8050;
    @Deprecated public static final int BUTTON_NORMAL_OLD = 0xFF3A644A;
    @Deprecated public static final int BUTTON_HOVER_OLD = 0xFF527D58;
    @Deprecated public static final int CONFIRM_BTN_OLD = 0xFF4D704E;
    @Deprecated public static final int ARROW_NORMAL_OLD = 0xFF263B32;
    @Deprecated public static final int ARROW_HOVER_OLD = 0xFF365B4D;
    @Deprecated public static final int ARROW_BORDER_OLD = 0xFF52695D;
    @Deprecated public static final int CARD_BG_ACTIVE_OLD = 0xFF203B32;
    @Deprecated public static final int CARD_BG_HOVER_OLD = 0xFF1B302A;
    @Deprecated public static final int CARD_BG_INACTIVE_OLD = 0xFF192C27;
    @Deprecated public static final int CARD_BORDER_ACTIVE_OLD = 0xFFE2BD72;
    @Deprecated public static final int CARD_BORDER_INACTIVE_OLD = 0xFF34483F;
    @Deprecated public static final int PROGRESS_BG_OLD = 0xFF263B32;
    @Deprecated public static final int PROGRESS_FILL_OLD = 0xFF5BA88C;
    @Deprecated public static final int STATUS_LOADING_OLD = 0xFFE2BD72;
    @Deprecated public static final int STATUS_ACTIVE_OLD = 0xFF5BA88C;
    @Deprecated public static final int REQUIREMENT_OLD = 0xFF5BA88C;
    @Deprecated public static final int VILLAGER_BG_OLD = 0xFF192C27;
    @Deprecated public static final int VILLAGER_BORDER_OLD = 0xFF34483F;
}