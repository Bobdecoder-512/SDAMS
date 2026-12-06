package sdams.admin.model;

/** Parent class of every person in the system. Holds the details that staff and students share. */
public abstract class User implements Saveable {

    private String id;
    private String name;
    private String password;
    private String contact;
    private String gender;

    public User(String id, String name, String password, String contact, String gender) {
        this.id = id;
        this.name = name;
        this.password = password;
        this.contact = contact;
        this.gender = gender;
    }

    @Override
    public String getId() { return id; }

    public String getName() { return name; }

    public String getPassword() { return password; }

    public String getContact() { return contact; }

    public String getGender() { return gender; }
}