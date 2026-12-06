package sdams.gui.common;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.Locale;
import javax.swing.JComponent;

/**
 * A small pill label such as Paid, Pending, Present, Absent, Late or Resolved.
 * The colour follows the status text, so every module shows statuses the same way.
 */
public class StatusBadge extends JComponent {

    private static final int HEIGHT = 22;
    private static final int PADDING_X = 10;

    private String text = "";
    private Color fillColor = Theme.NEUTRAL_BG;
    private Color textColor = Theme.NEUTRAL_FG;

    /** Colour picked from the status text. */
    public StatusBadge(String status) {
        setStatus(status);
        setOpaque(false);
    }

    /** Explicit colours, for labels that are not statuses (for example a role chip). */
    public StatusBadge(String text, Color fill, Color textColor) {
        this.text = text == null ? "" : text;
        this.fillColor = fill;
        this.textColor = textColor;
        setOpaque(false);
    }

    public void setStatus(String status) {
        this.text = status == null ? "" : status;
        Color[] colors = colorsFor(this.text);
        this.fillColor = colors[0];
        this.textColor = colors[1];
        revalidate();
        repaint();
    }

    /** Returns {background, text colour} for a status. Unknown statuses are neutral grey. */
    public static Color[] colorsFor(String status) {
        String key = status == null ? "" : status.trim().toLowerCase(Locale.ROOT);
        if (key.equals("paid") || key.equals("present") || key.equals("resolved")
                || key.equals("active") || key.equals("approved")) {
            return new Color[] {Theme.GREEN_BG, Theme.GREEN_FG};
        }
        if (key.equals("pending") || key.equals("late") || key.equals("open")
                || key.equals("in progress")) {
            return new Color[] {Theme.AMBER_BG, Theme.AMBER_FG};
        }
        if (key.equals("absent") || key.equals("overdue") || key.equals("unpaid")
                || key.equals("rejected")) {
            return new Color[] {Theme.RED_BG, Theme.RED_FG};
        }
        return new Color[] {Theme.NEUTRAL_BG, Theme.NEUTRAL_FG};
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(Theme.FONT_CAPTION_BOLD);
        return new Dimension(fm.stringWidth(text) + 2 * PADDING_X, HEIGHT);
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
        Theme.smooth(g2);
        int w = getWidth();
        int h = getHeight();
        g2.setColor(fillColor);
        g2.fillRoundRect(0, 0, w, h, h, h);
        g2.setFont(Theme.FONT_CAPTION_BOLD);
        g2.setColor(textColor);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(text, (w - fm.stringWidth(text)) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
