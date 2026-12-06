package sdams.admin.model;

/**
 * One line in payment.txt. Payments are created by the Student module; Admin only reads them.
 * paymentId|studentId|classId|bookingId|amount|billingDate|paymentDate|status|paymentMethod
 */
public class Payment implements Saveable {

    private String id;
    private String studentId;
    private String classId;
    private String bookingId;
    private double amount;
    private String billingDate;
    private String paymentDate;
    private String status;
    private String method;

    public Payment(String[] f) {
        id = f[0];
        studentId = f[1];
        classId = f[2];
        bookingId = f[3];
        amount = toAmount(f[4]);
        billingDate = f[5];
        paymentDate = f[6];
        status = f[7];
        method = f[8];
    }

    @Override
    public String getId() { return id; }

    public String getStudentId() { return studentId; }

    public String getClassId() { return classId; }

    public String getBookingId() { return bookingId; }

    public double getAmount() { return amount; }

    public String getBillingDate() { return billingDate; }

    public String getPaymentDate() { return paymentDate; }

    public String getStatus() { return status; }

    public String getMethod() { return method; }

    @Override
    public String toFileLine() {
        return id + "|" + studentId + "|" + classId + "|" + bookingId + "|" + String.format("%.2f", amount) + "|"
                + billingDate + "|" + paymentDate + "|" + status + "|" + method;
    }

    /** Reads "80.00" or "RM80.00". An unreadable amount counts as 0. */
    private static double toAmount(String text) {
        try {
            return Double.parseDouble(text.replace("RM", "").trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}