package com.example.examplemod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.npc.Villager;

/**
 * Shared entity rendering utilities for player and villager models in UI screens.
 * Extracted from CultivationScreen and TeacherScreen to avoid duplication.
 */
public final class UIPlayerModel {
    private UIPlayerModel() {}

    /**
     * Render a player entity in inventory view (follows mouse).
     * Used for player model in CultivationScreen.
     */
    public static void renderPlayer(GuiGraphics graphics, int x, int y, int scale,
                                    int mouseX, int mouseY, Player player) {
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x, y, scale, mouseX - x, mouseY - y, player);
    }

    /**
     * Render a villager entity in inventory view (follows mouse).
     * Used for mentor portrait in TeacherScreen.
     */
    public static void renderVillager(GuiGraphics graphics, int x, int y, int scale,
                                      int mouseX, int mouseY, Villager villager) {
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x, y, scale, mouseX - x, mouseY - y, villager);
    }

    /**
     * Render any living entity in inventory view.
     */
    public static void renderLivingEntity(GuiGraphics graphics, int x, int y, int scale,
                                          int mouseX, int mouseY, LivingEntity entity) {
        InventoryScreen.renderEntityInInventoryFollowsMouse(graphics, x, y, scale, mouseX - x, mouseY - y, entity);
    }

    /**
     * Render a static entity (no mouse follow) - for preview/thumbnails.
     */
    public static void renderEntityStatic(GuiGraphics graphics, int x, int y, int scale,
                                          float yaw, float pitch, LivingEntity entity) {
        // Save pose
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 50.0);
        graphics.pose().scale(scale, scale, scale);
        graphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(180));
        graphics.pose().mulPose(com.mojang.math.Axis.YP.rotationDegrees(yaw));
        graphics.pose().mulPose(com.mojang.math.Axis.XP.rotationDegrees(pitch));

        // Render
        Minecraft.getInstance().getEntityRenderDispatcher().render(entity, 0, 0, 0, 0, 1.0F, graphics.pose(), graphics.bufferSource(), 15728880);

        graphics.pose().popPose();
    }

    /**
     * Get the client player for rendering.
     */
    public static Player getClientPlayer() {
        return Minecraft.getInstance().player;
    }

    /**
     * Get a villager entity by ID for mentor rendering.
     */
    public static Villager getVillagerById(int entityId) {
        var level = Minecraft.getInstance().level;
        if (level == null) return null;
        Entity entity = level.getEntity(entityId);
        return entity instanceof Villager ? (Villager) entity : null;
    }

    /**
     * Standard render positions for common UI layouts.
     */
    public static class Positions {
        /** CultivationScreen player model position */
        public static final int CULTIVATION_MODEL_X = 48;
        public static final int CULTIVATION_MODEL_Y_OFFSET = 10; // from content top
        public static final int CULTIVATION_MODEL_SCALE = 32;

        /** TeacherScreen villager portrait position */
        public static final int TEACHER_PORTRAIT_X_OFFSET = 52; // from panel left
        public static final int TEACHER_PORTRAIT_Y_OFFSET = 43; // from panel bottom
        public static final int TEACHER_PORTRAIT_SCALE = 31;
    }
}