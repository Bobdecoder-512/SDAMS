package sdams.admin.util;

/** Thrown by Validator when a form value is not acceptable. The message is shown to the user. */
public class InvalidInputException extends Exception {

    public InvalidInputException(String message) {
        super(message);
    }
}