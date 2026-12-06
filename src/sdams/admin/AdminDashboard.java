package sdams.admin;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import sdams.admin.model.Staff;
import sdams.admin.util.FileHandler;

/** Main window after an Administrator logs in. It only shows the Admin menu. */
public class AdminDashboard extends JFrame implements ActionListener {

    private JButton logoutButton = new JButton("Logout");

    public AdminDashboard(Staff admin) {
        setTitle("SDAMS - Administrator");
        setSize(1100, 650);
        setLocationRelativeTo(null);   // open in the centre of the screen
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JLabel welcome = new JLabel("Welcome, " + admin.getName() + " (" + admin.getId() + ")");
        welcome.setFont(new Font("SansSerif", Font.BOLD, 16));
        logoutButton.addActionListener(this);

        JPanel header = new JPanel(new BorderLayout());
        header.setBorder(BorderFactory.createEmptyBorder(10, 12, 0, 12));
        header.add(welcome, BorderLayout.WEST);
        header.add(logoutButton, BorderLayout.EAST);

        // One tab for each Admin function
        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Manage Staff", new StaffPanel());
        tabs.addTab("Manage Students", new StudentPanel());
        tabs.addTab("Payment Records", new PaymentPanel());

        add(header, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        int choice = JOptionPane.showConfirmDialog(this, "Log out now?", "Logout", JOptionPane.YES_NO_OPTION);
        if (choice == JOptionPane.YES_OPTION) {
            dispose();
            // When joined with the group project, open the login window here, e.g. new LoginFrame().setVisible(true);
        }
    }

    /** Runs the Admin module on its own for testing, logged in as the first admin in staff.txt. */
    public static void main(String[] args) {
        for (Staff s : FileHandler.loadStaff()) {
            if (s.getRole().equals("Admin")) {
                new AdminDashboard(s).setVisible(true);
                return;
            }
        }
        JOptionPane.showMessageDialog(null, "No admin account found in data/staff.txt.");
    }
}