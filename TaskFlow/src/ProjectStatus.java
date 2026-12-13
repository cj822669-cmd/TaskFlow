/** Status of a whole project. */
public enum ProjectStatus {
    ACTIVE("Active"), ON_HOLD("On Hold"), COMPLETED("Completed");

    private final String label;

    ProjectStatus(String label) { this.label = label; }

    public String getLabel() { return label; }

    @Override
    public String toString() { return label; }
}
