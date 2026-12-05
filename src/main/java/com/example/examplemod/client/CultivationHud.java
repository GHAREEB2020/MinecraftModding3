package com.example.examplemod.client;

import com.example.examplemod.ExampleMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** A compact Pink/Black/Gold player HUD for health and Qi. */
@Mod.EventBusSubscriber(modid = ExampleMod.MODID, value = Dist.CLIENT)
public final class CultivationHud {
    public static final int DESIGN_WIDTH = 220;
    public static final int DESIGN_HEIGHT = 48;

    private CultivationHud() {}

    @SubscribeEvent
    public static void render(RenderGuiOverlayEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.options.hideGui || !CultivationHudConfig.isEnabled()) {
            return;
        }
        draw(event.getGuiGraphics(), minecraft, event.getWindow().getGuiScaledWidth(),
                event.getWindow().getGuiScaledHeight(), false);
    }

    public static void draw(GuiGraphics graphics, Minecraft minecraft, int screenWidth,
                            int screenHeight, boolean editing) {
        int left = CultivationHudConfig.getX(screenWidth);
        int top = CultivationHudConfig.getY(screenHeight);
        drawAt(graphics, minecraft, left, top, editing);
    }

    /** Draws the HUD at an explicit position, used for an unobstructed editor preview. */
    public static void drawAt(GuiGraphics graphics, Minecraft minecraft, int left, int top,
                              boolean editing) {
        double scale = CultivationHudConfig.getScale();

        graphics.pose().pushPose();
        graphics.pose().translate(left, top, 0.0D);
        graphics.pose().scale((float) scale, (float) scale, 1.0F);

        // Panel with nine-slice gold frame, Void Black background
        CultivationUi.drawPanel(graphics, 0, 0, DESIGN_WIDTH, DESIGN_HEIGHT, UIColor.PANEL_DARK);

        // Pink accent line at top
        graphics.fill(5, 5, 7, DESIGN_HEIGHT - 5, UIColor.PINK_PRIMARY);

        // Title
        Component title = Component.translatable("hud.examplemod.cultivation");
        graphics.drawString(minecraft.font, title, 12, 5, UIColor.GOLD_PRIMARY, false);

        // Divider line (Gold Muted)
        graphics.fill(12, 16, DESIGN_WIDTH - 9, 17, UIColor.GOLD_MUTED);

        // HP Bar using UIProgressBar preset
        float health = minecraft.player.getHealth();
        float maxHealth = minecraft.player.getMaxHealth();
        UIProgressBar.drawHP(graphics, 12, 21, 105, 7, health, maxHealth,
                Component.translatable("hud.examplemod.health", format(health), format(maxHealth)).getString(),
                minecraft.font);

        // Qi Bar using UIProgressBar preset
        CultivationClientData.Snapshot snapshot = CultivationClientData.getSnapshot();
        long qi = snapshot == null ? 0L : snapshot.currentQi();
        long maxQi = snapshot == null ? 0L : snapshot.maxQi();
        UIProgressBar.drawQi(graphics, 12, 33, 105, 7, qi, maxQi,
                Component.translatable("hud.examplemod.qi", compact(qi), compact(maxQi)).getString(),
                minecraft.font);

        // Realm/Stage indicator (NEW - below bars)
        if (snapshot != null) {
            String realmText = prettifyId(snapshot.realmId()) + " · Stage " + (snapshot.stage() + 1) + "/9";
            graphics.drawString(minecraft.font, realmText, 12, 42, UIColor.GOLD_PRIMARY, false);
        }

        if (editing) {
            graphics.fill(0, DESIGN_HEIGHT + 2, DESIGN_WIDTH, DESIGN_HEIGHT + 14, 0xE9121918);
            graphics.drawCenteredString(minecraft.font,
                    Component.translatable("hud.examplemod.drag_hint"),
                    DESIGN_WIDTH / 2, DESIGN_HEIGHT + 4, UIColor.GOLD_HIGHLIGHT);
        }
        graphics.pose().popPose();
    }

    private static String prettifyId(String id) {
        if (id == null || id.isBlank() || id.equals("none")) {
            return id == null || id.isBlank() ? "none" : id;
        }
        String[] words = id.replace('_', ' ').split(" ");
        StringBuilder result = new StringBuilder();
        for (String word : words) {
            if (word.isEmpty()) continue;
            if (result.length() > 0) result.append(' ');
            result.append(Character.toUpperCase(word.charAt(0))).append(word.substring(1));
        }
        return result.toString();
    }

    private static String format(float value) {
        return value == Math.floor(value) ? Integer.toString((int) value) : String.format("%.1f", value);
    }

    private static String compact(long value) {
        return value >= 1_000_000L ? String.format("%.1fM", value / 1_000_000.0D)
                : value >= 10_000L ? String.format("%.1fK", value / 1_000.0D)
                : Long.toString(value);
    }
}