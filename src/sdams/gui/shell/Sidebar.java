package sdams.gui.shell;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.Box;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import sdams.core.MenuEntry;
import sdams.model.User;
import sdams.gui.common.BrandMark;
import sdams.gui.common.Theme;

/**
 * The charcoal navigation column: brand block, one item per menu entry, and the
 * signed-in user with the Log out item at the bottom.
 *
 * It is built entirely from the entries it is given. It contains no role names
 * and no knowledge of any module.
 */
public final class Sidebar extends JPanel {

    private final Consumer<String> onNavigate;
    private final JPanel menu = new JPanel();
    private final Map<String, SidebarItem> items = new LinkedHashMap<String, SidebarItem>();
    private final AvatarBadge avatar = new AvatarBadge();
    private final JLabel nameLabel = new JLabel(" ");
    private final JLabel roleLabel = new JLabel(" ");

    public Sidebar(Consumer<String> onNavigate, Runnable onLogout) {
        super(new BorderLayout());
        this.onNavigate = onNavigate;
        setBackground(Theme.CHARCOAL);
        setPreferredSize(new Dimension(Theme.SIDEBAR_WIDTH, 0));

        add(buildBrand(), BorderLayout.NORTH);

        menu.setOpaque(false);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(BorderFactory.createEmptyBorder(Theme.MD, 0, Theme.MD, 0));
        JPanel menuHolder = new JPanel(new BorderLayout());
        menuHolder.setOpaque(false);
        menuHolder.add(menu, BorderLayout.NORTH);
        add(menuHolder, BorderLayout.CENTER);

        add(buildUserBlock(onLogout), BorderLayout.SOUTH);
    }

    /** Replaces the menu with one item per entry. Pass an empty list to clear it. */
    public void setEntries(List<MenuEntry> entries) {
        menu.removeAll();
        items.clear();
        for (MenuEntry entry : entries) {
            final String id = entry.getId();
            SidebarItem item = new SidebarItem(entry.getLabel(), new Runnable() {
                @Override
                public void run() {
                    onNavigate.accept(id);
                }
            });
            item.setAlignmentX(Component.LEFT_ALIGNMENT);
            items.put(id, item);
            menu.add(item);
        }
        menu.revalidate();
        menu.repaint();
    }

    /** Highlights the item with this entry id. */
    public void setActive(String entryId) {
        for (Map.Entry<String, SidebarItem> e : items.entrySet()) {
            e.getValue().setActive(e.getKey().equals(entryId));
        }
    }

    public void setUser(User user) {
        nameLabel.setText(user.getName());
        roleLabel.setText(user.getRole().getDisplayName());
        avatar.setInitials(initials(user.getName()));
    }

    private JComponent buildBrand() {
        BrandMark mark = new BrandMark(36);
        JLabel name = new JLabel("SDAMS");
        name.setFont(Theme.font(Font.BOLD, 18));
        name.setForeground(Color.WHITE);
        JLabel subtitle = new JLabel("Self Defence Academy");
        subtitle.setFont(Theme.FONT_CAPTION);
        subtitle.setForeground(Theme.SIDEBAR_TEXT);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(name);
        text.add(subtitle);

        JPanel row = new JPanel();
        row.setOpaque(false);
        row.setLayout(new BoxLayout(row, BoxLayout.X_AXIS));
        row.setBorder(BorderFactory.createEmptyBorder(20, Theme.LG, 20, Theme.LG));
        row.add(mark);
        row.add(Box.createHorizontalStrut(12));
        row.add(text);
        row.add(Box.createHorizontalGlue());

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setOpaque(false);
        wrap.add(row, BorderLayout.CENTER);
        wrap.add(new Divider(), BorderLayout.SOUTH);
        return wrap;
    }

    private JComponent buildUserBlock(Runnable onLogout) {
        nameLabel.setFont(Theme.FONT_BODY_BOLD);
        nameLabel.setForeground(Color.WHITE);
        roleLabel.setFont(Theme.FONT_CAPTION);
        roleLabel.setForeground(Theme.SIDEBAR_TEXT);

        JPanel text = new JPanel();
        text.setOpaque(false);
        text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
        text.add(nameLabel);
        text.add(roleLabel);

        JPanel person = new JPanel(new BorderLayout(12, 0));
        person.setOpaque(false);
        person.setBorder(BorderFactory.createEmptyBorder(Theme.MD, Theme.LG, Theme.SM, Theme.LG));
        person.add(avatar, BorderLayout.WEST);
        person.add(text, BorderLayout.CENTER);

        JPanel logoutHolder = new JPanel(new BorderLayout());
        logoutHolder.setOpaque(false);
        logoutHolder.setBorder(BorderFactory.createEmptyBorder(0, 0, Theme.SM, 0));
        logoutHolder.add(new SidebarItem("Log out", onLogout), BorderLayout.CENTER);

        JPanel block = new JPanel(new BorderLayout());
        block.setOpaque(false);
        block.add(new Divider(), BorderLayout.NORTH);
        block.add(person, BorderLayout.CENTER);
        block.add(logoutHolder, BorderLayout.SOUTH);
        return block;
    }

    /** "Test Manager" becomes "TM". */
    static String initials(String name) {
        StringBuilder out = new StringBuilder();
        for (String part : name.trim().split("\\s+")) {
            if (!part.isEmpty() && out.length() < 2) {
                out.append(Character.toUpperCase(part.charAt(0)));
            }
        }
        return out.length() == 0 ? "?" : out.toString();
    }

    /** A thin horizontal line, inset from both edges. */
    private static final class Divider extends JComponent {
        Divider() {
            setPreferredSize(new Dimension(0, 1));
        }

        @Override
        protected void paintComponent(Graphics g) {
            g.setColor(Theme.CHARCOAL_LINE);
            g.fillRect(Theme.LG, 0, getWidth() - 2 * Theme.LG, 1);
        }
    }

    /** A round badge with the person's initials. */
    private static final class AvatarBadge extends JComponent {
        private static final int SIZE = 36;
        private String initials = "?";

        AvatarBadge() {
            setOpaque(false);
            setPreferredSize(new Dimension(SIZE, SIZE));
        }

        void setInitials(String initials) {
            this.initials = initials;
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            Theme.smooth(g2);
            g2.setColor(new Color(0x3A3F52));
            g2.fillOval(0, 0, SIZE, SIZE);
            g2.setFont(Theme.FONT_CAPTION_BOLD);
            g2.setColor(Color.WHITE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(initials, (SIZE - fm.stringWidth(initials)) / 2, (SIZE - fm.getHeight()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }
}
