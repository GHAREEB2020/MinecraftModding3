package com.example.examplemod.client;

import com.example.examplemod.ExampleMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

/**
 * Shared visual language for all mod screens: translucent ink panels, a reusable
 * nine-slice gold/jade frame, and responsive sizes supplied by each screen.
 */
public final class CultivationUi {
    private static final ResourceLocation FRAME =
            new ResourceLocation(ExampleMod.MODID, "textures/gui/cultivation_frame.png");
    private static final int TEXTURE_SIZE = 256;
    private static final int SOURCE_EDGE = 24;

    private CultivationUi() {
    }

    public static void drawPanel(GuiGraphics graphics, int x, int y, int width, int height, int tint) {
        if (width <= 0 || height <= 0) {
            return;
        }
        graphics.fill(x + 3, y + 4, x + width + 3, y + height + 4, 0xC0080710);
        graphics.fill(x, y, x + width, y + height, tint);
        drawNineSlice(graphics, x, y, width, height);
    }

    private static void drawNineSlice(GuiGraphics graphics, int x, int y, int width, int height) {
        int edgeX = Math.min(SOURCE_EDGE, width / 2);
        int edgeY = Math.min(SOURCE_EDGE, height / 2);
        int[] dstX = {x, x + edgeX, x + width - edgeX};
        int[] dstY = {y, y + edgeY, y + height - edgeY};
        int[] dstW = {edgeX, width - edgeX * 2, edgeX};
        int[] dstH = {edgeY, height - edgeY * 2, edgeY};
        int[] srcX = {0, SOURCE_EDGE, TEXTURE_SIZE - SOURCE_EDGE};
        int[] srcY = {0, SOURCE_EDGE, TEXTURE_SIZE - SOURCE_EDGE};
        int[] srcW = {SOURCE_EDGE, TEXTURE_SIZE - SOURCE_EDGE * 2, SOURCE_EDGE};
        int[] srcH = {SOURCE_EDGE, TEXTURE_SIZE - SOURCE_EDGE * 2, SOURCE_EDGE};

        for (int row = 0; row < 3; row++) {
            for (int column = 0; column < 3; column++) {
                if (dstW[column] <= 0 || dstH[row] <= 0) {
                    continue;
                }
                graphics.blit(FRAME, dstX[column], dstY[row], dstW[column], dstH[row],
                        (float) srcX[column], (float) srcY[row],
                        srcW[column], srcH[row], TEXTURE_SIZE, TEXTURE_SIZE);
            }
        }
    }
}
