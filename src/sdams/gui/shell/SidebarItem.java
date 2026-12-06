package sdams.gui.shell;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import javax.accessibility.AccessibleContext;
import javax.accessibility.AccessibleRole;
import javax.swing.AbstractAction;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import javax.swing.SwingUtilities;
import sdams.gui.common.Theme;

/**
 * One row in the sidebar. Painted by hand so the active row can show the crimson
 * marker on the left edge. Works with the mouse and with Tab, Enter and Space.
 */
final class SidebarItem extends JComponent {

    private final String label;
    private final Runnable action;
    private boolean active;
    private boolean hover;

    SidebarItem(String label, Runnable action) {
        this.label = label;
        this.action = action;
        setOpaque(false);
        setFocusable(true);
        setFont(Theme.FONT_BODY);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, Theme.MENU_ITEM_HEIGHT));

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

            @Override
            public void mouseReleased(MouseEvent e) {
                if (SwingUtilities.isLeftMouseButton(e) && contains(e.getPoint())) {
                    SidebarItem.this.action.run();
                }
            }
        });
        addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                repaint();
            }

            @Override
            public void focusLost(FocusEvent e) {
                repaint();
            }
        });
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_ENTER, 0), "fire");
        getInputMap(WHEN_FOCUSED).put(KeyStroke.getKeyStroke(KeyEvent.VK_SPACE, 0), "fire");
        getActionMap().put("fire", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                SidebarItem.this.action.run();
            }
        });
    }

    /** A plain JComponent has no accessibility info, so describe this one as a button named by its label. */
    @Override
    public AccessibleContext getAccessibleContext() {
        if (accessibleContext == null) {
            accessibleContext = new AccessibleJComponent() {
                @Override
                public AccessibleRole getAccessibleRole() {
                    return AccessibleRole.PUSH_BUTTON;
                }
            };
            accessibleContext.setAccessibleName(label);
        }
        return accessibleContext;
    }

    void setActive(boolean active) {
        if (this.active != active) {
            this.active = active;
            repaint();
        }
    }

    @Override
    public Dimension getMaximumSize() {
        return new Dimension(Integer.MAX_VALUE, Theme.MENU_ITEM_HEIGHT);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        Theme.smooth(g2);
        int w = getWidth();
        int h = getHeight();

        if (active || hover) {
            g2.setColor(active ? Theme.CHARCOAL_RAISED : Theme.CHARCOAL_HOVER);
            g2.fillRoundRect(12, 2, w - 24, h - 4, 12, 12);
        }
        if (active) {
            // A crimson pill that peeks in from the left edge (4px visible).
            g2.setColor(Theme.CRIMSON);
            g2.fillRoundRect(-3, 9, 7, h - 18, 6, 6);
        }
        if (isFocusOwner()) {
            g2.setColor(new Color(255, 255, 255, 80));
            g2.setStroke(new BasicStroke(1f));
            g2.drawRoundRect(12, 2, w - 25, h - 5, 12, 12);
        }

        g2.setFont(getFont());
        g2.setColor(active || hover ? Color.WHITE : Theme.SIDEBAR_TEXT);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(label, 28, (h - fm.getHeight()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
