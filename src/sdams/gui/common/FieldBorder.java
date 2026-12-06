package sdams.gui.common;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JComponent;
import javax.swing.JTextArea;
import javax.swing.border.Border;
import javax.swing.text.JTextComponent;

/** Rounded 1px input border that turns crimson on focus and red on error. */
final class FieldBorder implements Border {

    private static final Insets INSETS = new Insets(9, 12, 9, 12);
    private static final Color PLACEHOLDER = new Color(0x8B93A1);

    @Override
    public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        int arc = Theme.RADIUS_CONTROL * 2;

        // The text field fills its whole rectangle; repaint the four corners outside the
        // rounded outline with the colour behind the field so it looks right on any surface.
        Area corners = new Area(new Rectangle2D.Float(x, y, width, height));
        corners.subtract(new Area(new RoundRectangle2D.Float(x, y, width, height, arc, arc)));
        g2.setColor(backgroundBehind(c));
        g2.fill(corners);

        boolean error = Boolean.TRUE.equals(((JComponent) c).getClientProperty(Inputs.ERROR_KEY));
        boolean focused = c.hasFocus();
        Color color = error ? Theme.DANGER : focused ? Theme.CRIMSON : Theme.BORDER_STRONG;
        float stroke = (error || focused) ? 2f : 1f;
        g2.setColor(color);
        g2.setStroke(new BasicStroke(stroke));
        int inset = Math.round(stroke / 2f);
        g2.drawRoundRect(x + inset, y + inset, width - 1 - 2 * inset, height - 1 - 2 * inset, arc, arc);
        paintPlaceholder(c, g2, x, y, height);
        g2.dispose();
    }

    /** Draws the hint set with Inputs.setPlaceholder while the field is empty. */
    private void paintPlaceholder(Component c, Graphics2D g2, int x, int y, int height) {
        if (!(c instanceof JTextComponent)) {
            return;
        }
        JTextComponent field = (JTextComponent) c;
        Object hint = field.getClientProperty(Inputs.PLACEHOLDER_KEY);
        if (!(hint instanceof String) || field.getDocument().getLength() > 0) {
            return;
        }
        g2.setFont(field.getFont());
        g2.setColor(PLACEHOLDER);
        FontMetrics fm = g2.getFontMetrics();
        int baseline = (field instanceof JTextArea)
                ? y + INSETS.top + fm.getAscent()
                : y + (height - fm.getHeight()) / 2 + fm.getAscent();
        g2.drawString((String) hint, x + INSETS.left, baseline);
    }

    /** The colour visible behind the field: a Card is white, otherwise the first opaque ancestor. */
    private static Color backgroundBehind(Component c) {
        for (Container p = c.getParent(); p != null; p = p.getParent()) {
            if (p instanceof Card) {
                return Theme.WHITE;
            }
            if (p.isOpaque()) {
                return p.getBackground();
            }
        }
        return Theme.WHITE;
    }

    @Override
    public Insets getBorderInsets(Component c) {
        return (Insets) INSETS.clone();
    }

    @Override
    public boolean isBorderOpaque() {
        return false;
    }
}
