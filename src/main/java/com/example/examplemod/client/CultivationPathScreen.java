package com.example.examplemod.client;

import com.example.examplemod.cultivation.data.CultivationPath;
import com.example.examplemod.network.CultivationNetworking;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** First-join origin selection. The server remains authoritative for the choice. */
public class CultivationPathScreen extends Screen {
    private int selectedPath;
    private int selectedBranch;

    public CultivationPathScreen() {
        super(Component.translatable("screen.examplemod.race.title"));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int panelWidth = Math.min(430, this.width - 24);
        int panelHeight = Math.min(224, this.height - 20);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        // Panel with nine-slice frame, Void Black background
        CultivationUi.drawPanel(graphics, left, top, panelWidth, panelHeight, UIColor.PANEL_DARK);

        // Title
        graphics.drawCenteredString(font, title, this.width / 2, top + 9, UIColor.GOLD_PRIMARY);
        // Subtitle
        graphics.drawCenteredString(font, Component.translatable("screen.examplemod.race.subtitle"),
                this.width / 2, top + 23, UIColor.TEXT_SECONDARY);
        // Divider line (Gold Muted)
        graphics.fill(left + 16, top + 39, left + panelWidth - 16, top + 40, UIColor.GOLD_MUTED);

        CultivationPath[] paths = CultivationPath.values();
        int listX = left + 14;
        int listY = top + 49;
        int cardWidth = Math.min(155, panelWidth / 2 - 20);
        int cardHeight = 25;

        for (int i = 0; i < paths.length; i++) {
            int x = listX;
            int y = listY + i * 29;
            boolean active = i == selectedPath;
            boolean hovered = mouseX >= x && mouseX < x + cardWidth && mouseY >= y && mouseY < y + cardHeight;

            // Background
            if (active) {
                graphics.fill(x, y, x + cardWidth, y + cardHeight, UIColor.PANEL_MEDIUM);
            } else if (hovered) {
                graphics.fill(x, y, x + cardWidth, y + cardHeight, UIColor.PANEL_LIGHT);
            } else {
                graphics.fill(x, y, x + cardWidth, y + cardHeight, UIColor.PANEL_DARK);
            }

            // Left indicator bar
            if (active) {
                graphics.fill(x, y, x + 3, y + cardHeight, UIColor.GOLD_PRIMARY);
            } else if (hovered) {
                graphics.fill(x, y, x + 2, y + cardHeight, UIColor.PINK_DARK);
            } else {
                graphics.fill(x, y, x + 1, y + cardHeight, UIColor.OUTLINE);
            }

            // Text
            int textColor = active ? UIColor.TEXT_PRIMARY : (hovered ? UIColor.GOLD_HIGHLIGHT : UIColor.TEXT_MUTED);
            graphics.drawString(font, Component.translatable(CultivationPath.translationKey(paths[i].id())),
                    x + 9, y + 8, textColor);
        }

        CultivationPath path = paths[selectedPath];
        String[] branches = CultivationPath.branches(path);
        int detailsX = left + cardWidth + 32;
        int detailsWidth = panelWidth - (detailsX - left) - 16;

        // Path name
        graphics.drawString(font, Component.translatable(CultivationPath.translationKey(path.id())),
                detailsX, listY + 2, UIColor.GOLD_PRIMARY);

        // Cultivation method
        drawWrapped(graphics, Component.translatable(CultivationPath.methodTranslationKey(path.id())),
                detailsX, listY + 18, detailsWidth, UIColor.TEXT_SECONDARY, 2);

        // Origin Gift
        graphics.drawString(font, Component.translatable("screen.examplemod.race.origin_gift"),
                detailsX, listY + 42, UIColor.PINK_PRIMARY);
        drawWrapped(graphics, Component.translatable(CultivationPath.giftTranslationKey(path.id())),
                detailsX, listY + 54, detailsWidth, UIColor.TEXT_PRIMARY, 2);

        // Branch selector
        int branchY = listY + 80;
        graphics.drawString(font, Component.translatable("screen.examplemod.race.branch"),
                detailsX, branchY, UIColor.PINK_PRIMARY);
        int selectorY = branchY + 13;
        int arrowWidth = 20;
        int selectorWidth = detailsWidth - arrowWidth * 2 - 8;

        drawArrowButton(graphics, detailsX, selectorY, arrowWidth, "<",
                mouseX >= detailsX && mouseX < detailsX + arrowWidth
                        && mouseY >= selectorY && mouseY < selectorY + 23);

        // Selector background
        graphics.fill(detailsX + arrowWidth + 4, selectorY,
                detailsX + arrowWidth + 4 + selectorWidth, selectorY + 23, UIColor.PANEL_DARK);
        UICard.drawOutline(graphics, detailsX + arrowWidth + 4, selectorY, selectorWidth, 23, UIColor.GOLD_MUTED, 1);

        graphics.drawCenteredString(font,
                Component.translatable("screen.examplemod.branch." + branches[selectedBranch]),
                detailsX + arrowWidth + 4 + selectorWidth / 2, selectorY + 7, UIColor.TEXT_PRIMARY);

        drawArrowButton(graphics, detailsX + detailsWidth - arrowWidth, selectorY, arrowWidth, ">",
                mouseX >= detailsX + detailsWidth - arrowWidth && mouseX < detailsX + detailsWidth
                        && mouseY >= selectorY && mouseY < selectorY + 23);

        // Branch gift description
        drawWrapped(graphics, Component.translatable(
                        CultivationPath.branchGiftTranslationKey(branches[selectedBranch])),
                detailsX, selectorY + 28, detailsWidth, UIColor.TEXT_SECONDARY, 3);

        // Confirm button
        int buttonY = top + panelHeight - 31;
        boolean confirmHovered = mouseX >= left + panelWidth - 111 && mouseX <= left + panelWidth - 14
                && mouseY >= buttonY && mouseY <= buttonY + 20;
        graphics.fill(left + panelWidth - 111, buttonY, left + panelWidth - 14, buttonY + 20,
                confirmHovered ? UIColor.PINK_LIGHT : UIColor.GOLD_PRIMARY);
        graphics.drawCenteredString(font, Component.translatable("screen.examplemod.race.confirm"),
                left + panelWidth - 62, buttonY + 6, UIColor.TEXT_PRIMARY);
        graphics.drawCenteredString(font, Component.translatable("screen.examplemod.race.confirm_hint"),
                left + panelWidth / 2, buttonY + 6, UIColor.TEXT_MUTED);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0) return super.mouseClicked(mouseX, mouseY, button);
        int panelWidth = Math.min(430, this.width - 24);
        int panelHeight = Math.min(224, this.height - 20);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int listX = left + 14;
        int listY = top + 49;
        int cardWidth = Math.min(155, panelWidth / 2 - 20);
        int detailsX = left + cardWidth + 32;
        int detailsWidth = panelWidth - (detailsX - left) - 16;
        int selectorY = listY + 80 + 13;

        for (int i = 0; i < CultivationPath.values().length; i++) {
            int y = listY + i * 29;
            if (mouseX >= listX && mouseX < listX + cardWidth && mouseY >= y && mouseY < y + 25) {
                selectedPath = i;
                selectedBranch = 0;
                return true;
            }
        }

        if (mouseY >= selectorY && mouseY < selectorY + 23) {
            if (mouseX >= detailsX && mouseX < detailsX + 20) {
                selectedBranch = (selectedBranch + CultivationPath.branches(
                        CultivationPath.values()[selectedPath]).length - 1)
                        % CultivationPath.branches(CultivationPath.values()[selectedPath]).length;
                return true;
            }
            if (mouseX >= detailsX + detailsWidth - 20 && mouseX < detailsX + detailsWidth) {
                selectedBranch = (selectedBranch + 1)
                        % CultivationPath.branches(CultivationPath.values()[selectedPath]).length;
                return true;
            }
        }

        int buttonY = top + panelHeight - 31;
        if (mouseY >= buttonY && mouseY < buttonY + 20) {
            if (mouseX > left + panelWidth - 111) {
                String[] branches = CultivationPath.branches(CultivationPath.values()[selectedPath]);
                CultivationNetworking.chooseCultivationPath(
                        CultivationPath.values()[selectedPath].id(), branches[selectedBranch]);
                CultivationClientData.requestLatest();
                onClose();
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void drawArrowButton(GuiGraphics graphics, int x, int y, int width, String label, boolean hovered) {
        graphics.fill(x, y, x + width, y + 23, hovered ? UIColor.PANEL_LIGHT : UIColor.PANEL_DARK);
        UICard.drawOutline(graphics, x, y, width, 23, hovered ? UIColor.GOLD_PRIMARY : UIColor.GOLD_MUTED, 1);
        graphics.drawCenteredString(font, Component.literal(label), x + width / 2, y + 7, UIColor.TEXT_PRIMARY);
    }

    private void drawWrapped(GuiGraphics graphics, Component text, int x, int y, int width, int color, int maxLines) {
        var lines = font.split(text, width);
        for (int i = 0; i < Math.min(lines.size(), maxLines); i++) {
            graphics.drawString(font, lines.get(i), x, y + i * 10, color, false);
        }
    }

    @Override public boolean isPauseScreen() { return false; }

    @Override
    public void onClose() {
        // The first-origin ceremony stays open until the server accepts a choice.
    }
}