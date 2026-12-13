import java.time.LocalDate;

/** A single task that belongs to a project and may be assigned to a team member. */
public class Task {
    private final String id;
    private final String projectId;
    private String title;
    private String description;
    private String assigneeId;      // "" means unassigned
    private LocalDate dueDate;
    private Priority priority;
    private TaskStatus status;
    private int progress;           // 0 - 100
    private final LocalDate createdDate;
    private LocalDate completedDate; // null until Done

    public Task(String id, String projectId, String title, String description,
                String assigneeId, LocalDate dueDate, Priority priority,
                TaskStatus status, int progress,
                LocalDate createdDate, LocalDate completedDate) {
        this.id = id;
        this.projectId = projectId;
        this.title = title;
        this.description = description;
        this.assigneeId = assigneeId == null ? "" : assigneeId;
        this.dueDate = dueDate;
        this.priority = priority;
        this.status = status;
        this.progress = progress;
        this.createdDate = createdDate;
        this.completedDate = completedDate;
    }

    public String getId() { return id; }
    public String getProjectId() { return projectId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getAssigneeId() { return assigneeId; }
    public LocalDate getDueDate() { return dueDate; }
    public Priority getPriority() { return priority; }
    public TaskStatus getStatus() { return status; }
    public int getProgress() { return progress; }
    public LocalDate getCreatedDate() { return createdDate; }
    public LocalDate getCompletedDate() { return completedDate; }

    public void setTitle(String title) { this.title = title; }
    public void setDescription(String description) { this.description = description; }
    public void setAssigneeId(String assigneeId) { this.assigneeId = assigneeId == null ? "" : assigneeId; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }
    public void setPriority(Priority priority) { this.priority = priority; }
    public void setStatus(TaskStatus status) { this.status = status; }
    public void setProgress(int progress) { this.progress = progress; }
    public void setCompletedDate(LocalDate completedDate) { this.completedDate = completedDate; }

    /** A task is overdue when it is not Done and its due date has already passed. */
    public boolean isOverdue() {
        return status != TaskStatus.DONE && dueDate.isBefore(LocalDate.now());
    }

    @Override
    public String toString() { return id + " - " + title; }
}
