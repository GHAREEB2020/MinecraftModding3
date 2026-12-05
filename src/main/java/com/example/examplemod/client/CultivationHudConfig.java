package com.example.examplemod.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.minecraft.client.Minecraft;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/** Client-only saved settings for the cultivation HUD. */
public final class CultivationHudConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = Minecraft.getInstance().gameDirectory.toPath()
            .resolve("config").resolve("examplemod_hud.json");
    private static Settings settings = load();

    private CultivationHudConfig() {
    }

    public static boolean isEnabled() {
        return settings.enabled;
    }

    public static void setEnabled(boolean enabled) {
        settings.enabled = enabled;
        save();
    }

    public static double getScale() {
        return settings.scale;
    }

    public static void changeScale(double amount) {
        settings.scale = Math.max(0.65D, Math.min(1.6D, settings.scale + amount));
        save();
    }

    public static int getX(int screenWidth) {
        return clamp((int) Math.round(settings.x * screenWidth), screenWidth,
                (int) Math.ceil(CultivationHud.DESIGN_WIDTH * settings.scale));
    }

    public static int getY(int screenHeight) {
        return clamp((int) Math.round(settings.y * screenHeight), screenHeight,
                (int) Math.ceil((CultivationHud.DESIGN_HEIGHT + 16) * settings.scale));
    }

    public static void setPosition(int x, int y, int screenWidth, int screenHeight) {
        int width = (int) Math.ceil(CultivationHud.DESIGN_WIDTH * settings.scale);
        int height = (int) Math.ceil((CultivationHud.DESIGN_HEIGHT + 16) * settings.scale);
        settings.x = screenWidth <= 0 ? 0.02D : clamp(x, screenWidth, width) / (double) screenWidth;
        settings.y = screenHeight <= 0 ? 0.05D : clamp(y, screenHeight, height) / (double) screenHeight;
        save();
    }

    public static void setTopLeft() {
        settings.x = 0.02D;
        settings.y = 0.05D;
        save();
    }

    public static void setTopRight(int screenWidth, int scaledHudWidth) {
        settings.x = Math.max(0.01D, (screenWidth - scaledHudWidth - 8.0D) / screenWidth);
        settings.y = 0.05D;
        save();
    }

    private static int clamp(int value, int dimension, int contentSize) {
        return Math.max(2, Math.min(value, Math.max(2, dimension - contentSize - 2)));
    }

    private static Settings load() {
        try {
            Files.createDirectories(FILE.getParent());
            if (Files.exists(FILE)) {
                try (Reader reader = Files.newBufferedReader(FILE)) {
                    Settings loaded = GSON.fromJson(reader, Settings.class);
                    if (loaded != null) {
                        loaded.scale = Math.max(0.65D, Math.min(1.6D, loaded.scale));
                        loaded.x = Math.max(0.0D, Math.min(1.0D, loaded.x));
                        loaded.y = Math.max(0.0D, Math.min(1.0D, loaded.y));
                        return loaded;
                    }
                }
            }
        } catch (Exception ignored) {
            // Keep defaults if the optional client config cannot be read.
        }
        return new Settings();
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer writer = Files.newBufferedWriter(FILE)) {
                GSON.toJson(settings, writer);
            }
        } catch (Exception ignored) {
            // A config write failure should not prevent the client from playing.
        }
    }

    private static final class Settings {
        private boolean enabled = true;
        private double scale = 1.0D;
        private double x = 0.02D;
        private double y = 0.05D;
    }
}
