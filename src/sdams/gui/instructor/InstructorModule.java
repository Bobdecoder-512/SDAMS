package sdams.gui.instructor;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import sdams.core.MenuEntry;
import sdams.core.Navigator;
import sdams.core.RoleModule;
import sdams.core.Session;
import sdams.model.Instructor;
import sdams.model.User;
import sdams.repository.BookingRepository;
import sdams.repository.ClassSessionRepository;
import sdams.repository.FacilityProblemRepository;
import sdams.repository.PaymentRepository;
import sdams.repository.RatingRepository;
import sdams.repository.StudentRepository;
import sdams.service.BookingService;
import sdams.service.ClassScheduleService;
import sdams.service.FacilityProblemService;
import sdams.service.InstructorRatingService;
import sdams.service.InstructorReportService;

/**
 * The Instructor's plug-in for the application shell: the menu entries of the
 * Instructor role and the screens behind them.
 *
 * <p>This class replaces the old {@code InstructorDashboardFrame}. The window, sidebar,
 * top bar and logout now belong to the shell; what stays here is the part that is
 * specific to the Instructor: which services exist and which screens the menu opens.
 *
 * @author Su Simin (TP095292) - screens and services; shell wiring added at integration
 */
public class InstructorModule implements RoleModule {

    /** Screen ids. The home screen's shortcut buttons navigate by these ids. */
    public static final String HOME = "Home";
    public static final String SCHEDULE = "Class Schedule";
    public static final String PROBLEMS = "Facility Problems";
    public static final String RATINGS = "My Ratings";
    public static final String PERFORMANCE = "Class Performance";

    private final transient Instructor instructor;

    /** Used by the shell: the logged-in user is taken from the session. */
    public InstructorModule() {
        this(currentInstructor());
    }

    /** @param instructor the logged-in instructor */
    public InstructorModule(Instructor instructor) {
        this.instructor = Objects.requireNonNull(instructor, "instructor");
    }

    private static Instructor currentInstructor() {
        User user = Session.getUser();
        if (user instanceof Instructor) {
            return (Instructor) user;
        }
        throw new IllegalStateException("The Instructor module needs a logged-in instructor.");
    }

    /**
     * Creates the repositories and services once and shares them with every screen.
     * The Student module's booking service is registered here so that cancelling a
     * class cancels and refunds its bookings.
     *
     * @param navigator opens another entry of this module (used by the home shortcuts)
     * @return the menu, in order; the first entry is the screen shown after login
     */
    @Override
    public List<MenuEntry> getMenuEntries(Navigator navigator) {
        ClassSessionRepository classRepo = new ClassSessionRepository();
        BookingRepository bookingRepo = new BookingRepository();
        FacilityProblemRepository problemRepo = new FacilityProblemRepository();
        ClassScheduleService scheduleService =
                new ClassScheduleService(classRepo, bookingRepo, new StudentRepository(), problemRepo);
        scheduleService.setCancellationListener(new BookingService(bookingRepo, new PaymentRepository()));
        FacilityProblemService problemService = new FacilityProblemService(problemRepo);
        InstructorRatingService ratingService = new InstructorRatingService(new RatingRepository(), classRepo);
        InstructorReportService reportService =
                new InstructorReportService(scheduleService, ratingService, problemService);

        return Arrays.asList(
                new MenuEntry(HOME, "Dashboard", () ->
                        new InstructorPage(new InstructorHomePanel(instructor, reportService, navigator::navigateTo))),
                new MenuEntry(SCHEDULE, SCHEDULE, () ->
                        new InstructorPage(new ClassSchedulePanel(instructor, scheduleService, reportService))),
                new MenuEntry(PROBLEMS, PROBLEMS, () ->
                        new InstructorPage(new FacilityProblemPanel(instructor, problemService))),
                new MenuEntry(RATINGS, RATINGS, () ->
                        new InstructorPage(new RatingPanel(instructor, ratingService, reportService))),
                new MenuEntry(PERFORMANCE, PERFORMANCE, () ->
                        new InstructorPage(new ClassPerformancePanel(instructor, reportService))));
    }
}
