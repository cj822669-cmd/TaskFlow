import java.time.LocalDate;

/** A project that groups many tasks. */
public class Project {
    private final String id;
    private String name;
    private String description;
    private LocalDate startDate;
    private LocalDate dueDate;
    private ProjectStatus status;

    public Project(String id, String name, String description,
                   LocalDate startDate, LocalDate dueDate, ProjectStatus status) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.startDate = startDate;
        this.dueDate = dueDate;
        this.status = status;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getDueDate() { return dueDate; }
    public ProjectStatus getStatus() { return status; }

    public void setName(String name) { this.name = name; }
    public void setDescription(String description) { this.description = description; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setStatus(ProjectStatus status) { this.status = status; }

    @Override
    public String toString() { return id + " - " + name; }
}
