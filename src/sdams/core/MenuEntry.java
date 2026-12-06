package sdams.core;

import java.util.function.Supplier;
import sdams.gui.common.BasePage;

/**
 * One item in a role's sidebar menu: a label, a stable id and a way to build
 * the screen on demand.
 *
 * The screen is NOT built until the user first clicks the item. That keeps
 * start-up fast and means a screen can read its data file fresh when it opens.
 */
public final class MenuEntry {

    private final String id;
    private final String label;
    private final Supplier<? extends BasePage> pageFactory;

    /**
     * @param id          unique within the module, e.g. "students" (used for navigation)
     * @param label       text shown in the sidebar and in the top bar
     * @param pageFactory builds the screen when it is first needed, e.g. () -> new StudentsPage()
     */
    public MenuEntry(String id, String label, Supplier<? extends BasePage> pageFactory) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("id is required");
        }
        if (label == null || label.trim().isEmpty()) {
            throw new IllegalArgumentException("label is required");
        }
        if (pageFactory == null) {
            throw new IllegalArgumentException("pageFactory is required");
        }
        this.id = id.trim();
        this.label = label.trim();
        this.pageFactory = pageFactory;
    }

    public String getId() {
        return id;
    }

    public String getLabel() {
        return label;
    }

    /** Builds a fresh screen. Called by the shell, at most once per login. */
    public BasePage createPage() {
        return pageFactory.get();
    }
}
