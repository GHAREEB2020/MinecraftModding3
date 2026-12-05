package com.example.examplemod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** In-game editor: drag the preview, pick a corner, toggle it, and resize it. */
public final class CultivationHudScreen extends Screen {
    private boolean dragging;
    private int dragOffsetX;
    private int dragOffsetY;
    private int previewX;
    private int previewY = 60;
    private Button scaleButton;

    public CultivationHudScreen() {
        super(Component.translatable("screen.examplemod.hud.title"));
    }

    @Override
    protected void init() {
        previewX = Math.max(4, (this.width - CultivationHud.DESIGN_WIDTH) / 2);
        previewY = 60;
        int center = this.width / 2;
        int row = this.height - 56;
        addRenderableWidget(Button.builder(enabledLabel(), button -> {
            CultivationHudConfig.setEnabled(!CultivationHudConfig.isEnabled());
            button.setMessage(enabledLabel());
        }).bounds(center - 154, row, 98, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.examplemod.hud.left"),
                button -> CultivationHudConfig.setTopLeft()).bounds(center - 52, row, 98, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("screen.examplemod.hud.right"),
                button -> CultivationHudConfig.setTopRight(this.width,
                        (int) (CultivationHud.DESIGN_WIDTH * CultivationHudConfig.getScale())))
                .bounds(center + 50, row, 98, 20).build());
        addRenderableWidget(Button.builder(Component.literal("−"), button -> {
            CultivationHudConfig.changeScale(-0.1D);
            updateScaleLabel();
        }).bounds(center - 104, row + 24, 40, 20).build());
        scaleButton = Button.builder(scaleLabel(), button -> {
        }).bounds(center - 62, row + 24, 124, 20).build();
        addRenderableWidget(scaleButton);
        addRenderableWidget(Button.builder(Component.literal("+"), button -> {
            CultivationHudConfig.changeScale(0.1D);
            updateScaleLabel();
        }).bounds(center + 64, row + 24, 40, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.done"),
                button -> onClose()).bounds(center - 50, row + 48, 100, 20).build());
    }

    private static Component enabledLabel() {
        return Component.translatable(CultivationHudConfig.isEnabled()
                ? "screen.examplemod.hud.enabled" : "screen.examplemod.hud.disabled");
    }

    private static Component scaleLabel() {
        return Component.translatable("screen.examplemod.hud.scale",
                Math.round(CultivationHudConfig.getScale() * 100));
    }

    private void updateScaleLabel() {
        if (scaleButton != null) {
            scaleButton.setMessage(scaleLabel());
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int titleWidth = Math.min(280, this.width - 16);
        CultivationUi.drawPanel(graphics, (this.width - titleWidth) / 2, 9,
                titleWidth, 38, 0xF012211E);
        int controlsWidth = Math.min(326, this.width - 12);
        CultivationUi.drawPanel(graphics, (this.width - controlsWidth) / 2,
                this.height - 81, controlsWidth, 78, 0xF012211E);
        graphics.drawCenteredString(this.font, this.title, this.width / 2, 18, 0xFFE6D4A2);
        graphics.drawCenteredString(this.font,
                Component.translatable("screen.examplemod.hud.instructions"),
                this.width / 2, 34, 0xFFB9C8BE);
        if (CultivationHudConfig.isEnabled() && this.minecraft != null) {
            CultivationHud.drawAt(graphics, this.minecraft, previewX, previewY, true);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && this.minecraft != null && CultivationHudConfig.isEnabled()) {
            int w = (int) (CultivationHud.DESIGN_WIDTH * CultivationHudConfig.getScale());
            int h = (int) ((CultivationHud.DESIGN_HEIGHT + 16) * CultivationHudConfig.getScale());
            if (mouseX >= previewX && mouseX <= previewX + w
                    && mouseY >= previewY && mouseY <= previewY + h) {
                dragging = true;
                dragOffsetX = (int) mouseX - previewX;
                dragOffsetY = (int) mouseY - previewY;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (dragging && button == 0) {
            int x = (int) mouseX - dragOffsetX;
            int y = (int) mouseY - dragOffsetY;
            CultivationHudConfig.setPosition(x, y, this.width, this.height);
            previewX = CultivationHudConfig.getX(this.width);
            previewY = CultivationHudConfig.getY(this.height);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (button == 0 && dragging) {
            dragging = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
