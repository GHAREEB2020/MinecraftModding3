package com.example.examplemod.client;

import com.example.examplemod.ExampleMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.Font;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * Scripture Scroll panel archetype for the Cultivation Profile screen.
 * Implements the ancient paper material with cloud borders, seal stamps,
 * and brush-stroke dividers as specified in the Ink & Cinnabar design.
 */
public final class UIScriptureScroll {
    private UIScriptureScroll() {}

    // ===== TEXTURE RESOURCES =====
    private static final ResourceLocation SCROLL_PAPER =
            new ResourceLocation(ExampleMod.MODID, "textures/gui/scripture/scroll_paper.png");
    private static final ResourceLocation CLOUD_BORDER =
            new ResourceLocation(ExampleMod.MODID, "textures/gui/scripture/cloud_border.png");
    private static final ResourceLocation SEAL_CINNABAR =
            new ResourceLocation(ExampleMod.MODID, "textures/gui/scripture/seal_cinnabar.png");
    private static final ResourceLocation DRAGON_PEARL =
            new ResourceLocation(ExampleMod.MODID, "textures/gui/scripture/dragon_pearl.png");
    private static final ResourceLocation LOTUS_DIVIDER =
            new ResourceLocation(ExampleMod.MODID, "textures/gui/scripture/lotus_divider.png");
    private static final ResourceLocation TRIGRAM_SET =
            new ResourceLocation(ExampleMod.MODID, "textures/gui/scripture/trigram_set.png");
    private static final ResourceLocation JADE_FRAME =
            new ResourceLocation(ExampleMod.MODID, "textures/gui/scripture/jade_frame.png");

    // ===== NINE-SLICE CONSTANTS =====
    private static final int PAPER_TEXTURE_SIZE = 256;
    private static final int PAPER_EDGE = 32;
    private static final int BORDER_TEXTURE_SIZE = 128;
    private static final int BORDER_EDGE = 16;
    private static final int FRAME_TEXTURE_SIZE = 128;
    private static final int FRAME_EDGE = 16;

    // ===== LAYOUT CONSTANTS =====
    public static final int MIN_WIDTH = 400;
    public static final int MIN_HEIGHT = 280;
    public static final int MAX_WIDTH = 600;
    public static final int MAX_HEIGHT = 420;
    public static final int ASPECT_NUMERATOR = 3;
    public static final int ASPECT_DENOMINATOR = 2; // 1.5:1 ratio

    // ===== ANIMATION =====
    private static long lastAnimationTime = 0;
    private static float pearlPulsePhase = 0f;
    private static float sealPulsePhase = 0f;

    /**
     * Draw the complete scripture scroll panel with all decorative elements.
     *
     * @param graphics GuiGraphics context
     * @param x Left position
     * @param y Top position
     * @param width Panel width
     * @param height Panel height
     * @param leftSealKey Translation key for left seal (or null)
     * @param rightSealKey Translation key for right seal (or null)
     * @param titleKey Translation key for main title
     * @param subtitleKey Translation key for subtitle (or null)
     * @param font Minecraft font
     * @param partialTick Partial tick for animation
     */
    public static void drawScrollPanel(GuiGraphics graphics, int x, int y, int width, int height,
                                       String leftSealKey, String rightSealKey,
                                       String titleKey, String subtitleKey,
                                       Font font, float partialTick) {
        updateAnimations(partialTick);

        // Clamp to valid ranges
        width = Mth.clamp(width, MIN_WIDTH, MAX_WIDTH);
        height = Mth.clamp(height, MIN_HEIGHT, MAX_HEIGHT);

        // 1. Drop shadow (void black, 75% opacity)
        graphics.fill(x + 4, y + 6, x + width + 4, y + height + 6, 0xBF0A050A);

        // 2. Ancient paper background (nine-slice)
        drawPaperBackground(graphics, x, y, width, height);

        // 3. Cloud border frame (nine-slice)
        drawCloudBorder(graphics, x, y, width, height);

        // 4. Top seals (cinnabar)
        if (leftSealKey != null) {
            drawSeal(graphics, x + 18, y + 14, leftSealKey, font, true, partialTick);
        }
        if (rightSealKey != null) {
            drawSeal(graphics, x + width - 18 - 32, y + 14, rightSealKey, font, false, partialTick);
        }

        // 5. Title with trigram wraps
        drawTitle(graphics, x, y, width, titleKey, subtitleKey, font);

        // 6. Top divider (brush stroke)
        drawBrushDivider(graphics, x + 24, y + 52, width - 48);

        // 7. Bottom divider (brush stroke)
        drawBrushDivider(graphics, x + 24, y + height - 30, width - 48);

        // 8. Dragon pearl corners (animated)
        drawDragonPearls(graphics, x, y, width, height, partialTick);

        // 9. Corner trigram marks
        drawCornerTrigrams(graphics, x, y, width, height);
    }

    /**
     * Draw the content area background (for the inner content region).
     * Uses a lighter paper tone with subtle vertical fiber.
     */
    public static void drawContentArea(GuiGraphics graphics, int x, int y, int width, int height) {
        // Subtle inner panel - slightly lighter paper
        graphics.fill(x, y, x + width, y + height, 0xE01E0A1E);

        // Vertical fiber lines (procedural)
        for (int i = 0; i < width; i += 16) {
            int alpha = 0x10 + (int) (Math.sin(i * 0.3) * 0x08);
            graphics.fill(x + i, y, x + i + 1, y + height, (alpha << 24) | 0x2A102A);
        }
    }

    /**
     * Draw a section header with cloud motif and lotus dividers.
     * Format: ☁ LABEL ☁
     */
    public static void drawSectionHeader(GuiGraphics graphics, Font font, String labelKey,
                                         int x, int y, int width, int textColor) {
        String label = net.minecraft.network.chat.Component.translatable(labelKey).getString();
        int labelWidth = font.width(label);

        // Cloud motif prefix/suffix
        String cloudPrefix = "☁ "; // ☁
        String cloudSuffix = " ☁";
        int cloudWidth = font.width(cloudPrefix);

        int totalWidth = cloudWidth * 2 + labelWidth;
        int startX = x + (width - totalWidth) / 2;

        // Draw cloud prefix
        graphics.drawString(font, cloudPrefix, startX, y, UIColor.CINNABAR, false);
        // Draw label
        graphics.drawString(font, label, startX + cloudWidth, y, textColor, false);
        // Draw cloud suffix
        graphics.drawString(font, cloudSuffix, startX + cloudWidth + labelWidth, y, UIColor.CINNABAR, false);

        // Lotus dividers on sides
        int dividerY = y + 10;
        int leftDividerX = startX - 20;
        int rightDividerX = startX + totalWidth + 4;

        // Draw lotus divider texture (or procedural fallback)
        drawLotusDivider(graphics, leftDividerX, dividerY, true);
        drawLotusDivider(graphics, rightDividerX, dividerY, false);
    }

    /**
     * Draw a brush-stroke divider line (tapered, gold).
     */
    public static void drawBrushDivider(GuiGraphics graphics, int x, int y, int width) {
        // Main gold line
        graphics.fill(x, y, x + width, y + 1, UIColor.IMPERIAL_GOLD);

        // Tapered ends (fade out)
        for (int i = 0; i < 12; i++) {
            int alpha = 0xFF - (i * 0x14);
            int color = (alpha << 24) | (UIColor.IMPERIAL_GOLD & 0xFFFFFF);
            graphics.fill(x + i, y, x + i + 1, y + 1, color);
            graphics.fill(x + width - i - 1, y, x + width - i, y + 1, color);
        }

        // Subtle second line (ink bleed effect)
        graphics.fill(x + 12, y + 1, x + width - 12, y + 2, 0x40E6C300);
    }

    /**
     * Draw the portrait frame with jade material and dragon pearl corners.
     */
    public static void drawPortraitFrame(GuiGraphics graphics, int x, int y, int width, int height,
                                         float partialTick) {
        // Jade frame background (nine-slice)
        drawNineSlice(graphics, JADE_FRAME, x, y, width, height,
                FRAME_TEXTURE_SIZE, FRAME_EDGE, FRAME_EDGE, FRAME_EDGE, FRAME_EDGE,
                0xFFFFFFFF);

        // Inner content area (for player model)
        int innerX = x + FRAME_EDGE;
        int innerY = y + FRAME_EDGE;
        int innerW = width - FRAME_EDGE * 2;
        int innerH = height - FRAME_EDGE * 2;

        // Subtle inner glow
        graphics.fill(innerX, innerY, innerX + innerW, innerY + innerH, 0x300D1A14);

        // Dragon pearl corners (animated pulse)
        float pulse = 0.85f + 0.15f * (float) Math.sin(pearlPulsePhase);
        int pearlSize = 12;
        int pearlAlpha = (int) (0xCC * pulse);

        // Top-left
        graphics.blit(DRAGON_PEARL, x - 4, y - 4, pearlSize, pearlSize,
                0, 0, 32, 32, 32, 32);
        // Top-right
        graphics.blit(DRAGON_PEARL, x + width - 8, y - 4, pearlSize, pearlSize,
                0, 0, 32, 32, 32, 32);
        // Bottom-left
        graphics.blit(DRAGON_PEARL, x - 4, y + height - 8, pearlSize, pearlSize,
                0, 0, 32, 32, 32, 32);
        // Bottom-right
        graphics.blit(DRAGON_PEARL, x + width - 8, y + height - 8, pearlSize, pearlSize,
                0, 0, 32, 32, 32, 32);
    }

    /**
     * Draw a meridian-style Qi progress bar (carved jade channel with cyan flow).
     */
    public static void drawMeridianBar(GuiGraphics graphics, int x, int y, int width, int height,
                                       double current, double max, Font font, float partialTick) {
        if (width <= 0 || height <= 0) return;

        // Channel background (dark jade)
        int channelBg = 0xFF0D1A14;
        graphics.fill(x, y, x + width, y + height, channelBg);

        // Channel border (antique gold, carved look)
        int borderColor = UIColor.ANTIQUE_GOLD;
        graphics.fill(x, y, x + width, y + 1, borderColor); // Top
        graphics.fill(x, y + height - 1, x + width, y + height, borderColor); // Bottom
        graphics.fill(x, y, x + 1, y + height, borderColor); // Left
        graphics.fill(x + width - 1, y, x + width, y + height, borderColor); // Right

        // Inner channel
        int innerX = x + 2;
        int innerY = y + 2;
        int innerW = width - 4;
        int innerH = height - 4;

        if (innerW <= 0 || innerH <= 0) return;

        // Channel depth (darker)
        graphics.fill(innerX, innerY, innerX + innerW, innerY + innerH, 0xFF08100C);

        // Flow fill (spirit cyan, animated)
        if (max > 0 && current > 0) {
            double ratio = Math.min(1.0, current / max);
            int filledW = (int) Math.round(innerW * ratio);

            // Animated flow offset
            float flowOffset = (partialTick * 0.5f) % 16f;

            // Draw filled portion with animated particles
            for (int i = 0; i < filledW; i += 4) {
                float particlePhase = (i + flowOffset) / 16f;
                float alpha = 0.6f + 0.4f * (float) Math.sin(particlePhase * Math.PI * 2);
                int particleAlpha = (int) (0xFF * alpha);
                int particleColor = (particleAlpha << 24) | (UIColor.SPIRIT_CYAN & 0xFFFFFF);

                int segW = Math.min(4, filledW - i);
                graphics.fill(innerX + i, innerY, innerX + i + segW, innerY + innerH, particleColor);
            }

            // Highlight line at flow front
            if (filledW > 0) {
                int highlightX = innerX + filledW - 1;
                graphics.fill(highlightX, innerY, highlightX + 2, innerY + innerH, 0xFFFFFFFF);
            }
        }

        // Threshold marks (gold inlay at 25%, 50%, 75%)
        for (double threshold : new double[]{0.25, 0.5, 0.75}) {
            int markX = x + (int) (width * threshold);
            graphics.fill(markX - 1, y, markX + 1, y + height, UIColor.IMPERIAL_GOLD);
        }

        // Value label (right-aligned)
        if (font != null) {
            String label = String.format("%,d / %,d", (long) current, (long) max);
            int labelWidth = font.width(label);
            int labelX = x + width - labelWidth - 8;
            int labelY = y + (height - 8) / 2;
            // Label background
            graphics.fill(labelX - 4, labelY - 2, labelX + labelWidth + 4, labelY + 10, 0xCC0A050A);
            graphics.drawString(font, label, labelX, labelY, UIColor.PAPER_WHITE, false);
        }
    }

    /**
     * Draw a breakthrough progress bar (gradient gold→cinnabar).
     */
    public static void drawBreakthroughBar(GuiGraphics graphics, int x, int y, int width, int height,
                                           double progress, double max, Font font) {
        if (width <= 0 || height <= 0) return;

        // Background
        graphics.fill(x, y, x + width, y + height, 0xFF2A0A1A);

        // Border
        graphics.fill(x, y, x + width, y + 1, UIColor.IMPERIAL_GOLD);
        graphics.fill(x, y + height - 1, x + width, y + height, UIColor.IMPERIAL_GOLD);
        graphics.fill(x, y, x + 1, y + height, UIColor.IMPERIAL_GOLD);
        graphics.fill(x + width - 1, y, x + width, y + height, UIColor.IMPERIAL_GOLD);

        int innerX = x + 2;
        int innerY = y + 2;
        int innerW = width - 4;
        int innerH = height - 4;

        if (innerW <= 0 || innerH <= 0) return;

        graphics.fill(innerX, innerY, innerX + innerW, innerY + innerH, 0xFF1A0510);

        if (max > 0 && progress > 0) {
            double ratio = Math.min(1.0, progress / max);
            int filledW = (int) Math.round(innerW * ratio);

            // Gold→Cinnabar gradient (4 segments)
            int segments = Math.min(4, Math.max(1, filledW / 8));
            for (int i = 0; i < segments; i++) {
                float t = segments > 1 ? (float) i / (segments - 1) : 1f;
                int color = lerpColor(UIColor.IMPERIAL_GOLD, UIColor.CINNABAR, t);
                int segX = innerX + (int) (filledW * (i / (float) segments));
                int segW = (int) (filledW * ((i + 1) / (float) segments)) - (int) (filledW * (i / (float) segments));
                if (i == segments - 1) segW = filledW - (segX - innerX);
                graphics.fill(segX, innerY, segX + segW, innerY + innerH, color);
            }
        }

        // Label
        if (font != null) {
            String label = String.format("%.0f%%", max > 0 ? (progress / max * 100) : 0);
            int labelWidth = font.width(label);
            int labelX = x + (width - labelWidth) / 2;
            int labelY = y + (height - 8) / 2;
            graphics.fill(labelX - 4, labelY - 2, labelX + labelWidth + 4, labelY + 10, 0xCC0A050A);
            graphics.drawString(font, label, labelX, labelY, UIColor.GOLD_HIGHLIGHT, false);
        }
    }

    // ===== PRIVATE HELPER METHODS =====

    private static void updateAnimations(float partialTick) {
        long now = System.currentTimeMillis();
        if (lastAnimationTime == 0) {
            lastAnimationTime = now;
        }
        float delta = (now - lastAnimationTime + partialTick * 16.66f) / 1000f;
        lastAnimationTime = now;

        pearlPulsePhase += delta * 2.5f; // 2.5 rad/s
        sealPulsePhase += delta * 1.8f;  // 1.8 rad/s
    }

    private static void drawPaperBackground(GuiGraphics graphics, int x, int y, int width, int height) {
        // Nine-slice paper texture
        drawNineSlice(graphics, SCROLL_PAPER, x, y, width, height,
                PAPER_TEXTURE_SIZE, PAPER_EDGE, PAPER_EDGE, PAPER_EDGE, PAPER_EDGE,
                0xFFFFFFFF);
    }

    private static void drawCloudBorder(GuiGraphics graphics, int x, int y, int width, int height) {
        // Nine-slice cloud border (imperial gold tint)
        drawNineSlice(graphics, CLOUD_BORDER, x - 2, y - 2, width + 4, height + 4,
                BORDER_TEXTURE_SIZE, BORDER_EDGE, BORDER_EDGE, BORDER_EDGE, BORDER_EDGE,
                UIColor.IMPERIAL_GOLD);
    }

    private static void drawSeal(GuiGraphics graphics, int x, int y, String sealKey,
                                 Font font, boolean isLeft, float partialTick) {
        // Seal background (cinnabar texture)
        int sealSize = 32;
        graphics.blit(SEAL_CINNABAR, x, y, sealSize, sealSize,
                0, 0, 64, 64, 64, 64);

        // Animated pulse
        float pulse = 0.9f + 0.1f * (float) Math.sin(sealPulsePhase);
        int pulseAlpha = (int) (0x40 * pulse);
        graphics.fill(x, y, x + sealSize, y + sealSize, (pulseAlpha << 24) | (UIColor.CINNABAR & 0xFFFFFF));

        // Seal text (single character or abbreviation)
        if (font != null && sealKey != null) {
            String text = net.minecraft.network.chat.Component.translatable(sealKey).getString();
            // Take first character for seal
            String sealChar = text.isEmpty() ? "印" : text.substring(0, 1);
            int textWidth = font.width(sealChar);
            int textX = x + (sealSize - textWidth) / 2;
            int textY = y + (sealSize - 8) / 2;
            graphics.drawString(font, sealChar, textX, textY, UIColor.GOLD_HIGHLIGHT, false);
        }
    }

    private static void drawTitle(GuiGraphics graphics, int x, int y, int width,
                                  String titleKey, String subtitleKey, Font font) {
        // Main title with trigram wraps
        String title = net.minecraft.network.chat.Component.translatable(titleKey).getString();
        // Add letter spacing
        StringBuilder spaced = new StringBuilder();
        for (int i = 0; i < title.length(); i++) {
            if (i > 0) spaced.append("   "); // 3 spaces between letters
            spaced.append(title.charAt(i));
        }
        String spacedTitle = spaced.toString();

        String trigramLeft = "☰"; // ☰
        String trigramRight = "☷"; // ☷
        String fullTitle = trigramLeft + "  " + spacedTitle + "  " + trigramRight;

        int titleWidth = font.width(fullTitle);
        int titleX = x + (width - titleWidth) / 2;
        int titleY = y + 12;

        graphics.drawString(font, fullTitle, titleX, titleY, UIColor.IMPERIAL_GOLD, false);

        // Subtitle
        if (subtitleKey != null && font != null) {
            String subtitle = net.minecraft.network.chat.Component.translatable(subtitleKey).getString();
            int subWidth = font.width(subtitle);
            int subX = x + (width - subWidth) / 2;
            int subY = titleY + 13;
            graphics.drawString(font, subtitle, subX, subY, UIColor.INK_GRAY, false);
        }
    }

    private static void drawDragonPearls(GuiGraphics graphics, int x, int y, int width, int height,
                                         float partialTick) {
        float pulse = 0.85f + 0.15f * (float) Math.sin(pearlPulsePhase);
        int pearlSize = 14;
        int alpha = (int) (0xE0 * pulse);

        // Four corners, slightly outside the panel
        int offset = 6;

        // Top-left
        drawPearl(graphics, x - offset, y - offset, pearlSize, alpha);
        // Top-right
        drawPearl(graphics, x + width - pearlSize + offset, y - offset, pearlSize, alpha);
        // Bottom-left
        drawPearl(graphics, x - offset, y + height - pearlSize + offset, pearlSize, alpha);
        // Bottom-right
        drawPearl(graphics, x + width - pearlSize + offset, y + height - pearlSize + offset, pearlSize, alpha);
    }

    private static void drawPearl(GuiGraphics graphics, int x, int y, int size, int alpha) {
        graphics.blit(DRAGON_PEARL, x, y, size, size,
                0, 0, 32, 32, 32, 32);
        // Inner glow
        graphics.fill(x + 2, y + 2, x + size - 2, y + size - 2,
                (alpha << 24) | (UIColor.SPIRIT_CYAN & 0xFFFFFF));
    }

    private static void drawCornerTrigrams(GuiGraphics graphics, int x, int y, int width, int height) {
        // Small trigram marks at inner corners
        int trigramSize = 10;
        int margin = 14;

        // Top-left: Heaven (☰) - index 0
        drawTrigram(graphics, x + margin, y + margin, trigramSize, 0);
        // Top-right: Lake (☱) - index 1
        drawTrigram(graphics, x + width - margin - trigramSize, y + margin, trigramSize, 1);
        // Bottom-left: Mountain (☶) - index 6
        drawTrigram(graphics, x + margin, y + height - margin - trigramSize, trigramSize, 6);
        // Bottom-right: Earth (☷) - index 7
        drawTrigram(graphics, x + width - margin - trigramSize, y + height - margin - trigramSize, trigramSize, 7);
    }

    private static void drawTrigram(GuiGraphics graphics, int x, int y, int size, int index) {
        // Trigram set is 256x32, 8 trigrams of 32x32 each
        int srcX = index * 32;
        graphics.blit(TRIGRAM_SET, x, y, size, size,
                srcX, 0, 32, 32, 256, 32);
    }

    private static void drawLotusDivider(GuiGraphics graphics, int x, int y, boolean left) {
        // Procedural lotus: diamond shape with center dot
        int s = 6;
        int color = UIColor.IMPERIAL_GOLD;

        if (left) {
            // Left lotus points right
            graphics.fill(x + s, y, x + s + 1, y + 1, color);
            graphics.fill(x + s - 1, y + 1, x + s + 2, y + 2, color);
            graphics.fill(x + s - 2, y + 2, x + s + 3, y + 3, color);
            graphics.fill(x + s - 1, y + 3, x + s + 2, y + 4, color);
            graphics.fill(x + s, y + 4, x + s + 1, y + 5, color);
            // Center
            graphics.fill(x + s, y + 2, x + s + 1, y + 3, UIColor.CINNABAR);
        } else {
            // Right lotus points left
            graphics.fill(x, y, x + 1, y + 1, color);
            graphics.fill(x - 1, y + 1, x + 2, y + 2, color);
            graphics.fill(x - 2, y + 2, x + 3, y + 3, color);
            graphics.fill(x - 1, y + 3, x + 2, y + 4, color);
            graphics.fill(x, y + 4, x + 1, y + 5, color);
            // Center
            graphics.fill(x, y + 2, x + 1, y + 3, UIColor.CINNABAR);
        }
    }

    private static void drawNineSlice(GuiGraphics graphics, ResourceLocation texture,
                                      int x, int y, int width, int height,
                                      int textureSize, int edgeLeft, int edgeTop,
                                      int edgeRight, int edgeBottom, int tint) {
        int edgeX1 = Math.min(edgeLeft, width / 2);
        int edgeX2 = Math.min(edgeRight, width / 2);
        int edgeY1 = Math.min(edgeTop, height / 2);
        int edgeY2 = Math.min(edgeBottom, height / 2);

        int midW = width - edgeX1 - edgeX2;
        int midH = height - edgeY1 - edgeY2;

        int srcEdgeX1 = edgeLeft;
        int srcEdgeX2 = textureSize - edgeRight;
        int srcEdgeY1 = edgeTop;
        int srcEdgeY2 = textureSize - edgeBottom;
        int srcMidW = textureSize - edgeLeft - edgeRight;
        int srcMidH = textureSize - edgeTop - edgeBottom;

        // Corners
        blitNineSlice(graphics, texture, x, y, edgeX1, edgeY1, 0, 0, srcEdgeX1, srcEdgeY1, textureSize, textureSize, tint);
        blitNineSlice(graphics, texture, x + width - edgeX2, y, edgeX2, edgeY1, srcEdgeX2, 0, edgeRight, srcEdgeY1, textureSize, textureSize, tint);
        blitNineSlice(graphics, texture, x, y + height - edgeY2, edgeX1, edgeY2, 0, srcEdgeY2, srcEdgeX1, edgeBottom, textureSize, textureSize, tint);
        blitNineSlice(graphics, texture, x + width - edgeX2, y + height - edgeY2, edgeX2, edgeY2, srcEdgeX2, srcEdgeY2, edgeRight, edgeBottom, textureSize, textureSize, tint);

        // Edges
        if (midW > 0) {
            blitNineSlice(graphics, texture, x + edgeX1, y, midW, edgeY1, srcEdgeX1, 0, srcMidW, srcEdgeY1, textureSize, textureSize, tint);
            blitNineSlice(graphics, texture, x + edgeX1, y + height - edgeY2, midW, edgeY2, srcEdgeX1, srcEdgeY2, srcMidW, edgeBottom, textureSize, textureSize, tint);
        }
        if (midH > 0) {
            blitNineSlice(graphics, texture, x, y + edgeY1, edgeX1, midH, 0, srcEdgeY1, srcEdgeX1, srcMidH, textureSize, textureSize, tint);
            blitNineSlice(graphics, texture, x + width - edgeX2, y + edgeY1, edgeX2, midH, srcEdgeX2, srcEdgeY1, edgeRight, srcMidH, textureSize, textureSize, tint);
        }

        // Center
        if (midW > 0 && midH > 0) {
            blitNineSlice(graphics, texture, x + edgeX1, y + edgeY1, midW, midH,
                    srcEdgeX1, srcEdgeY1, srcMidW, srcMidH, textureSize, textureSize, tint);
        }
    }

    private static void blitNineSlice(GuiGraphics graphics, ResourceLocation texture,
                                      int x, int y, int w, int h,
                                      int u, int v, int uw, int vh,
                                      int texW, int texH, int tint) {
        if (w <= 0 || h <= 0) return;
        graphics.blit(texture, x, y, w, h, u, v, uw, vh, texW, texH);
    }

    private static int lerpColor(int start, int end, float t) {
        int sr = (start >> 16) & 0xFF;
        int sg = (start >> 8) & 0xFF;
        int sb = start & 0xFF;
        int er = (end >> 16) & 0xFF;
        int eg = (end >> 8) & 0xFF;
        int eb = end & 0xFF;
        int r = (int) (sr + (er - sr) * t);
        int g = (int) (sg + (eg - sg) * t);
        int b = (int) (sb + (eb - sb) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}