package sdams.core;

import sdams.model.User;
import sdams.model.enums.Role;

/**
 * Who is logged in right now.
 *
 * Modules may READ the session (for example the Instructor module needs the logged-in
 * Instructor, and the Student module needs the logged-in student). Only the framework
 * calls start() and end(). The session is started BEFORE the module is created, so a
 * module's constructor can already read it.
 */
public final class Session {

    private static volatile User current;

    private Session() {
    }

    /** Framework use only: called by the shell after a successful login. */
    public static void start(User user) {
        if (user == null) {
            throw new IllegalArgumentException("user is required");
        }
        current = user;
    }

    /** Framework use only: called by the shell on logout. */
    public static void end() {
        current = null;
    }

    /** The logged-in user (an Instructor, a Student, ...), or null when nobody is logged in. */
    public static User getUser() {
        return current;
    }

    public static boolean isLoggedIn() {
        return current != null;
    }

    /** The logged-in user's role, or null when nobody is logged in. */
    public static Role getRole() {
        User user = current;
        return user == null ? null : user.getRole();
    }
}
