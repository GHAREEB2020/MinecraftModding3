package com.example.examplemod.teacher;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import com.example.examplemod.client.CultivationUi;
import com.example.examplemod.client.UIPlayerModel;
import com.example.examplemod.client.UICard;
import com.example.examplemod.client.UIProgressBar;
import com.example.examplemod.client.UIColor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.Villager;

/** Pink/Black/Gold dialogue panel for meeting a cultivation mentor. */
public class TeacherScreen extends Screen {
    private final String teacherId;
    private final int entityId;
    private int ticksSinceRefresh;

    public TeacherScreen(String teacherId, int entityId) {
        super(Component.translatable("screen.examplemod.teacher.title"));
        this.teacherId = teacherId;
        this.entityId = entityId;
    }

    @Override
    public void tick() {
        super.tick();
        if (++ticksSinceRefresh >= 20) {
            ticksSinceRefresh = 0;
            TeacherNetworking.requestTeacherState(entityId, teacherId);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int width = Math.min(350, this.width - 20);
        int height = Math.min(190, this.height - 16);
        int left = (this.width - width) / 2;
        int top = (this.height - height) / 2;

        // Panel with nine-slice frame, Void Black background
        CultivationUi.drawPanel(graphics, left, top, width, height, UIColor.PANEL_DARK);

        // Title
        graphics.drawCenteredString(font, Component.translatable("screen.examplemod.teacher.title"),
                this.width / 2, top + 8, UIColor.GOLD_PRIMARY);
        // Divider (Gold Muted)
        graphics.fill(left + 14, top + 24, left + width - 14, top + 25, UIColor.GOLD_MUTED);

        TeacherArchetype teacher = TeacherArchetype.byId(teacherId);
        if (teacher == null) {
            graphics.drawCenteredString(font, Component.translatable("screen.examplemod.teacher.unavailable"),
                    this.width / 2, top + 70, UIColor.TEXT_PRIMARY);
            super.render(graphics, mouseX, mouseY, partialTick);
            return;
        }

        // Villager portrait area
        UICard.drawCard(graphics, left + 13, top + 34, 78, height - 66, UIColor.PANEL_MEDIUM);
        UICard.drawOutline(graphics, left + 13, top + 34, 78, height - 66, UIColor.GOLD_MUTED, 1);

        Entity entity = Minecraft.getInstance().level == null ? null
                : Minecraft.getInstance().level.getEntity(entityId);
        if (entity instanceof Villager villager) {
            UIPlayerModel.renderVillager(graphics,
                    left + 52, top + height - 43, 31,
                    mouseX, mouseY, villager);
        }

        int textX = left + 104;
        int textWidth = width - 118;

        // Mentor name
        graphics.drawString(font, teacher.displayName(), textX, top + 34, UIColor.GOLD_PRIMARY);

        // Intro
        drawWrapped(graphics, Component.translatable("screen.examplemod.teacher.intro." + teacher.id()),
                textX, top + 49, textWidth, UIColor.TEXT_PRIMARY, 3);

        // Requirement
        graphics.drawString(font, Component.translatable("screen.examplemod.teacher.requirement"),
                textX, top + 83, UIColor.PINK_PRIMARY);
        drawWrapped(graphics, Component.translatable("screen.examplemod.teacher.requirement." + teacher.id()),
                textX, top + 95, textWidth, UIColor.TEXT_SECONDARY, 2);

        // Exam
        graphics.drawString(font, Component.translatable("screen.examplemod.teacher.exam"),
                textX, top + 109, UIColor.PINK_PRIMARY);
        drawWrapped(graphics, Component.translatable("screen.examplemod.teacher.exam." + teacher.id()),
                textX, top + 121, textWidth, UIColor.TEXT_SECONDARY, 2);

        // Status & Progress
        TeacherNetworking.TeacherStatePacket state = TeacherClientData.get(teacherId);
        int status = state == null ? -1 : state.state();
        String statusKey = status < 0 ? "loading" : "state." + status;
        graphics.drawString(font, Component.translatable("screen.examplemod.teacher.status"),
                textX, top + height - 47, UIColor.TEXT_MUTED);
        int statusColor = (status == 3) ? UIColor.QI_CYAN : (status == 2 ? UIColor.PINK_PRIMARY : UIColor.GOLD_PRIMARY);
        graphics.drawString(font, Component.translatable("screen.examplemod.teacher." + statusKey),
                textX + 43, top + height - 47, statusColor);

        if (state != null && status == 2) {
            // Progress bar using UIProgressBar
            int barWidth = textWidth;
            int barY = top + height - 33;
            UIProgressBar.drawMentorTrial(graphics, textX, barY, barWidth, 6,
                    state.progress(), state.target(),
                    Component.translatable("screen.examplemod.teacher.progress",
                            state.progress(), state.target()).getString(),
                    font);
        }

        // Button or close hint
        int buttonY = top + height - 27;
        if (status == 1) {
            boolean hovered = mouseX >= left + width - 119 && mouseX <= left + width - 14
                    && mouseY >= buttonY && mouseY <= buttonY + 18;
            graphics.fill(left + width - 119, buttonY, left + width - 14, buttonY + 18,
                    hovered ? UIColor.PINK_LIGHT : UIColor.GOLD_PRIMARY);
            graphics.drawCenteredString(font,
                    Component.translatable("screen.examplemod.teacher.request_trial"),
                    left + width - 66, buttonY + 5, UIColor.TEXT_PRIMARY);
        } else {
            graphics.drawCenteredString(font, Component.translatable("screen.examplemod.teacher.close_hint"),
                    this.width / 2, top + height - 18, UIColor.TEXT_MUTED);
        }
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            TeacherNetworking.TeacherStatePacket state = TeacherClientData.get(teacherId);
            int height = Math.min(190, this.height - 16);
            int width = Math.min(350, this.width - 20);
            int left = (this.width - width) / 2;
            int top = (this.height - height) / 2;
            int buttonY = top + height - 27;
            if (state != null && state.state() == 1
                    && mouseX >= left + width - 119 && mouseX <= left + width - 14
                    && mouseY >= buttonY && mouseY <= buttonY + 18) {
                TeacherNetworking.requestTrial(entityId, teacherId);
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private void drawWrapped(GuiGraphics graphics, Component text, int x, int y, int width,
                             int color, int maxLines) {
        var lines = font.split(text, width);
        for (int i = 0; i < Math.min(maxLines, lines.size()); i++) {
            graphics.drawString(font, lines.get(i), x, y + i * 10, color, false);
        }
    }

    @Override public boolean isPauseScreen() { return false; }
}