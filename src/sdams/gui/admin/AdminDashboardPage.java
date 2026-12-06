package sdams.gui.admin;

import java.awt.FlowLayout;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import sdams.core.Navigator;
import sdams.core.Session;
import sdams.gui.common.DashboardPage;
import sdams.gui.common.Html;
import sdams.gui.common.StatCard;
import sdams.gui.common.StyledButton;
import sdams.gui.common.Theme;
import sdams.model.Payment;
import sdams.model.Staff;
import sdams.model.enums.PaymentStatus;
import sdams.model.enums.Role;
import sdams.repository.PaymentRepository;
import sdams.repository.StaffRepository;
import sdams.repository.StudentRepository;
import sdams.util.DataFormat;

/**
 * The Admin's landing screen: counts of staff, students and payments, with shortcuts
 * to the three management screens.
 *
 * @author Sun Jizhou (TP087576)
 */
public class AdminDashboardPage extends DashboardPage {

    private final StaffRepository staffRepo;
    private final StudentRepository studentRepo;
    private final PaymentRepository paymentRepo;

    private final StatCard staffCard;
    private final StatCard studentCard;
    private final StatCard paidCard;
    private final StatCard pendingCard;

    public AdminDashboardPage(StaffRepository staffRepo, StudentRepository studentRepo,
            PaymentRepository paymentRepo, Navigator navigator) {
        super("Quick actions");
        this.staffRepo = staffRepo;
        this.studentRepo = studentRepo;
        this.paymentRepo = paymentRepo;

        staffCard = addStatCard("Staff", "-");
        studentCard = addStatCard("Students", "-");
        paidCard = addStatCard("Payments received", "-");
        pendingCard = addStatCard("Payments pending", "-");

        String name = Session.getUser() == null ? "Admin" : Session.getUser().getName();
        JLabel welcome = new JLabel(Html.paragraph("Welcome, " + name
                + ". Manage staff and student accounts and review payment records.", 520));
        welcome.setFont(Theme.FONT_BODY);
        welcome.setForeground(Theme.TEXT_MUTED);

        StyledButton staffButton = StyledButton.secondary("Manage Staff");
        StyledButton studentButton = StyledButton.secondary("Manage Students");
        StyledButton paymentButton = StyledButton.secondary("Payment Records");
        staffButton.addActionListener(e -> navigator.navigateTo(AdminModule.MANAGE_STAFF));
        studentButton.addActionListener(e -> navigator.navigateTo(AdminModule.MANAGE_STUDENTS));
        paymentButton.addActionListener(e -> navigator.navigateTo(AdminModule.PAYMENT_RECORDS));

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, Theme.SM, 0));
        buttons.setOpaque(false);
        buttons.setAlignmentX(LEFT_ALIGNMENT);
        buttons.add(staffButton);
        buttons.add(studentButton);
        buttons.add(paymentButton);
        welcome.setAlignmentX(LEFT_ALIGNMENT);

        JPanel content = new JPanel();
        content.setOpaque(false);
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.add(welcome);
        content.add(javax.swing.Box.createVerticalStrut(Theme.MD));
        content.add(buttons);
        setMainContent(content);
    }

    @Override
    public void onShow() {
        int staff = 0;
        for (Staff s : staffRepo.findAll()) {
            if (s.getRole() != Role.ADMIN && s.getRole() != Role.MANAGER) {
                staff++;   // the staff the Admin manages
            }
        }
        int paidCount = 0;
        int pendingCount = 0;
        double paid = 0;
        double pending = 0;
        for (Payment p : paymentRepo.findAll()) {
            if (p.getStatus() == PaymentStatus.PAID) {
                paidCount++;
                paid += p.getAmount();
            } else if (p.getStatus() == PaymentStatus.PENDING) {
                pendingCount++;
                pending += p.getAmount();
            }
        }
        staffCard.setValue(String.valueOf(staff));
        staffCard.setHint("Instructors and officers");
        studentCard.setValue(String.valueOf(studentRepo.findAll().size()));
        studentCard.setHint("Registered students");
        paidCard.setValue(DataFormat.formatPrice(paid));
        paidCard.setHint(paidCount + " payment(s)");
        pendingCard.setValue(DataFormat.formatPrice(pending));
        pendingCard.setHint(pendingCount + " payment(s)");
    }
}
