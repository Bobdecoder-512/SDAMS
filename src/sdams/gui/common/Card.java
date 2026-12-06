package sdams.gui.common;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.RoundRectangle2D;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;

/**
 * The white surface with a 1px border that holds tables, forms and figures.
 *
 * Usage: new Card("Title") then setContent(yourComponent). Pass padding 0 when
 * the content (a table, for example) should touch the card's edges.
 */
public class Card extends JPanel {

    public static final int DEFAULT_PADDING = Theme.LG;

    private final JLabel titleLabel;
    private JComponent content;

    public Card() {
        this(null, DEFAULT_PADDING);
    }

    public Card(String title) {
        this(title, DEFAULT_PADDING);
    }

    public Card(String title, int padding) {
        super(new BorderLayout(0, Theme.MD));
        setOpaque(false); // we paint the rounded surface ourselves
        setBorder(BorderFactory.createEmptyBorder(padding, padding, padding, padding));
        if (title != null) {
            titleLabel = new JLabel(title);
            titleLabel.setFont(Theme.FONT_CARD_TITLE);
            titleLabel.setForeground(Theme.TEXT);
            add(titleLabel, BorderLayout.NORTH);
        } else {
            titleLabel = null;
        }
    }

    /** Replaces whatever is in the card's body. */
    public void setContent(JComponent component) {
        if (content != null) {
            remove(content);
        }
        content = component;
        if (component != null) {
            add(component, BorderLayout.CENTER);
        }
        revalidate();
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        int arc = Theme.RADIUS_CARD * 2;
        g2.setColor(Theme.WHITE);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        g2.dispose();
    }

    /** Children (a table touching the edges, for example) must not spill over the rounded corners. */
    @Override
    protected void paintChildren(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        int arc = Theme.RADIUS_CARD * 2;
        g2.clip(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), arc, arc));
        super.paintChildren(g2);
        g2.dispose();
    }

    /** The 1px outline is drawn last so nothing inside the card can cover it. */
    @Override
    public void paint(Graphics g) {
        super.paint(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        int arc = Theme.RADIUS_CARD * 2;
        g2.setColor(Theme.BORDER);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, arc, arc);
        g2.dispose();
    }
}
