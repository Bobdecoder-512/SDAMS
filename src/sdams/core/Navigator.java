package sdams.core;

/**
 * A narrow handle on the shell's navigation. A screen that wants to send the
 * user to another screen of the SAME module (for example a dashboard card that
 * opens a list page) calls navigateTo(id) with a menu entry id.
 *
 * Screens never get a reference to the window or the sidebar, only this.
 */
public interface Navigator {

    /** Shows the menu entry with the given id (and highlights it in the sidebar). */
    void navigateTo(String entryId);
}
