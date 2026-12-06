package sdams.gui.common;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.swing.JButton;

/**
 * The application's button. We paint it ourselves so the crimson looks the same
 * on every operating system (native look and feels often ignore button colours).
 *
 * Four kinds: PRIMARY (crimson, the main action), SECONDARY (outlined), GHOST (text
 * only) and DANGER (crimson outline, for cancel or delete). Text only; no icons.
 */
public class StyledButton extends JButton {

    public enum Kind { PRIMARY, SECONDARY, GHOST, DANGER }

    private static final int PADDING_X = 20;
    private static final int MIN_WIDTH = 88;

    private final Kind kind;
    private boolean hover;

    public StyledButton(String text, Kind kind) {
        super(text);
        this.kind = kind;
        setFont(Theme.FONT_BODY_BOLD);
        setMargin(new Insets(0, 0, 0, 0));
        setFocusPainted(false);
        setBorderPainted(false);
        setContentAreaFilled(false);
        setOpaque(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                hover = true;
                repaint();
            }

            @Override
            public void mouseExited(MouseEvent e) {
                hover = false;
                repaint();
            }
        });
    }

    public static StyledButton primary(String text) {
        return new StyledButton(text, Kind.PRIMARY);
    }

    public static StyledButton secondary(String text) {
        return new StyledButton(text, Kind.SECONDARY);
    }

    public static StyledButton ghost(String text) {
        return new StyledButton(text, Kind.GHOST);
    }

    public static StyledButton danger(String text) {
        return new StyledButton(text, Kind.DANGER);
    }

    @Override
    public Dimension getPreferredSize() {
        FontMetrics fm = getFontMetrics(getFont());
        return new Dimension(Math.max(MIN_WIDTH, fm.stringWidth(getText()) + 2 * PADDING_X), Theme.BUTTON_HEIGHT);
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
        int arc = Theme.RADIUS_CONTROL * 2;
        boolean enabled = isEnabled();
        boolean pressed = enabled && getModel().isPressed();
        boolean hot = enabled && hover;

        Color fill = null;
        Color edge = null;
        Color text;
        if (!enabled) {
            text = new Color(0x9AA1AE);
            if (kind == Kind.PRIMARY) {
                fill = Theme.BORDER;
            } else if (kind == Kind.SECONDARY || kind == Kind.DANGER) {
                edge = Theme.BORDER;
            }
        } else if (kind == Kind.PRIMARY) {
            fill = pressed ? Theme.CRIMSON_PRESSED : hot ? Theme.CRIMSON_HOVER : Theme.CRIMSON;
            text = Color.WHITE;
        } else if (kind == Kind.SECONDARY) {
            fill = pressed ? Theme.NEUTRAL_BG : hot ? Theme.PAGE_GRAY : Theme.WHITE;
            edge = Theme.BORDER_STRONG;
            text = Theme.TEXT;
        } else if (kind == Kind.DANGER) {
            fill = pressed ? Theme.RED_BG : hot ? Theme.CRIMSON_TINT : Theme.WHITE;
            edge = Theme.CRIMSON;
            text = Theme.CRIMSON;
        } else {
            fill = pressed ? Theme.CRIMSON_TINT : hot ? Theme.PAGE_GRAY : null;
            text = Theme.CRIMSON;
        }

        if (fill != null) {
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, w, h, arc, arc);
        }
        if (edge != null) {
            g2.setColor(edge);
            g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);
        }
        if (enabled && isFocusOwner()) {
            g2.setColor(new Color(0x1F, 0x24, 0x30, 110));
            g2.setStroke(new BasicStroke(2f));
            g2.drawRoundRect(2, 2, w - 5, h - 5, arc - 2, arc - 2);
        }
        g2.setFont(getFont());
        g2.setColor(text);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(getText(), (w - fm.stringWidth(getText())) / 2, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
