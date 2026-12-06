package sdams.gui.shell;

import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import sdams.model.User;
import sdams.gui.common.StatusBadge;
import sdams.gui.common.Theme;

/**
 * The white strip above the content: the current page title on the left, the
 * signed-in person and their role on the right.
 *
 * The title always comes from the menu entry's label, so it can never disagree
 * with the sidebar and teammates never have to set it by hand.
 */
public final class TopBar extends JPanel {

    private final JLabel titleLabel = new JLabel(" ");
    private final JLabel userLabel = new JLabel(" ");
    private final JPanel roleHolder = new JPanel(new BorderLayout());

    public TopBar() {
        super(new BorderLayout());
        setBackground(Theme.WHITE);
        setPreferredSize(new java.awt.Dimension(0, Theme.TOPBAR_HEIGHT));
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, Theme.BORDER),
                BorderFactory.createEmptyBorder(0, Theme.LG, 0, Theme.LG)));

        titleLabel.setFont(Theme.FONT_PAGE_TITLE);
        titleLabel.setForeground(Theme.TEXT);
        add(titleLabel, BorderLayout.WEST);

        userLabel.setFont(Theme.FONT_BODY);
        userLabel.setForeground(Theme.TEXT);
        roleHolder.setOpaque(false);

        JPanel right = new JPanel(new GridBagLayout());
        right.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridx = 0;
        gc.insets = new Insets(0, 0, 0, 12);
        right.add(userLabel, gc);
        gc.gridx = 1;
        gc.insets = new Insets(0, 0, 0, 0);
        right.add(roleHolder, gc);
        add(right, BorderLayout.EAST);
    }

    public void setTitle(String title) {
        titleLabel.setText(title == null || title.isEmpty() ? " " : title);
    }

    public void setUser(User user) {
        userLabel.setText(user.getName());
        roleHolder.removeAll();
        roleHolder.add(new StatusBadge(user.getRole().getDisplayName(), Theme.CRIMSON_TINT, Theme.RED_FG));
        roleHolder.revalidate();
        roleHolder.repaint();
    }
}
