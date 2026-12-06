package sdams.gui.instructor;

import javax.swing.BorderFactory;
import sdams.gui.common.BasePage;

/**
 * Hosts one Instructor screen ({@link BasePanel}) inside the application shell.
 *
 * <p>It does two small things so the screen fits the shell: it hides the screen's own
 * title (the shell's top bar already shows the menu entry's label), and it forwards
 * the shell's "screen shown" call to the screen's {@link BasePanel#refresh()}, so the
 * data is reloaded every time the screen is opened.
 *
 * @author SDAMS framework (integration)
 */
final class InstructorPage extends BasePage {

    private static final long serialVersionUID = 1L;

    private final transient BasePanel panel;

    InstructorPage(BasePanel panel) {
        this.panel = panel;
        panel.lblTitle.setVisible(false);
        // The panel already pads itself by 18/22; this makes the total 24 on every side like all other pages.
        setBorder(BorderFactory.createEmptyBorder(6, 2, 6, 2));
        setBody(panel);
    }

    @Override
    public void onShow() {
        panel.refresh();
    }
}
