package sdams.admin.util;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/** Checks form input. Each check throws InvalidInputException with a message when the value is wrong. */
public class Validator {

    // dd/MM/yyyy: capital MM means month (small mm means minutes). STRICT rejects dates like 31/02/2026.
    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    /** Converts dd/MM/yyyy text into a date, or returns null if it is not a real date. */
    public static LocalDate parseDate(String text) {
        try {
            return LocalDate.parse(text.trim(), DATE_FORMAT);
        } catch (DateTimeParseException e) {
            return null;
        }
    }

    public static String today() {
        return LocalDate.now().format(DATE_FORMAT);
    }

    public static void checkName(String name) throws InvalidInputException {
        // letters and spaces, plus . ' - @ / for names such as "Kumar a/l Rajan"
        if (!name.matches("[A-Za-z .'@/-]{2,50}")) {
            throw new InvalidInputException("Name must be 2-50 letters (spaces and . ' - @ / are allowed).");
        }
    }

    public static void checkPassword(String password) throws InvalidInputException {
        // 6-20 characters, no spaces, no '|' (the '|' separates fields in the text files)
        if (!password.matches("[^\\s|]{6,20}")) {
            throw new InvalidInputException("Password must be 6-20 characters with no spaces or '|'.");
        }
    }

    public static void checkPhone(String label, String phone) throws InvalidInputException {
        // Malaysian mobile number: starts with 01, 10 or 11 digits in total, e.g. 0123456789
        if (!phone.matches("01\\d{8,9}")) {
            throw new InvalidInputException(label + " must be 10-11 digits starting with 01, without spaces or dashes.");
        }
    }

    public static void checkText(String label, String text) throws InvalidInputException {
        if (text.isEmpty()) {
            throw new InvalidInputException(label + " is required.");
        }
        if (text.contains("|")) {
            throw new InvalidInputException(label + " cannot contain '|'.");
        }
    }

    /** A real date that is not in the future, e.g. date hired. */
    public static void checkPastDate(String label, String text) throws InvalidInputException {
        LocalDate date = parseDate(text);
        if (date == null) {
            throw new InvalidInputException(label + " must be a real date in dd/MM/yyyy format, e.g. " + today() + ".");
        }
        if (date.isAfter(LocalDate.now())) {
            throw new InvalidInputException(label + " cannot be in the future.");
        }
    }

    public static void checkDateOfBirth(String text) throws InvalidInputException {
        checkPastDate("Date of birth", text);
        int age = Period.between(parseDate(text), LocalDate.now()).getYears();
        if (age < 4 || age > 100) {
            throw new InvalidInputException("Student age must be between 4 and 100.");
        }
    }

    public static void checkNumber(String label, String text, int min, int max) throws InvalidInputException {
        try {
            int value = Integer.parseInt(text);
            if (value >= min && value <= max) return;
        } catch (NumberFormatException e) {
            // not a number: fall through to the error below
        }
        throw new InvalidInputException(label + " must be a whole number from " + min + " to " + max + ".");
    }
}