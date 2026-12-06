package sdams.gui.common;

import java.awt.BorderLayout;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;

/**
 * The parent class of EVERY screen in every module.
 *
 * It gives each screen the same page background and padding, an optional toolbar
 * zone at the top (see Toolbar: search box, filters, an "Add" button) and a body zone below it.
 * The page title is NOT part of the page: the top bar shows the menu entry's label.
 *
 * How to use: extend BasePage, then in your constructor call setToolbar(...)
 * (optional) and setBody(...). Override onShow() to reload data from your text
 * file each time the screen appears.
 */
public abstract class BasePage extends JPanel {

    private final JPanel toolbarHolder = new JPanel(new BorderLayout());
    private final JPanel bodyHolder = new JPanel(new BorderLayout());

    protected BasePage() {
        super(new BorderLayout(0, Theme.MD));
        setOpaque(true);
        setBackground(Theme.PAGE_GRAY);
        setBorder(BorderFactory.createEmptyBorder(Theme.LG, Theme.LG, Theme.LG, Theme.LG));

        toolbarHolder.setOpaque(false);
        toolbarHolder.setVisible(false); // hidden (and takes no space) until a toolbar is set
        bodyHolder.setOpaque(false);
        add(toolbarHolder, BorderLayout.NORTH);
        add(bodyHolder, BorderLayout.CENTER);
    }

    /** Optional strip above the body. Pass null to remove it. */
    protected final void setToolbar(JComponent toolbar) {
        toolbarHolder.removeAll();
        if (toolbar != null) {
            toolbarHolder.add(toolbar, BorderLayout.CENTER);
        }
        toolbarHolder.setVisible(toolbar != null);
        revalidate();
        repaint();
    }

    /** The main content of the screen. */
    protected final void setBody(JComponent body) {
        bodyHolder.removeAll();
        if (body != null) {
            bodyHolder.add(body, BorderLayout.CENTER);
        }
        revalidate();
        repaint();
    }

    /**
     * Called by the shell every time this screen is shown (including the first time).
     * Override it to refresh tables from file. The default does nothing.
     */
    public void onShow() {
    }
}
