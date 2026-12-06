package sdams.service;

import java.util.Locale;
import java.util.Optional;
import sdams.model.Staff;
import sdams.model.User;
import sdams.repository.StaffRepository;
import sdams.repository.StudentRepository;

/**
 * Logs people in. Staff are looked up in staff.txt and students in student.txt;
 * the password is checked with {@link User#checkPassword(String)}, so there is one
 * place to change if passwords are ever hashed.
 *
 * @author SDAMS framework (integration)
 */
public class AuthService {

    private final StaffRepository staffRepository;
    private final StudentRepository studentRepository;

    public AuthService(StaffRepository staffRepository, StudentRepository studentRepository) {
        this.staffRepository = staffRepository;
        this.studentRepository = studentRepository;
    }

    /**
     * @param id       staff ID or student ID as typed (letters in any case)
     * @param password the typed password
     * @return the user if the ID exists and the password is right, otherwise empty. The same
     *         answer is given for an unknown ID and a wrong password, on purpose.
     * @throws java.io.UncheckedIOException if a data file cannot be read
     */
    public Optional<User> authenticate(String id, String password) {
        if (id == null || password == null || id.isBlank()) {
            return Optional.empty();
        }
        String key = id.trim().toUpperCase(Locale.ROOT);
        Optional<Staff> staff = staffRepository.findById(key);
        User user = staff.isPresent() ? staff.get() : studentRepository.findById(key).orElse(null);
        if (user == null || !user.checkPassword(password)) {
            return Optional.empty();
        }
        return Optional.of(user);
    }

    /**
     * @return true if at least one account exists; false usually means the program was started
     *         from the wrong folder, so the data files were not found
     */
    public boolean hasAnyAccount() {
        return !staffRepository.findAll().isEmpty() || !studentRepository.findAll().isEmpty();
    }
}
