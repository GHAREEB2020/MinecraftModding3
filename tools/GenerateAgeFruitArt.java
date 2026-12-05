import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.List;

/**
 * Dependency-free pixel-art generator for the Age Fruit item textures.
 * Run with: java tools/GenerateAgeFruitArt.java
 */
public final class GenerateAgeFruitArt {
    private static final int SIZE = 32;
    private static final List<Fruit> FRUITS = List.of(
            new Fruit("jade_dew_pear", "Jade Dew Pear", 0xFF45B77A, 0xFF164E3E, 0xFFB7F5B8, 0xFFE4D56D, 0),
            new Fruit("vermilion_sun_peach", "Vermilion Sun Peach", 0xFFFF755E, 0xFF8C2E4C, 0xFFFFD29C, 0xFFFFC24F, 1),
            new Fruit("azure_moon_plum", "Azure Moon Plum", 0xFF657FE0, 0xFF293B83, 0xFFC4D8FF, 0xFFB9E8FF, 2),
            new Fruit("golden_marrow_apricot", "Golden Marrow Apricot", 0xFFFFB52E, 0xFF9B5421, 0xFFFFEE9A, 0xFF8CE0A4, 3),
            new Fruit("purple_cloud_grapes", "Purple Cloud Grapes", 0xFF9B67D2, 0xFF503279, 0xFFE6C7FF, 0xFF91D98C, 4),
            new Fruit("thunderheart_fruit", "Thunderheart Fruit", 0xFF35C9DB, 0xFF155072, 0xFFC5FFFF, 0xFFFFE66B, 5),
            new Fruit("dragonblood_pomegranate", "Dragonblood Pomegranate", 0xFFD8324D, 0xFF711E37, 0xFFFFA28D, 0xFF54BD69, 6),
            new Fruit("spiritfrost_apple", "Spiritfrost Apple", 0xFFA7E8F5, 0xFF4E91B3, 0xFFFFFFFF, 0xFF8FE5C5, 7),
            new Fruit("dawnstar_fruit", "Dawnstar Fruit", 0xFF35B7A6, 0xFF17615D, 0xFFB7FFE2, 0xFFFFD465, 8),
            new Fruit("immortal_peach", "Immortal Peach", 0xFFFFB4C4, 0xFF9E547D, 0xFFFFF1D1, 0xFFFFD36E, 9)
    );

    private GenerateAgeFruitArt() {}

    public static void main(String[] args) throws Exception {
        File textureDir = new File("src/main/resources/assets/examplemod/textures/item");
        File itemModelDir = new File("src/main/resources/assets/examplemod/models/item");
        File blockModelDir = new File("src/main/resources/assets/examplemod/models/block");
        File blockstateDir = new File("src/main/resources/assets/examplemod/blockstates");
        File conceptDir = new File("صور");
        textureDir.mkdirs();
        itemModelDir.mkdirs();
        blockModelDir.mkdirs();
        blockstateDir.mkdirs();
        conceptDir.mkdirs();
        for (Fruit fruit : FRUITS) {
            ImageIO.write(createFruit(fruit), "PNG", new File(textureDir, fruit.id + ".png"));
            String itemModel = """
                    {
                      "parent": "minecraft:item/generated",
                      "textures": { "layer0": "examplemod:item/%s" }
                    }
                    """.formatted(fruit.id);
            String blockModel = """
                    {
                      "parent": "minecraft:block/cross",
                      "textures": { "cross": "examplemod:item/%s" }
                    }
                    """.formatted(fruit.id);
            String blockstate = """
                    {
                      "multipart": [
                        { "apply": { "model": "examplemod:block/%s_fruit" } }
                      ]
                    }
                    """.formatted(fruit.id);
            java.nio.file.Files.writeString(new File(itemModelDir, fruit.id + ".json").toPath(), itemModel);
            java.nio.file.Files.writeString(new File(blockModelDir, fruit.id + "_fruit.json").toPath(), blockModel);
            java.nio.file.Files.writeString(new File(blockstateDir, fruit.id + "_fruit.json").toPath(), blockstate);
        }
        ImageIO.write(createSheet(), "PNG", new File(conceptDir, "AgeFruits_Concept_Sheet.png"));
    }

    private static BufferedImage createFruit(Fruit fruit) {
        BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        // Tiny stem and a pair of leaves make the silhouette read as a fruit, not a bead.
        line(image, 16, 6, 16, 2, 0xFF68432A);
        polygon(image, new int[]{15, 15, 10, 6, 13, 7, 17, 12}, fruit.leaf);
        polygon(image, new int[]{17, 14, 21, 6, 20, 12, 17, 16}, shade(fruit.leaf, 0.76));

        int left = 5, right = 27, top = 7, bottom = 28;
        for (int y = top; y <= bottom; y++) {
            for (int x = left; x <= right; x++) {
                double nx = (x - 16.0D) / 10.4D;
                double ny = (y - 18.0D) / 9.4D;
                double widthAdjust = switch (fruit.shape) {
                    case 0 -> 0.88D + 0.18D * ((y - top) / (double) (bottom - top)); // pear shoulders
                    case 3 -> 1.0D - 0.08D * Math.abs(ny); // apple/apricot dimples
                    default -> 1.0D;
                };
                nx /= widthAdjust;
                double d = nx * nx + ny * ny;
                if (d > 1.0D) continue;
                if (fruit.shape == 1 && y == top && Math.abs(x - 16) < 2) continue; // peach cleft

                double light = Math.max(0.0D, Math.min(1.0D, 1.12D - 0.34D * nx - 0.38D * ny));
                int color = blend(fruit.shadow, fruit.base, Math.min(1.0D, light));
                double spec = Math.pow(Math.max(0.0D, 1.0D - ((nx + 0.34D) * (nx + 0.34D) * 15
                        + (ny + 0.48D) * (ny + 0.48D) * 20)), 2.0D);
                if (spec > 0.0D) color = blend(color, fruit.highlight, Math.min(0.9D, spec));
                if (d > 0.82D) color = blend(color, fruit.shadow, 0.38D);
                image.setRGB(x, y, color);
            }
        }

        // Signature markings, kept bold enough to survive inventory-size rendering.
        switch (fruit.shape) {
            case 1 -> {
                line(image, 16, 11, 14, 20, 0xA0FFE6A1);
                line(image, 14, 20, 17, 26, 0xA0FFE6A1);
            }
            case 2 -> {
                pixel(image, 21, 13, accent(fruit));
                pixel(image, 22, 14, accent(fruit));
                pixel(image, 20, 15, accent(fruit));
                pixel(image, 21, 16, accent(fruit));
            }
            case 3 -> {
                line(image, 13, 13, 16, 11, fruit.highlight);
                line(image, 16, 11, 19, 13, fruit.highlight);
            }
            case 4 -> {
                sphere(image, 13, 11, 6, fruit.base, fruit.shadow, fruit.highlight);
                sphere(image, 19, 15, 6, fruit.base, fruit.shadow, fruit.highlight);
                sphere(image, 13, 20, 6, fruit.base, fruit.shadow, fruit.highlight);
                sphere(image, 19, 23, 6, fruit.base, fruit.shadow, fruit.highlight);
                pixel(image, 16, 9, fruit.leaf);
            }
            case 5 -> {
                line(image, 12, 12, 18, 22, accent(fruit));
                line(image, 21, 11, 15, 22, accent(fruit));
                line(image, 14, 24, 20, 18, fruit.highlight);
            }
            case 6 -> {
                for (int i = 0; i < 5; i++) pixel(image, 13 + i, 9 + (i % 2), fruit.leaf);
                pixel(image, 12, 10, fruit.leaf);
                pixel(image, 19, 10, fruit.leaf);
            }
            case 7 -> {
                line(image, 12, 14, 18, 20, fruit.highlight);
                line(image, 18, 14, 12, 20, fruit.highlight);
                pixel(image, 15, 17, 0xFFFFFFFF);
            }
            case 8 -> {
                pixel(image, 16, 13, accent(fruit));
                pixel(image, 15, 14, accent(fruit));
                pixel(image, 17, 14, accent(fruit));
                pixel(image, 14, 15, accent(fruit));
                pixel(image, 18, 15, accent(fruit));
                pixel(image, 15, 16, accent(fruit));
                pixel(image, 17, 16, accent(fruit));
                pixel(image, 16, 17, accent(fruit));
            }
            case 9 -> {
                line(image, 11, 18, 21, 18, 0xBFFFF4C3);
                line(image, 16, 12, 16, 25, 0xBFFFF4C3);
                pixel(image, 21, 13, fruit.highlight);
            }
            default -> {
                pixel(image, 11, 13, fruit.highlight);
                pixel(image, 20, 19, fruit.highlight);
            }
        }
        return image;
    }

    private static BufferedImage createSheet() {
        int cellW = 184, cellH = 196;
        BufferedImage sheet = new BufferedImage(cellW * 5, cellH * 2, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = sheet.createGraphics();
        g.setColor(new Color(15, 27, 24));
        g.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        for (int i = 0; i < FRUITS.size(); i++) {
            Fruit fruit = FRUITS.get(i);
            int x = (i % 5) * cellW, y = (i / 5) * cellH;
            g.setColor(new Color(28, 48, 41));
            g.fillRoundRect(x + 10, y + 10, cellW - 20, cellH - 20, 16, 16);
            g.setColor(new Color(184, 150, 80));
            g.drawRoundRect(x + 10, y + 10, cellW - 20, cellH - 20, 16, 16);
            BufferedImage fruitImage = createFruit(fruit);
            g.drawImage(fruitImage, x + 52, y + 30, 80, 80, null);
            g.setFont(new Font("SansSerif", Font.BOLD, 14));
            g.setColor(new Color(242, 224, 179));
            drawCentered(g, fruit.name, x + cellW / 2, y + 136);
            g.setFont(new Font("SansSerif", Font.PLAIN, 11));
            g.setColor(new Color(147, 190, 166));
            drawCentered(g, "MURIM AGE FRUIT", x + cellW / 2, y + 158);
        }
        g.dispose();
        return sheet;
    }

    private static void drawCentered(Graphics2D g, String text, int centerX, int baselineY) {
        FontMetrics metrics = g.getFontMetrics();
        g.drawString(text, centerX - metrics.stringWidth(text) / 2, baselineY);
    }

    private static void sphere(BufferedImage image, int cx, int cy, int radius, int base, int shadow, int highlight) {
        for (int y = cy - radius; y <= cy + radius; y++) {
            for (int x = cx - radius; x <= cx + radius; x++) {
                double d = ((x - cx) * (x - cx) + (y - cy) * (y - cy)) / (double) (radius * radius);
                if (d <= 1) image.setRGB(x, y, blend(shadow, base, Math.max(0, 1.0D - d * 0.65D)));
            }
        }
        pixel(image, cx - 1, cy - 2, highlight);
    }

    private static void polygon(BufferedImage image, int[] xy, int color) {
        int minY = SIZE, maxY = 0;
        for (int i = 1; i < xy.length; i += 2) { minY = Math.min(minY, xy[i]); maxY = Math.max(maxY, xy[i]); }
        for (int y = minY; y <= maxY; y++) {
            for (int x = 0; x < SIZE; x++) {
                boolean inside = false;
                for (int i = 0, j = xy.length - 2; i < xy.length; j = i, i += 2) {
                    int xi = xy[i], yi = xy[i + 1], xj = xy[j], yj = xy[j + 1];
                    if ((yi > y) != (yj > y) && x < (xj - xi) * (y - yi) / (double) (yj - yi) + xi) inside = !inside;
                }
                if (inside) pixel(image, x, y, color);
            }
        }
    }

    private static void line(BufferedImage image, int x0, int y0, int x1, int y1, int color) {
        int dx = Math.abs(x1 - x0), sx = x0 < x1 ? 1 : -1;
        int dy = -Math.abs(y1 - y0), sy = y0 < y1 ? 1 : -1, err = dx + dy;
        while (true) {
            pixel(image, x0, y0, color);
            if (x0 == x1 && y0 == y1) break;
            int e2 = 2 * err;
            if (e2 >= dy) { err += dy; x0 += sx; }
            if (e2 <= dx) { err += dx; y0 += sy; }
        }
    }

    private static void pixel(BufferedImage image, int x, int y, int color) {
        if (x >= 0 && y >= 0 && x < SIZE && y < SIZE) image.setRGB(x, y, color);
    }

    private static int blend(int a, int b, double t) {
        t = Math.max(0, Math.min(1, t));
        int r = (int) (((a >> 16) & 255) * (1 - t) + ((b >> 16) & 255) * t);
        int g = (int) (((a >> 8) & 255) * (1 - t) + ((b >> 8) & 255) * t);
        int bl = (int) ((a & 255) * (1 - t) + (b & 255) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }

    private static int shade(int color, double scale) {
        int r = (int) (((color >> 16) & 255) * scale);
        int g = (int) (((color >> 8) & 255) * scale);
        int b = (int) ((color & 255) * scale);
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }

    private record Fruit(String id, String name, int base, int shadow, int highlight, int leaf, int shape) {}

    private static int accent(Fruit fruit) {
        return fruit.highlight;
    }
}
