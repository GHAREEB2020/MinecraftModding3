import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Generates the transparent nine-slice frame shared by the cultivation screens.
 * Run with: java tools/GenerateCultivationUiFrame.java
 */
public final class GenerateCultivationUiFrame {
    private static final int SIZE = 256;
    private static final int EDGE = 24;

    private GenerateCultivationUiFrame() {
    }

    public static void main(String[] args) throws Exception {
        BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);

        Color gold = new Color(226, 189, 114, 235);
        Color paleGold = new Color(255, 226, 157, 180);
        Color jade = new Color(91, 168, 140, 155);
        Color shadow = new Color(15, 12, 29, 220);

        // Transparent center lets each UI decide its own darkened panel tint.
        // A two-line perimeter and inset corners stay crisp under nine-slice scaling.
        g.setColor(shadow);
        g.setStroke(new BasicStroke(5f));
        g.drawRoundRect(2, 2, SIZE - 5, SIZE - 5, 25, 25);
        g.setColor(gold);
        g.setStroke(new BasicStroke(2.2f));
        g.drawRoundRect(3, 3, SIZE - 7, SIZE - 7, 23, 23);
        g.setColor(paleGold);
        g.setStroke(new BasicStroke(0.8f));
        g.drawRoundRect(7, 7, SIZE - 15, SIZE - 15, 19, 19);

        // Corner flourishes fit inside the fixed nine-slice corners.
        drawCorner(g, EDGE, EDGE, 1, 1, gold, paleGold, jade);
        drawCorner(g, SIZE - EDGE, EDGE, -1, 1, gold, paleGold, jade);
        drawCorner(g, EDGE, SIZE - EDGE, 1, -1, gold, paleGold, jade);
        drawCorner(g, SIZE - EDGE, SIZE - EDGE, -1, -1, gold, paleGold, jade);

        g.dispose();
        File output = new File("src/main/resources/assets/examplemod/textures/gui/cultivation_frame.png");
        File parent = output.getParentFile();
        if (parent != null) {
            parent.mkdirs();
        }
        ImageIO.write(image, "PNG", output);
    }

    private static void drawCorner(Graphics2D g, int x, int y, int sx, int sy,
                                   Color gold, Color paleGold, Color jade) {
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(gold);
        g.drawLine(x, y, x + sx * 15, y);
        g.drawLine(x, y, x, y + sy * 15);
        g.drawArc(x - (sx > 0 ? 2 : 18), y - (sy > 0 ? 2 : 18), 20, 20,
                sx * sy > 0 ? 0 : 90, 90);

        g.setColor(paleGold);
        g.drawLine(x + sx * 4, y + sy * 4, x + sx * 11, y + sy * 11);
        g.setColor(jade);
        g.fillOval(x + sx * 7 - 2, y + sy * 7 - 2, 4, 4);
        g.setColor(gold);
        g.fillOval(x + sx * 13 - 1, y + sy * 1 - 1, 3, 3);
        g.fillOval(x + sx * 1 - 1, y + sy * 13 - 1, 3, 3);
    }
}
