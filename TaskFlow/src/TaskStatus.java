/**
 * Workflow of a task:
 * To Do -> In Progress -> In Review -> Done (with a few allowed "go back" moves).
 */
public enum TaskStatus {
    TO_DO("To Do"), IN_PROGRESS("In Progress"), IN_REVIEW("In Review"), DONE("Done");

    private final String label;

    TaskStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    /** Statuses that a task in this status is allowed to move to. */
    public TaskStatus[] allowedNext() {
        switch (this) {
            case TO_DO:       return new TaskStatus[]{IN_PROGRESS};
            case IN_PROGRESS: return new TaskStatus[]{TO_DO, IN_REVIEW, DONE};
            case IN_REVIEW:   return new TaskStatus[]{IN_PROGRESS, DONE};
            default:          return new TaskStatus[]{IN_PROGRESS}; // DONE can be re-opened
        }
    }

    public boolean canChangeTo(TaskStatus target) {
        if (target == this) return true;
        for (TaskStatus s : allowedNext()) if (s == target) return true;
        return false;
    }

    /** The next normal step in the workflow. */
    public TaskStatus next() {
        switch (this) {
            case TO_DO:       return IN_PROGRESS;
            case IN_PROGRESS: return IN_REVIEW;
            default:          return DONE;
        }
    }

    @Override
    public String toString() { return label; }
}
