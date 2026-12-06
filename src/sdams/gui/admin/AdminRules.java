package sdams.gui.admin;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.List;
import sdams.gui.common.FormField;
import sdams.util.Constants;
import sdams.util.DataFormat;

/**
 * Input checks for the Admin forms, plus a reader for attendance.txt (which has no
 * repository yet). Each check returns an error message, or null when the value is fine.
 *
 * @author Sun Jizhou (TP087576)
 */
final class AdminRules {

    /** dd/MM/yyyy: capital MM is month (small mm is minutes). STRICT rejects dates like 31/02/2026. */
    private static final DateTimeFormatter DATE =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private static final String ATTENDANCE_FILE = "attendance.txt";

    private AdminRules() {
    }

    static String today() {
        return LocalDate.now().format(DATE);
    }

    /** Converts dd/MM/yyyy text into a date, or returns null if it is not a real date. */
    static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim(), DATE);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    static String nameError(String name) {
        // letters and spaces, plus . ' - @ / for names such as "Kumar a/l Rajan"
        return name.matches("[A-Za-z .'@/-]{2,50}") ? null
                : "Name must be 2-50 letters (spaces and . ' - @ / are allowed).";
    }

    static String passwordError(String password) {
        // 6-20 characters, no spaces, no '|' (the '|' separates fields in the text files)
        return password.matches("[^\\s|]{6,20}") ? null
                : "Password must be 6-20 characters with no spaces or '|'.";
    }

    static String phoneError(String label, String phone) {
        // the team format: 11 digits starting with 01, no spaces, e.g. 01234596879
        return phone.matches("01\\d{9}") ? null
                : label + " must be 11 digits starting with 01, without spaces or dashes.";
    }

    /** A real date that is not in the future, e.g. date hired. */
    static String pastDateError(String label, String text) {
        LocalDate date = parseDate(text);
        if (date == null) {
            return label + " must be a real date in dd/MM/yyyy format, e.g. " + today() + ".";
        }
        return date.isAfter(LocalDate.now()) ? label + " cannot be in the future." : null;
    }

    static String dateOfBirthError(String text) {
        String error = pastDateError("Date of birth", text);
        if (error != null) {
            return error;
        }
        int age = Period.between(parseDate(text), LocalDate.now()).getYears();
        return (age < 4 || age > 100) ? "Student age must be between 4 and 100." : null;
    }

    static String numberError(String label, String text, int min, int max) {
        try {
            int value = Integer.parseInt(text.trim());
            if (value >= min && value <= max) {
                return null;
            }
        } catch (NumberFormatException e) {
            // not a number: fall through to the message below
        }
        return label + " must be a whole number from " + min + " to " + max + ".";
    }

    /** Shows the error under the field (or clears it). Returns true when there was no error. */
    static boolean apply(FormField field, String error) {
        if (error == null) {
            field.clearError();
            return true;
        }
        field.setError(error);
        return false;
    }

    /**
     * Counts attendance records that have the given value in a column.
     * Column 2 is StudentID and column 6 is MarkedBy (the attendance officer).
     */
    static int countAttendance(int column, String value) {
        List<String> lines;
        try {
            lines = Files.readAllLines(Paths.get(Constants.DATA_DIR, ATTENDANCE_FILE), StandardCharsets.UTF_8);
        } catch (IOException e) {
            return 0;   // no attendance file yet, so nothing is linked
        }
        int count = 0;
        for (int i = 1; i < lines.size(); i++) {   // line 0 is the header
            String[] fields = DataFormat.split(lines.get(i));
            if (fields.length > column && fields[column].equals(value)) {
                count++;
            }
        }
        return count;
    }

    /** Builds text such as "3 class(es)\n" when count is above zero, or "" otherwise. */
    static String usage(long count, String label) {
        return count > 0 ? count + " " + label + "\n" : "";
    }
}
