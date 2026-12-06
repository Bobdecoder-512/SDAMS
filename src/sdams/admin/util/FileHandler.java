package sdams.admin.util;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import sdams.admin.model.AttendanceOfficer;
import sdams.admin.model.Administrator;
import sdams.admin.model.FacilitiesOfficer;
import sdams.admin.model.Instructor;
import sdams.admin.model.Manager;
import sdams.admin.model.Payment;
import sdams.admin.model.Staff;
import sdams.admin.model.Student;

/** Reads and writes the text files. Every field in a line is separated by '|'. */
public class FileHandler {

    private static final String DATA_FOLDER = "data/";

    public static final String STAFF_FILE = "staff.txt";
    public static final String STUDENT_FILE = "student.txt";
    public static final String PAYMENT_FILE = "payment.txt";
    // Files owned by other modules. Admin only reads them to check links before deleting.
    public static final String BOOKING_FILE = "booking.txt";
    public static final String SCHEDULE_FILE = "schedule.txt";
    public static final String RATING_FILE = "rating.txt";
    public static final String PROBLEM_FILE = "problem.txt";
    public static final String ATTENDANCE_FILE = "attendance.txt";

    /** Reads every line of a file and splits it into fields. Lines with too few fields are skipped. */
    public static ArrayList<String[]> readFile(String fileName, int fieldCount) {
        ArrayList<String[]> rows = new ArrayList<>();
        try {
            BufferedReader reader = new BufferedReader(new FileReader(DATA_FOLDER + fileName));
            String line;
            while ((line = reader.readLine()) != null) {
                String[] fields = line.split("\\|", -1);   // '|' must be escaped; -1 keeps empty fields
                if (isHeader(fields)) {
                    continue;   // the first line holds the column names, e.g. StaffID|Name|...
                }
                if (fields.length >= fieldCount) {
                    rows.add(fields);
                }
            }
            reader.close();
        } catch (FileNotFoundException e) {
            // the file has not been created yet, so there are no records
        } catch (IOException e) {
            System.out.println("Error reading " + fileName + ": " + e.getMessage());
        }
        return rows;
    }

    /** Replaces the whole file with the given lines. */
    public static void writeFile(String fileName, ArrayList<String> lines) throws IOException {
        new File(DATA_FOLDER).mkdirs();   // create the data folder if it is missing
        String header = readHeader(fileName);   // keep the column names so other modules can still read the file
        BufferedWriter writer = new BufferedWriter(new FileWriter(DATA_FOLDER + fileName));
        if (header != null) {
            writer.write(header);
            writer.newLine();
        }
        for (String line : lines) {
            writer.write(line);
            writer.newLine();
        }
        writer.close();
    }

    /** A header line has column names instead of data, so its first field ends with "ID" (e.g. StaffID). */
    private static boolean isHeader(String[] fields) {
        return fields.length > 0 && fields[0].endsWith("ID");
    }

    /** Returns the header line of a file, or null if the file is missing or has no header. */
    private static String readHeader(String fileName) {
        try (BufferedReader reader = new BufferedReader(new FileReader(DATA_FOLDER + fileName))) {
            String first = reader.readLine();
            if (first != null && isHeader(first.split("\\|", -1))) {
                return first;
            }
        } catch (IOException e) {
            // no file yet, so there is no header to keep
        }
        return null;
    }

    /** Counts how many lines have the given value in a column, e.g. how many bookings student S001 has. */
    public static int countMatches(String fileName, int column, String value) {
        int count = 0;
        for (String[] fields : readFile(fileName, column + 1)) {
            if (fields[column].equals(value)) {
                count++;
            }
        }
        return count;
    }

    /**
     * Next ID for a prefix, e.g. "I" -> "I004".
     * It uses the highest existing number + 1, not the number of lines, so it never repeats an ID in use.
     */
    public static String nextId(String fileName, String prefix) {
        int highest = 0;
        for (String[] fields : readFile(fileName, 1)) {
            if (fields[0].startsWith(prefix)) {
                try {
                    highest = Math.max(highest, Integer.parseInt(fields[0].substring(prefix.length())));
                } catch (NumberFormatException e) {
                    // ID not in the normal format, skip it
                }
            }
        }
        return String.format("%s%03d", prefix, highest + 1);
    }

    /** Loads staff.txt. Each line becomes the subclass that matches its role. */
    public static ArrayList<Staff> loadStaff() {
        ArrayList<Staff> list = new ArrayList<>();
        for (String[] f : readFile(STAFF_FILE, 10)) {
            switch (f[3]) {
                case "Admin":      list.add(new Administrator(f)); break;
                case "Manager":    list.add(new Manager(f)); break;
                case "Instructor": list.add(new Instructor(f)); break;
                case "Facilities Officer": list.add(new FacilitiesOfficer(f)); break;
                case "Attendance Officer": list.add(new AttendanceOfficer(f)); break;
                default: System.out.println("Unknown role in staff.txt: " + f[0]);
            }
        }
        return list;
    }

    public static void saveStaff(ArrayList<Staff> list) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        for (Staff s : list) {
            lines.add(s.toFileLine());   // each subclass decides how its line looks
        }
        writeFile(STAFF_FILE, lines);
    }

    public static ArrayList<Student> loadStudents() {
        ArrayList<Student> list = new ArrayList<>();
        for (String[] f : readFile(STUDENT_FILE, 8)) {
            list.add(new Student(f));
        }
        return list;
    }

    public static void saveStudents(ArrayList<Student> list) throws IOException {
        ArrayList<String> lines = new ArrayList<>();
        for (Student s : list) {
            lines.add(s.toFileLine());
        }
        writeFile(STUDENT_FILE, lines);
    }

    public static ArrayList<Payment> loadPayments() {
        ArrayList<Payment> list = new ArrayList<>();
        for (String[] f : readFile(PAYMENT_FILE, 9)) {
            list.add(new Payment(f));
        }
        return list;
    }
}