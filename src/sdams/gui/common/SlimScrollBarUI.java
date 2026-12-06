package sdams.gui.common;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JScrollBar;
import javax.swing.plaf.ComponentUI;
import javax.swing.plaf.basic.BasicScrollBarUI;

/** A thin, button-less scroll bar that matches the flat look of the application. */
public final class SlimScrollBarUI extends BasicScrollBarUI {

    private static final Color THUMB = new Color(0xC4C9D2);
    private static final Color THUMB_HOT = new Color(0x9AA1AE);

    /** Called by Swing when this class is registered as the scroll bar UI (see Theme.install). */
    public static ComponentUI createUI(JComponent c) {
        return new SlimScrollBarUI();
    }

    @Override
    protected JButton createDecreaseButton(int orientation) {
        return emptyButton();
    }

    @Override
    protected JButton createIncreaseButton(int orientation) {
        return emptyButton();
    }

    private static JButton emptyButton() {
        JButton button = new JButton();
        Dimension zero = new Dimension(0, 0);
        button.setPreferredSize(zero);
        button.setMinimumSize(zero);
        button.setMaximumSize(zero);
        return button;
    }

    @Override
    protected void paintTrack(Graphics g, JComponent c, Rectangle bounds) {
        g.setColor(Theme.WHITE);
        g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
    }

    @Override
    protected void paintThumb(Graphics g, JComponent c, Rectangle bounds) {
        if (bounds.isEmpty() || !scrollbar.isEnabled()) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        g2.setColor(isThumbRollover() || isDragging ? THUMB_HOT : THUMB);
        int inset = 2;
        if (scrollbar.getOrientation() == JScrollBar.VERTICAL) {
            g2.fillRoundRect(bounds.x + inset, bounds.y, bounds.width - 2 * inset, bounds.height, 6, 6);
        } else {
            g2.fillRoundRect(bounds.x, bounds.y + inset, bounds.width, bounds.height - 2 * inset, 6, 6);
        }
        g2.dispose();
    }

    @Override
    public Dimension getPreferredSize(JComponent c) {
        return new Dimension(10, 10);
    }
}
