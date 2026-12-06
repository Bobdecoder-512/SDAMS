package sdams.admin.model;

/* Every class that is saved as one line in a text file implements this interface. */
public interface Saveable {

    String getId();

    /** Converts the object into one line of its text file. */
    String toFileLine();
}