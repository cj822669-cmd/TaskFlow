import java.time.LocalDate;

/** Realistic (fictional) demo data used the first time the program runs. */
public final class SampleData {
    private SampleData() { }

    public static void fill(TaskManager m) {
        LocalDate d = LocalDate.now();

        m.loadProject(new Project("PRJ-001", "Website Redesign", "Redesign the company website with a modern, mobile-friendly layout.",
                d.minusDays(30), d.plusDays(30), ProjectStatus.ACTIVE));
        m.loadProject(new Project("PRJ-002", "Mobile App Launch", "Build and release version 1.0 of the customer mobile app.",
                d.minusDays(14), d.plusDays(60), ProjectStatus.ACTIVE));
        m.loadProject(new Project("PRJ-003", "Office Network Upgrade", "Replace old network equipment in the main office.",
                d.minusDays(60), d.plusDays(10), ProjectStatus.ACTIVE));

        m.loadMember(new TeamMember("EMP-001", "Maria Santos", "Project Manager", "maria.santos@example.com"));
        m.loadMember(new TeamMember("EMP-002", "Juan Dela Cruz", "Developer", "juan.delacruz@example.com"));
        m.loadMember(new TeamMember("EMP-003", "Ana Reyes", "UI/UX Designer", "ana.reyes@example.com"));
        m.loadMember(new TeamMember("EMP-004", "Carlo Mendoza", "QA Tester", "carlo.mendoza@example.com"));

        m.loadTask(new Task("TSK-001", "PRJ-001", "Design homepage mockup", "Create the homepage design in Figma.", "EMP-003",
                d.minusDays(5), Priority.HIGH, TaskStatus.DONE, 100, d.minusDays(28), d.minusDays(7)));
        m.loadTask(new Task("TSK-002", "PRJ-001", "Develop responsive layout", "Code the layout using HTML/CSS.", "EMP-002",
                d.plusDays(7), Priority.HIGH, TaskStatus.IN_PROGRESS, 60, d.minusDays(20), null));
        m.loadTask(new Task("TSK-003", "PRJ-001", "Write product page content", "Prepare all text for the product pages.", "EMP-001",
                d.minusDays(2), Priority.MEDIUM, TaskStatus.IN_PROGRESS, 40, d.minusDays(18), null));
        m.loadTask(new Task("TSK-004", "PRJ-001", "Cross-browser testing", "Test on Chrome, Firefox, Edge and Safari.", "EMP-004",
                d.plusDays(20), Priority.MEDIUM, TaskStatus.TO_DO, 0, d.minusDays(10), null));
        m.loadTask(new Task("TSK-005", "PRJ-002", "Define app requirements", "Meet stakeholders and write the requirements list.", "EMP-001",
                d.minusDays(3), Priority.URGENT, TaskStatus.DONE, 100, d.minusDays(14), d.minusDays(4)));
        m.loadTask(new Task("TSK-006", "PRJ-002", "Build login module", "Implement sign-in and registration screens.", "EMP-002",
                d.plusDays(14), Priority.URGENT, TaskStatus.IN_REVIEW, 85, d.minusDays(10), null));
        m.loadTask(new Task("TSK-007", "PRJ-002", "Create app icons and UI kit", "Design icons and reusable UI components.", "EMP-003",
                d.plusDays(10), Priority.LOW, TaskStatus.IN_PROGRESS, 30, d.minusDays(8), null));
        m.loadTask(new Task("TSK-008", "PRJ-002", "Prepare test plan", "Write test cases for all major features.", "EMP-004",
                d.plusDays(30), Priority.MEDIUM, TaskStatus.TO_DO, 0, d.minusDays(5), null));
        m.loadTask(new Task("TSK-009", "PRJ-003", "Survey current network setup", "Document existing switches and cabling.", "EMP-002",
                d.minusDays(10), Priority.HIGH, TaskStatus.DONE, 100, d.minusDays(50), d.minusDays(12)));
        m.loadTask(new Task("TSK-010", "PRJ-003", "Purchase switches and cables", "Get quotations and purchase equipment.", "EMP-001",
                d.plusDays(3), Priority.HIGH, TaskStatus.IN_PROGRESS, 50, d.minusDays(15), null));
        m.loadTask(new Task("TSK-011", "PRJ-003", "Install and configure router", "Install the new router and test connectivity.", "",
                d.plusDays(8), Priority.URGENT, TaskStatus.TO_DO, 0, d.minusDays(3), null));
    }
}
