package sdams.gui.common;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import javax.swing.JComponent;

/** The SDAMS logo mark: a crimson rounded square with a white S. Drawn in code, no image files. */
public final class BrandMark extends JComponent {

    private final int size;

    public BrandMark(int size) {
        this.size = size;
        setOpaque(false);
    }

    @Override
    public Dimension getPreferredSize() {
        return new Dimension(size, size);
    }

    @Override
    public Dimension getMinimumSize() {
        return getPreferredSize();
    }

    @Override
    public Dimension getMaximumSize() {
        return getPreferredSize();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        draw(g2, size);
        g2.dispose();
    }

    /** The same mark as an image, used for the window icon. */
    public static BufferedImage createImage(int size) {
        BufferedImage image = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = image.createGraphics();
        draw(g2, size);
        g2.dispose();
        return image;
    }

    private static void draw(Graphics2D g2, int size) {
        Theme.smooth(g2);
        int arc = Math.round(size * 0.3f);
        g2.setColor(Theme.CRIMSON);
        g2.fillRoundRect(0, 0, size, size, arc, arc);
        Font font = Theme.font(Font.BOLD, Math.round(size * 0.58f));
        g2.setFont(font);
        g2.setColor(Color.WHITE);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString("S", (size - fm.stringWidth("S")) / 2, (size - fm.getHeight()) / 2 + fm.getAscent());
    }
}
