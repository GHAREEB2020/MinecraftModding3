package com.example.examplemod.client;

import com.example.examplemod.cultivation.data.CultivationPath;
import com.example.examplemod.skill.SkillRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.player.Player;

import java.util.List;

/**
 * Main cultivation profile screen - Imperial Cultivation Interface.
 * Compact, elegant dark panel with refined gold framing (420x280 preferred).
 * Three visual zones for Cultivation tab: Player Identity | Cultivation Info | Navigation.
 * Other tabs remain functional with adapted layout.
 */
public class CultivationScreen extends Screen {
    // ===== LAYOUT CONSTANTS (COMPACT) =====
    /** Preferred panel width - targets 420px, responsive 380-480 */
    private static final int PREF_WIDTH = UICultivationPanel.PREF_WIDTH;
    /** Preferred panel height - targets 280px, responsive 240-320 */
    private static final int PREF_HEIGHT = UICultivationPanel.PREF_HEIGHT;
    /** Minimum panel width */
    private static final int MIN_WIDTH = UICultivationPanel.MIN_WIDTH;
    /** Minimum panel height */
    private static final int MIN_HEIGHT = UICultivationPanel.MIN_HEIGHT;
    /** Maximum panel width */
    private static final int MAX_WIDTH = UICultivationPanel.MAX_WIDTH;
    /** Maximum panel height */
    private static final int MAX_HEIGHT = UICultivationPanel.MAX_HEIGHT;

    /** Sidebar width (compact) */
    private static final int SIDEBAR_WIDTH = 56;
    /** Gap between sidebar and content */
    private static final int SIDEBAR_GAP = 12;

    private static final MenuPage[] MENU_PAGES = MenuPage.values();
    private MenuPage selectedPage = MenuPage.CULTIVATION;
    private int hoveredTabIndex = -1;

    public CultivationScreen() {
        super(Component.translatable("screen.examplemod.profile.title"));
        CultivationClientData.requestLatest();
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);

        // Calculate compact panel dimensions (responsive to screen size, max 70% screen)
        int panelWidth = calculatePanelWidth();
        int panelHeight = calculatePanelHeight(panelWidth);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        // Content area inside panel (excluding sidebar and margins)
        int contentLeft = left + SIDEBAR_WIDTH + SIDEBAR_GAP;
        int contentTop = top + UICultivationPanel.CONTENT_TOP_OFFSET;
        int contentWidth = panelWidth - SIDEBAR_WIDTH - SIDEBAR_GAP - UICultivationPanel.CONTENT_PADDING;
        int contentHeight = panelHeight - UICultivationPanel.CONTENT_TOP_OFFSET - UICultivationPanel.CONTENT_BOTTOM_OFFSET;

        // 1. Draw the Imperial Cultivation Panel (main frame)
        UICultivationPanel.drawPanel(graphics, left, top, panelWidth, panelHeight,
                "screen.examplemod.profile.title",
                "screen.examplemod.profile.subtitle",
                this.font, partialTick);

        // 2. Draw content area background
        UICultivationPanel.drawContentArea(graphics, left, top, panelWidth, panelHeight);

        // 3. Draw sidebar navigation (compact, vertical on left)
        drawSidebar(graphics, left, top, panelHeight, mouseX, mouseY);

        // 4. Draw selected page content
        drawSelectedPage(graphics, contentLeft, contentTop, contentWidth, contentHeight, mouseX, mouseY, partialTick);

        // 5. Close hint (bottom center)
        graphics.drawCenteredString(this.font,
                Component.translatable("screen.examplemod.profile.close"),
                left + panelWidth / 2, top + panelHeight - 14, UIColor.STONE_GRAY);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private int calculatePanelWidth() {
        int maxWidth = Math.min(MAX_WIDTH, (int) (this.width * 0.7));
        int minWidth = Math.min(MIN_WIDTH, (int) (this.width * 0.7));
        // Maintain ~1.5:1 aspect ratio (420:280)
        int heightBasedWidth = (int) (calculatePanelHeight(maxWidth) * 1.5);
        return Math.max(minWidth, Math.min(maxWidth, heightBasedWidth));
    }

    private int calculatePanelHeight(int width) {
        int height = (int) (width * 2.0 / 3.0); // 1.5:1 inverse
        return Math.max(MIN_HEIGHT, Math.min(MAX_HEIGHT, height));
    }

    private void drawSidebar(GuiGraphics graphics, int left, int top, int panelHeight, int mouseX, int mouseY) {
        int sidebarTop = top + UICultivationPanel.CONTENT_TOP_OFFSET + 4;
        int sidebarHeight = panelHeight - UICultivationPanel.CONTENT_TOP_OFFSET - UICultivationPanel.CONTENT_BOTTOM_OFFSET - 8;
        hoveredTabIndex = UISidebar.renderCompact(graphics, this.font,
                left + UICultivationPanel.CONTENT_PADDING, sidebarTop,
                sidebarHeight, SIDEBAR_WIDTH,
                selectedPage.ordinal(), hoveredTabIndex,
                UISidebar.COMPACT_TABS, mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int panelWidth = calculatePanelWidth();
            int panelHeight = calculatePanelHeight(panelWidth);
            int left = (this.width - panelWidth) / 2;
            int top = (this.height - panelHeight) / 2;
            int sidebarTop = top + UICultivationPanel.CONTENT_TOP_OFFSET + 4;
            int sidebarHeight = panelHeight - UICultivationPanel.CONTENT_TOP_OFFSET - UICultivationPanel.CONTENT_BOTTOM_OFFSET - 8;

            int clickedTab = UISidebar.handleClickCompact(left + UICultivationPanel.CONTENT_PADDING, sidebarTop,
                    sidebarHeight, SIDEBAR_WIDTH, UISidebar.COMPACT_TABS, mouseX, mouseY);
            if (clickedTab >= 0) {
                selectedPage = MENU_PAGES[clickedTab];
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        int newTab = UISidebar.handleKey(keyCode, selectedPage.ordinal(), UISidebar.COMPACT_TABS);
        if (newTab >= 0) {
            selectedPage = MENU_PAGES[newTab];
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void drawSelectedPage(GuiGraphics graphics, int left, int top, int width, int height,
                                  int mouseX, int mouseY, float partialTick) {
        switch (selectedPage) {
            case CULTIVATION -> drawCultivationPage(graphics, left, top, width, height, mouseX, mouseY, partialTick);
            case SKILL_TREE -> drawSkillTreePage(graphics, left, top, width, height);
            case STORY -> drawStoryPage(graphics, left, top, width, height);
            case SECT -> drawSectPage(graphics, left, top, width, height);
            case TECHNIQUES -> drawTechniquesPage(graphics, left, top, width, height);
            case QUESTS -> drawQuestsPage(graphics, left, top, width, height);
            case TALENTS -> drawTalentsPage(graphics, left, top, width, height);
            case RELICS -> drawRelicsPage(graphics, left, top, width, height);
        }
    }

    // ===== CULTIVATION PAGE - THREE-ZONE IMPERIAL LAYOUT =====

    private void drawCultivationPage(GuiGraphics graphics, int left, int top, int width, int height,
                                     int mouseX, int mouseY, float partialTick) {
        CultivationClientData.Snapshot data = CultivationClientData.getSnapshot();
        Player player = Minecraft.getInstance().player;

        if (data == null || player == null) {
            drawLoadingState(graphics, left, top, width, height);
            return;
        }

        // ===== ZONE A: PLAYER IDENTITY (Left, compact) =====
        int portraitSize = 48;
        int portraitX = left + 4;
        int portraitY = top + 4;

        // Jade frame for portrait (small, elegant)
        UICard.drawCard(graphics, portraitX, portraitY, portraitSize, portraitSize, UIColor.DARK_JADE);
        // Gold accent on frame
        graphics.fill(portraitX, portraitY, portraitX + portraitSize, portraitY + 1, UIColor.IMPERIAL_GOLD);
        graphics.fill(portraitX, portraitY, portraitX + 1, portraitY + portraitSize, UIColor.IMPERIAL_GOLD);
        graphics.fill(portraitX + portraitSize - 1, portraitY, portraitX + portraitSize, portraitY + portraitSize, UIColor.IMPERIAL_GOLD);
        graphics.fill(portraitX, portraitY + portraitSize - 1, portraitX + portraitSize, portraitY + portraitSize, UIColor.IMPERIAL_GOLD);

        // Render player model inside frame
        int modelX = portraitX + portraitSize / 2;
        int modelY = portraitY + portraitSize / 2 + 8;
        int modelScale = portraitSize / 2 - 2;
        UIPlayerModel.renderPlayer(graphics, modelX, modelY, modelScale, mouseX, mouseY, player);

        // Name and Realm/Stage to the right of portrait
        int identityX = portraitX + portraitSize + 10;
        int identityWidth = width - (identityX - left) - 4;

        // Name (Imperial Gold, slightly spaced)
        String playerName = player.getName().getString();
        graphics.drawString(this.font, playerName, identityX, portraitY + 2, UIColor.IMPERIAL_GOLD);

        // Realm & Stage (compact, on one line)
        String realmText = Component.translatable("screen.examplemod.profile.realm",
                prettifyId(data.realmId()), data.realmTier()).getString();
        graphics.drawString(this.font, realmText, identityX, portraitY + 14, UIColor.PAPER_WHITE);

        String stageText = Component.translatable("screen.examplemod.profile.stage", data.stage()).getString();
        int stageX = identityX + identityWidth - this.font.width(stageText);
        graphics.drawString(this.font, stageText, stageX, portraitY + 14, UIColor.INK_GRAY);

        // Thin divider under identity
        int dividerY = portraitY + portraitSize + 4;
        UICultivationPanel.drawDivider(graphics, left, dividerY, width);

        // ===== ZONE B: CULTIVATION INFORMATION (Main area, below identity) =====
        int infoTop = dividerY + 8;
        int infoLeft = left;
        int infoWidth = width;

        // Two-column layout for info
        int colWidth = (infoWidth - 12) / 2;
        int col1X = infoLeft;
        int col2X = infoLeft + colWidth + 12;

        int y = infoTop;
        int rowHeight = 18; // Compact row height

        // --- Column 1: Qi & Progress ---
        // Current Qi (Meridian Bar - Spirit Cyan)
        UICultivationPanel.drawProgressBar(graphics, this.font, "screen.examplemod.profile.qi",
                col1X, y, colWidth, 12,
                data.currentQi(), data.maxQi(),
                UIColor.SPIRIT_CYAN, 0xFF0A1A0A, UIColor.IMPERIAL_GOLD,
                UIColor.PAPER_WHITE, UIColor.PAPER_WHITE, partialTick);
        y += rowHeight + 4;

        // Total Qi (compact row)
        UICultivationPanel.drawInfoRow(graphics, this.font, "screen.examplemod.profile.total_qi",
                formatNumber(data.totalQiGained()), col1X, y, colWidth,
                UIColor.INK_GRAY, UIColor.PAPER_WHITE);
        y += rowHeight;

        // Cultivation Progress (Antique Gold bar)
        UICultivationPanel.drawProgressBar(graphics, this.font, "screen.examplemod.profile.cultivation_progress_header",
                col1X, y, colWidth, 10,
                data.cultivationProgress(), 100.0,
                UIColor.ANTIQUE_GOLD, 0xFF1A101A, UIColor.IMPERIAL_GOLD,
                UIColor.PAPER_WHITE, UIColor.PAPER_WHITE, partialTick);
        y += rowHeight + 4;

        // --- Column 2: Spirit Root, Physique, Breakthrough ---
        y = infoTop;

        // Spirit Root
        UICultivationPanel.drawSectionHeader(graphics, this.font, "screen.examplemod.profile.spirit_root_header",
                col2X, y, colWidth, UIColor.CINNABAR);
        y += 18;
        String rootName = data.spiritRootId().equals("none")
                ? Component.translatable("screen.examplemod.talents.unawakened").getString()
                : prettifyId(data.spiritRootId());
        int rootColor = data.spiritRootId().equals("none") ? UIColor.STONE_GRAY : UIColor.CINNABAR;
        graphics.drawString(this.font, rootName, col2X, y, rootColor);
        y += rowHeight + 2;

        // Physique
        UICultivationPanel.drawSectionHeader(graphics, this.font, "screen.examplemod.profile.physique_header",
                col2X, y, colWidth, UIColor.CINNABAR);
        y += 18;
        String physiqueName = data.physiqueId().equals("none")
                ? Component.translatable("screen.examplemod.talents.unawakened").getString()
                : prettifyId(data.physiqueId());
        int physiqueColor = data.physiqueId().equals("none") ? UIColor.STONE_GRAY : UIColor.IMPERIAL_GOLD;
        graphics.drawString(this.font, physiqueName, col2X, y, physiqueColor);
        y += rowHeight + 2;

        // Breakthrough Status
        UICultivationPanel.drawSectionHeader(graphics, this.font, "screen.examplemod.profile.breakthrough_header",
                col2X, y, colWidth, UIColor.CINNABAR);
        y += 18;

        boolean inBreakthrough = data.inBreakthrough();
        String breakthroughText = inBreakthrough
                ? Component.translatable("screen.examplemod.profile.yes").getString()
                : Component.translatable("screen.examplemod.profile.no").getString();
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.profile.breakthrough", breakthroughText),
                col2X, y, inBreakthrough ? UIColor.CINNABAR : UIColor.PAPER_WHITE);
        y += rowHeight;

        if (inBreakthrough) {
            // Breakthrough progress bar (Gold → Cinnabar gradient)
            UICultivationPanel.drawBreakthroughBar(graphics, this.font, null,
                    col2X, y, colWidth, 10,
                    data.cultivationProgress(), 100.0,
                    UIColor.PAPER_WHITE, UIColor.PAPER_WHITE);
            y += 14;
        }

        // ===== ZONE C: VISUAL IDENTITY / NAVIGATION =====
        // Handled by the compact sidebar (drawn in drawSidebar)
        // The active tab has a distinctive gold indicator
    }

    private void drawLoadingState(GuiGraphics graphics, int left, int top, int width, int height) {
        int centerX = left + width / 2;
        int centerY = top + height / 2;
        graphics.drawCenteredString(this.font,
                Component.translatable("screen.examplemod.profile.loading"),
                centerX, centerY, UIColor.STONE_GRAY);
    }

    // ===== EXISTING PAGE IMPLEMENTATIONS (ADAPTED FOR COMPACT LAYOUT) =====

    private void drawSkillTreePage(GuiGraphics graphics, int left, int top, int width, int height) {
        drawCompactPageTitle(graphics, "screen.examplemod.page.skills", left, top);
        int cardTop = top + 18;
        drawSkillTestCard(graphics, left, cardTop, width,
                "screen.examplemod.skills.qi_sense", SkillRegistry.QI_SENSE,
                CultivationClientEvents.SKILL_QI_SENSE, 10);
        drawSkillTestCard(graphics, left, cardTop + 34, width,
                "screen.examplemod.skills.meridians", SkillRegistry.MERIDIAN_FLOW,
                CultivationClientEvents.SKILL_MERIDIAN_FLOW, 20);
        drawSkillTestCard(graphics, left, cardTop + 68, width,
                "screen.examplemod.skills.foundation", SkillRegistry.STEADY_BREATH,
                CultivationClientEvents.SKILL_STEADY_BREATH, 15);
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.skills.test_access"),
                left, cardTop + 102, UIColor.GOLD_PRIMARY);
    }

    private void drawSkillTestCard(GuiGraphics graphics, int left, int top, int width,
                                   String nameKey, String skillId,
                                   net.minecraft.client.KeyMapping keyMapping, int qiCost) {
        UICard.drawCard(graphics, left, top, width, 30, UIColor.PANEL_MEDIUM);
        graphics.drawString(this.font, Component.translatable(nameKey), left + 8, top + 4, UIColor.PAPER_WHITE);

        Component keyLabel = Component.literal("[").append(keyMapping.getTranslatedKeyMessage()).append("]");
        graphics.drawString(this.font, keyLabel, left + width - this.font.width(keyLabel) - 8, top + 4, UIColor.ROSE_QUARTZ);

        Component costLabel = Component.translatable("screen.examplemod.skills.qi_cost", qiCost);
        graphics.drawString(this.font, costLabel, left + 8, top + 17, UIColor.INK_GRAY);

        int cooldown = SkillClientData.getCooldown(skillId);
        Component state = cooldown > 0
                ? Component.translatable("screen.examplemod.skills.cooldown", (cooldown + 19) / 20)
                : Component.translatable("screen.examplemod.skills.ready");
        graphics.drawString(this.font, state,
                left + width - this.font.width(state) - 8, top + 17,
                cooldown > 0 ? UIColor.STONE_GRAY : UIColor.SPIRIT_CYAN);
    }

    private void drawStoryPage(GuiGraphics graphics, int left, int top, int width, int height) {
        drawCompactPageTitle(graphics, "screen.examplemod.page.story", left, top);
        int cardTop = top + 18;
        UICard.drawCard(graphics, left, cardTop, width, 100, UIColor.PANEL_MEDIUM);
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.story.chapter"),
                left + 8, cardTop + 8, UIColor.CINNABAR);
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.story.title"),
                left + 8, cardTop + 22, UIColor.IMPERIAL_GOLD);
        drawWrappedText(graphics,
                Component.translatable("screen.examplemod.story.preview"),
                left + 8, cardTop + 40, width - 16, UIColor.PAPER_WHITE, 6);
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.page.story_preview"),
                left, cardTop + 104, UIColor.STONE_GRAY);
    }

    private void drawSectPage(GuiGraphics graphics, int left, int top, int width, int height) {
        drawCompactPageTitle(graphics, "screen.examplemod.page.sect", left, top);
        int y = top + 18;
        UICard.drawCard(graphics, left, y, width, 36, UIColor.PANEL_MEDIUM);
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.sect.status"),
                left + 8, y + 8, UIColor.INK_GRAY);
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.sect.unaffiliated"),
                left + 8, y + 20, UIColor.IMPERIAL_GOLD);
        y += 40;
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.sect.planned"),
                left, y, UIColor.PAPER_WHITE);
        y += 12;
        drawListCard(graphics, left, y, width, 24,
                "screen.examplemod.sect.azure", "screen.examplemod.sect.azure.description");
        y += 28;
        drawListCard(graphics, left, y, width, 24,
                "screen.examplemod.sect.jade", "screen.examplemod.sect.jade.description");
    }

    private void drawTechniquesPage(GuiGraphics graphics, int left, int top, int width, int height) {
        drawCompactPageTitle(graphics, "screen.examplemod.page.techniques", left, top);
        int y = top + 18;
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.techniques.description"),
                left, y, UIColor.INK_GRAY);
        y += 14;
        drawListCard(graphics, left, y, width, 28,
                "screen.examplemod.techniques.cloud_palm", "screen.examplemod.techniques.locked");
        y += 32;
        drawListCard(graphics, left, y, width, 28,
                "screen.examplemod.techniques.still_water", "screen.examplemod.techniques.locked");
        y += 32;
        drawListCard(graphics, left, y, width, 28,
                "screen.examplemod.techniques.mountain_breath", "screen.examplemod.techniques.locked");
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.page.coming_soon"),
                left, y + 36, UIColor.GOLD_PRIMARY);
    }

    private void drawQuestsPage(GuiGraphics graphics, int left, int top, int width, int height) {
        drawCompactPageTitle(graphics, "screen.examplemod.page.quests", left, top);
        int y = top + 18;
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.quests.description"),
                left, y, UIColor.INK_GRAY);
        y += 14;
        drawListCard(graphics, left, y, width, 34,
                "screen.examplemod.quests.first_breath", "screen.examplemod.quests.first_breath.description");
        y += 38;
        drawListCard(graphics, left, y, width, 34,
                "screen.examplemod.quests.find_teacher", "screen.examplemod.quests.find_teacher.description");
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.page.coming_soon"),
                left, y + 38, UIColor.GOLD_PRIMARY);
    }

    private void drawTalentsPage(GuiGraphics graphics, int left, int top, int width, int height) {
        drawCompactPageTitle(graphics, "screen.examplemod.page.talents", left, top);
        CultivationClientData.Snapshot data = CultivationClientData.getSnapshot();
        if (data == null) {
            graphics.drawString(this.font,
                    Component.translatable("screen.examplemod.profile.loading"),
                    left, top + 22, UIColor.STONE_GRAY);
            return;
        }

        int y = top + 18;
        UICard.drawCard(graphics, left, y, width, 28, UIColor.PANEL_MEDIUM);
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.talents.origin"),
                left + 8, y + 4, UIColor.INK_GRAY);
        String pathId = data.cultivationPathId().isEmpty() ? "unselected" : data.cultivationPathId();
        String branchId = data.cultivationBranchId().isEmpty() ? "unselected" : data.cultivationBranchId();
        graphics.drawString(this.font,
                Component.translatable(CultivationPath.translationKey(pathId)).append(" · ")
                        .append(Component.translatable("screen.examplemod.branch." + branchId)),
                left + 8, y + 16, UIColor.IMPERIAL_GOLD);
        y += 32;

        UICard.drawCard(graphics, left, y, width, 34, UIColor.PANEL_MEDIUM);
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.talents.spirit_root"),
                left + 8, y + 4, UIColor.INK_GRAY);
        Component rootValue = data.spiritRootId().equals("none")
                ? Component.translatable("screen.examplemod.talents.unawakened")
                : Component.literal(prettifyId(data.spiritRootId()));
        graphics.drawString(this.font, rootValue, left + 8, y + 16, UIColor.CINNABAR);
        y += 38;

        UICard.drawCard(graphics, left, y, width, 34, UIColor.PANEL_MEDIUM);
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.talents.physique"),
                left + 8, y + 4, UIColor.INK_GRAY);
        Component physiqueValue = data.physiqueId().equals("none")
                ? Component.translatable("screen.examplemod.talents.unawakened")
                : Component.literal(prettifyId(data.physiqueId()));
        graphics.drawString(this.font, physiqueValue, left + 8, y + 16, UIColor.IMPERIAL_GOLD);
    }

    private void drawRelicsPage(GuiGraphics graphics, int left, int top, int width, int height) {
        drawCompactPageTitle(graphics, "screen.examplemod.page.relics", left, top);
        int y = top + 18;
        UICard.drawCard(graphics, left, y, width, 64, UIColor.PANEL_MEDIUM);
        graphics.drawCenteredString(this.font,
                Component.translatable("screen.examplemod.relics.empty"),
                left + width / 2, y + 20, UIColor.PAPER_WHITE);
        graphics.drawCenteredString(this.font,
                Component.translatable("screen.examplemod.relics.description"),
                left + width / 2, y + 36, UIColor.INK_GRAY);
        graphics.drawString(this.font,
                Component.translatable("screen.examplemod.page.coming_soon"),
                left, y + 52, UIColor.GOLD_PRIMARY);
    }

    private void drawCompactPageTitle(GuiGraphics graphics, String titleKey, int left, int top) {
        String title = Component.translatable(titleKey).getString();
        // Spaced letters for elegance
        StringBuilder spaced = new StringBuilder();
        for (int i = 0; i < title.length(); i++) {
            if (i > 0) spaced.append(" ");
            spaced.append(title.charAt(i));
        }
        graphics.drawString(this.font, spaced.toString(), left, top + 1, UIColor.IMPERIAL_GOLD);
        int titleWidth = this.font.width(spaced.toString());
        graphics.fill(left, top + 11, left + titleWidth, top + 12, UIColor.IMPERIAL_GOLD);
    }

    private void drawListCard(GuiGraphics graphics, int left, int top, int width, int height,
                              String titleKey, String detailKey) {
        UICard.drawCard(graphics, left, top, width, height, UIColor.PANEL_MEDIUM);
        graphics.drawString(this.font, Component.translatable(titleKey), left + 8, top + 5, UIColor.PAPER_WHITE);
        graphics.drawString(this.font, Component.translatable(detailKey), left + 8, top + 17, UIColor.INK_GRAY);
    }

    private void drawWrappedText(GuiGraphics graphics, Component text, int left, int top,
                                 int width, int color, int maxLines) {
        List<FormattedCharSequence> lines = this.font.split(text, width);
        for (int index = 0; index < Math.min(maxLines, lines.size()); index++) {
            graphics.drawString(this.font, lines.get(index), left, top + index * 11, color, false);
        }
    }

    private static String prettifyId(String id) {
        if (id == null || id.isBlank() || id.equals("none")) {
            return id == null || id.isBlank() ? "none" : id;
        }

        String[] words = id.replace('_', ' ').split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) {
                continue;
            }
            if (result.length() > 0) {
                result.append(' ');
            }
            result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return result.toString();
    }

    private static String formatNumber(long value) {
        if (value >= 1000000) {
            return String.format("%.1fM", value / 1_000_000.0);
        } else if (value >= 1000) {
            return String.format("%.1fK", value / 1_000.0);
        }
        return String.valueOf(value);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    private enum MenuPage {
        CULTIVATION("screen.examplemod.menu.cultivation"),
        SKILL_TREE("screen.examplemod.menu.skills"),
        STORY("screen.examplemod.menu.story"),
        SECT("screen.examplemod.menu.sect"),
        TECHNIQUES("screen.examplemod.page.techniques"),
        QUESTS("screen.examplemod.page.quests"),
        TALENTS("screen.examplemod.page.talents"),
        RELICS("screen.examplemod.page.relics");

        private final String labelKey;

        MenuPage(String labelKey) {
            this.labelKey = labelKey;
        }
    }
}