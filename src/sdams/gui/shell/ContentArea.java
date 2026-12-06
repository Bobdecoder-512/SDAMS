package sdams.gui.shell;

import java.awt.CardLayout;
import java.util.HashMap;
import java.util.Map;
import javax.swing.JPanel;
import sdams.core.MenuEntry;
import sdams.gui.common.BasePage;
import sdams.gui.common.ErrorPage;
import sdams.gui.common.Theme;

/**
 * The region that shows ONE screen at a time (a CardLayout).
 *
 * Screens are built the first time their menu entry is opened and then kept, so
 * switching back and forth is instant. Every time a screen is shown its onShow()
 * hook runs. If building or refreshing a screen fails, an ErrorPage is shown in
 * its place instead of crashing the application.
 */
public final class ContentArea extends JPanel {

    private final CardLayout cards = new CardLayout();
    private final Map<String, BasePage> pages = new HashMap<String, BasePage>();

    public ContentArea() {
        setLayout(cards);
        setBackground(Theme.PAGE_GRAY);
        setFocusable(true); // lets the shell park the keyboard focus here after login (see ApplicationShell)
    }

    public void show(MenuEntry entry) {
        BasePage page = pages.get(entry.getId());
        if (page == null) {
            page = build(entry);
            register(entry.getId(), page);
        }
        cards.show(this, entry.getId());
        try {
            page.onShow();
        } catch (RuntimeException | LinkageError ex) {
            ex.printStackTrace();
            remove(page);
            register(entry.getId(), new ErrorPage(entry.getLabel(), ex));
            cards.show(this, entry.getId());
        }
    }

    /** Throws away every cached screen (used on logout). */
    public void clear() {
        removeAll();
        pages.clear();
        revalidate();
        repaint();
    }

    private BasePage build(MenuEntry entry) {
        try {
            BasePage page = entry.createPage();
            if (page == null) {
                throw new IllegalStateException("The page factory for '" + entry.getId() + "' returned null");
            }
            return page;
        } catch (RuntimeException | LinkageError ex) {
            ex.printStackTrace();
            return new ErrorPage(entry.getLabel(), ex);
        }
    }

    private void register(String id, BasePage page) {
        pages.put(id, page);
        add(page, id);
    }
}
