import java.io.Serializable;

/** Shared abstraction for all people in the hospital. */
public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String id;
    private final String name;
    private final String phone;

    protected Person(String id, String name, String phone) {
        this.id = Validators.required(id, "ID");
        this.name = Validators.required(name, "Name");
        this.phone = Validators.phone(phone);
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }

    // Subclasses override this method: runtime polymorphism.
    public abstract String getRole();

    @Override
    public String toString() { return name + " (" + id + ")"; }
}
