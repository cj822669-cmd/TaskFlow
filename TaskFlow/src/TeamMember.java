/** A person who can be assigned to tasks. */
public class TeamMember {
    private final String id;
    private String name;
    private String role;
    private String email;

    public TeamMember(String id, String name, String role, String email) {
        this.id = id;
        this.name = name;
        this.role = role;
        this.email = email;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getRole() { return role; }
    public String getEmail() { return email; }

    public void setName(String name) { this.name = name; }
    public void setRole(String role) { this.role = role; }
    public void setEmail(String email) { this.email = email; }

    @Override
    public String toString() { return id.isEmpty() ? name : name + " (" + id + ")"; }
}
