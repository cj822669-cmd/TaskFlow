import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.List;

/** Builds the text reports shown in the Reports screen. */
public class ReportGenerator {
    public static final String[] REPORT_TYPES = {
            "Project Progress Report", "Overdue Tasks Report", "Team Workload Report", "Task Status Summary"};

    private final TaskManager mgr;

    public ReportGenerator(TaskManager mgr) { this.mgr = mgr; }

    public String generate(String type) {
        switch (type) {
            case "Overdue Tasks Report":  return overdueReport();
            case "Team Workload Report":  return workloadReport();
            case "Task Status Summary":   return statusSummary();
            default:                      return projectProgressReport();
        }
    }

    private String header(String title) {
        String line = "==========================================================================";
        return line + "\n  TASKFLOW - " + title.toUpperCase() + "\n  Generated: "
                + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")) + "\n" + line + "\n\n";
    }

    private String bar(int pct) {
        int filled = pct / 5;
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < 20; i++) sb.append(i < filled ? '#' : '-');
        return sb.append("] ").append(pct).append('%').toString();
    }

    public String projectProgressReport() {
        StringBuilder sb = new StringBuilder(header("Project Progress Report"));
        if (mgr.getProjects().isEmpty()) return sb.append("No projects yet.\n").toString();
        for (Project p : mgr.getProjects()) {
            List<Task> own = mgr.tasksOfProject(p.getId());
            int done = 0, review = 0, prog = 0, todo = 0, late = 0;
            for (Task t : own) {
                switch (t.getStatus()) {
                    case DONE: done++; break;
                    case IN_REVIEW: review++; break;
                    case IN_PROGRESS: prog++; break;
                    default: todo++;
                }
                if (t.isOverdue()) late++;
            }
            sb.append(String.format("%s  %s  [%s]%n", p.getId(), p.getName(), p.getStatus().getLabel()));
            sb.append(String.format("   Period  : %s to %s%n", Validator.format(p.getStartDate()), Validator.format(p.getDueDate())));
            sb.append(String.format("   Progress: %s%n", bar(mgr.projectProgress(p))));
            sb.append(String.format("   Tasks   : %d total | %d done | %d in review | %d in progress | %d to do | %d overdue%n%n",
                    own.size(), done, review, prog, todo, late));
        }
        return sb.toString();
    }

    public String overdueReport() {
        StringBuilder sb = new StringBuilder(header("Overdue Tasks Report"));
        List<Task> list = mgr.searchTasks(null, null, null, null, null, true, true, "Due date");
        if (list.isEmpty()) return sb.append("Great news - there are no overdue tasks.\n").toString();
        sb.append(String.format("%-8s %-28s %-20s %-16s %-11s %-6s %s%n",
                "ID", "Task", "Project", "Assignee", "Due", "Late", "Priority"));
        sb.append("--------------------------------------------------------------------------------------------------\n");
        for (Task t : list) {
            long days = ChronoUnit.DAYS.between(t.getDueDate(), LocalDate.now());
            sb.append(String.format("%-8s %-28s %-20s %-16s %-11s %-6s %s%n",
                    t.getId(), cut(t.getTitle(), 28), cut(mgr.getProjectName(t.getProjectId()), 20),
                    cut(mgr.getMemberName(t.getAssigneeId()), 16), Validator.format(t.getDueDate()),
                    days + "d", t.getPriority().getLabel()));
        }
        sb.append("\nTotal overdue tasks: ").append(list.size()).append('\n');
        return sb.toString();
    }

    public String workloadReport() {
        StringBuilder sb = new StringBuilder(header("Team Workload Report"));
        sb.append(String.format("%-18s %-16s %-9s %-6s %-6s %-8s %s%n",
                "Member", "Role", "Assigned", "Open", "Done", "Overdue", "Avg Progress"));
        sb.append("--------------------------------------------------------------------------------\n");
        for (TeamMember m : mgr.getMembers()) {
            sb.append(workloadLine(m.getName(), m.getRole(), mgr.tasksOfMember(m.getId())));
        }
        sb.append(workloadLine("(Unassigned)", "-", mgr.tasksOfMember("")));
        return sb.toString();
    }

    private String workloadLine(String name, String role, List<Task> list) {
        int open = 0, done = 0, late = 0, sum = 0;
        for (Task t : list) {
            if (t.getStatus() == TaskStatus.DONE) done++; else open++;
            if (t.isOverdue()) late++;
            sum += t.getProgress();
        }
        int avg = list.isEmpty() ? 0 : Math.round((float) sum / list.size());
        return String.format("%-18s %-16s %-9d %-6d %-6d %-8d %d%%%n",
                cut(name, 18), cut(role, 16), list.size(), open, done, late, avg);
    }

    public String statusSummary() {
        StringBuilder sb = new StringBuilder(header("Task Status Summary"));
        sb.append(String.format("%-14s %6s%n", "Status", "Tasks"));
        sb.append("---------------------\n");
        for (TaskStatus s : TaskStatus.values()) sb.append(String.format("%-14s %6d%n", s.getLabel(), mgr.countByStatus(s)));
        sb.append(String.format("%-14s %6d%n%n", "TOTAL", mgr.getTasks().size()));
        sb.append("Open tasks by priority\n---------------------\n");
        for (Priority pr : Priority.values()) {
            int n = 0;
            for (Task t : mgr.getTasks()) if (t.getPriority() == pr && t.getStatus() != TaskStatus.DONE) n++;
            sb.append(String.format("%-14s %6d%n", pr.getLabel(), n));
        }
        sb.append("\nOverdue tasks: ").append(mgr.countOverdue()).append('\n');
        return sb.toString();
    }

    private String cut(String s, int max) {
        return s.length() <= max ? s : s.substring(0, max - 2) + "..";
    }
}
