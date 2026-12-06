package sdams.gui.common;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

/**
 * The shared dashboard layout: a row of summary cards on top and one large card
 * below (recent activity, alerts, a chart, a table...).
 *
 * The framework supplies the structure; the module supplies the text and values.
 */
public class DashboardPage extends BasePage {

    private final JPanel statRow = new JPanel(new GridLayout(1, 0, Theme.MD, 0));
    private final Card mainCard;

    /** @param mainCardTitle heading of the large card, e.g. "Recent activity" */
    public DashboardPage(String mainCardTitle) {
        statRow.setOpaque(false);
        statRow.setVisible(false); // no cards yet, so no space is reserved
        mainCard = new Card(mainCardTitle, Theme.LG);

        JPanel layout = new JPanel(new BorderLayout(0, Theme.MD));
        layout.setOpaque(false);
        layout.add(statRow, BorderLayout.NORTH);
        layout.add(mainCard, BorderLayout.CENTER);
        setBody(layout);
    }

    /** Adds a summary card to the top row and returns it so its value can be updated later. */
    public StatCard addStatCard(String caption, String value) {
        StatCard card = new StatCard(caption, value);
        statRow.add(card);
        statRow.setVisible(true);
        statRow.revalidate();
        statRow.repaint();
        return card;
    }

    /** Puts a component in the large card. */
    public void setMainContent(JComponent content) {
        mainCard.setContent(content);
    }

    /**
     * An empty dashboard used by the placeholder modules: four blank summary cards
     * and a note. It shows the intended structure without any real data.
     */
    public static DashboardPage placeholder(String moduleClassName) {
        DashboardPage page = new DashboardPage("Recent activity");
        String[] captions = {"Summary one", "Summary two", "Summary three", "Summary four"};
        for (String caption : captions) {
            page.addStatCard(caption, "\u2014").setHint("Placeholder");
        }
        JLabel note = new JLabel(Html.paragraph(
                "Activity and alerts will appear here.\nReplace this dashboard in " + moduleClassName + ".", 420));
        note.setFont(Theme.FONT_BODY);
        note.setForeground(Theme.TEXT_MUTED);
        note.setVerticalAlignment(SwingConstants.TOP);
        page.setMainContent(note);
        return page;
    }
}
