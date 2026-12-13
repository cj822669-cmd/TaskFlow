import java.io.IOException;
import java.time.LocalDate;
import java.util.*;

/**
 * Business logic of the system. Holds the ArrayLists of projects, team members and tasks,
 * enforces all rules/validation, and notifies the GUI whenever data changes.
 * It contains NO Swing code.
 */
public class TaskManager {
    public static final String[] SORT_OPTIONS = {"Due date", "Priority", "Title", "Status", "Progress"};
    public static final String[] ACCESS_FEATURES = {"Dashboard", "Projects", "Team Members", "Tasks", "Reports", "Settings"};
    private static final String[] DEFAULT_ROLES = {"Project Manager", "Developer", "UI/UX Designer",
            "QA Tester", "Business Analyst", "System Administrator"};

    private final ArrayList<Project> projects = new ArrayList<>();
    private final ArrayList<TeamMember> members = new ArrayList<>();
    private final ArrayList<String> roles = new ArrayList<>();
    private final Map<String, LinkedHashMap<String, Boolean>> roleAccess = new LinkedHashMap<>();
    private final ArrayList<Task> tasks = new ArrayList<>();
    private final List<Runnable> listeners = new ArrayList<>();
    private final DataStore store;

    public TaskManager(DataStore store) { this.store = store; }

    // ------------------------------------------------------------------ loading / saving
    /** Loads saved data, or creates sample data on the very first run. */
    public void load() {
        try {
            if (store.exists()) {
                store.load(this);
            } else {
                SampleData.fill(this);
                initializeRoles();
                store.save(this);
            }
            initializeRoles();
        } catch (Exception e) {
            System.err.println("Could not read data file, using sample data: " + e);
            projects.clear(); members.clear(); roles.clear(); roleAccess.clear(); tasks.clear();
            SampleData.fill(this);
            initializeRoles();
        }
    }

    void loadProject(Project p) { projects.add(p); }
    void loadMember(TeamMember m) { members.add(m); }
    void loadRole(String role) { addRoleIfMissing(role); }
    void loadRole(String role, boolean[] permissions) {
        if (role == null || role.trim().isEmpty()) return;
        addRoleIfMissing(role);
        String roleName = roles.get(findRoleIndex(role));
        LinkedHashMap<String, Boolean> access = defaultPermissions();
        for (int i = 0; permissions != null && i < ACCESS_FEATURES.length && i < permissions.length; i++) {
            access.put(ACCESS_FEATURES[i], permissions[i]);
        }
        roleAccess.put(roleName, access);
    }
    void loadTask(Task t) { tasks.add(t); }

    public void addChangeListener(Runnable r) { listeners.add(r); }

    private void changed() {
        try {
            store.save(this);
        } catch (IOException e) {
            System.err.println("Warning: data could not be saved: " + e.getMessage());
        }
        for (Runnable r : listeners) r.run();
    }

    // ------------------------------------------------------------------ getters
    public List<Project> getProjects() { return Collections.unmodifiableList(projects); }
    public List<TeamMember> getMembers() { return Collections.unmodifiableList(members); }
    public List<String> getRoles() { return Collections.unmodifiableList(roles); }
    public List<Task> getTasks() { return Collections.unmodifiableList(tasks); }

    public boolean hasRoleAccess(String role, String feature) {
        int index = findRoleIndex(role);
        if (index < 0) return false;
        Map<String, Boolean> access = roleAccess.get(roles.get(index));
        return access != null && Boolean.TRUE.equals(access.get(feature));
    }

    public void setRoleAccess(String role, String feature, boolean allowed) throws ValidationException {
        int index = findRoleIndex(role);
        if (index < 0) throw new ValidationException("Please select a role first.");
        if (!isAccessFeature(feature)) throw new ValidationException("Unknown application feature.");
        String roleName = roles.get(index);
        LinkedHashMap<String, Boolean> access = roleAccess.get(roleName);
        if (Boolean.valueOf(allowed).equals(access.get(feature))) return;
        if ("Settings".equals(feature) && !allowed) {
            int enabledRoles = 0;
            for (String candidate : roles) {
                if (hasRoleAccess(candidate, feature)) enabledRoles++;
            }
            if (enabledRoles <= 1)
                throw new ValidationException("At least one role must retain access to Settings.");
        }
        access.put(feature, allowed);
        changed();
    }

    private boolean isAccessFeature(String feature) {
        for (String known : ACCESS_FEATURES) if (known.equals(feature)) return true;
        return false;
    }

    private LinkedHashMap<String, Boolean> defaultPermissions() {
        LinkedHashMap<String, Boolean> access = new LinkedHashMap<>();
        for (String feature : ACCESS_FEATURES) access.put(feature, true);
        return access;
    }

    private void initializeRoles() {
        if (roles.isEmpty()) {
            for (String role : DEFAULT_ROLES) addRoleIfMissing(role);
        }
        for (TeamMember member : members) addRoleIfMissing(member.getRole());
        boolean settingsAvailable = false;
        for (String role : roles) {
            if (hasRoleAccess(role, "Settings")) settingsAvailable = true;
        }
        if (!settingsAvailable && !roles.isEmpty()) {
            roleAccess.get(roles.get(0)).put("Settings", true);
        }
    }

    private void addRoleIfMissing(String role) {
        if (role == null || role.trim().isEmpty()) return;
        for (String existing : roles) {
            if (existing.equalsIgnoreCase(role.trim())) return;
        }
        String name = role.trim();
        roles.add(name);
        roleAccess.put(name, defaultPermissions());
    }

    public Project findProject(String id) {
        for (Project p : projects) if (p.getId().equals(id)) return p;
        return null;
    }

    public TeamMember findMember(String id) {
        for (TeamMember m : members) if (m.getId().equals(id)) return m;
        return null;
    }

    public Task findTask(String id) {
        for (Task t : tasks) if (t.getId().equals(id)) return t;
        return null;
    }

    public String getMemberName(String id) {
        TeamMember m = findMember(id);
        return m == null ? "Unassigned" : m.getName();
    }

    public String getProjectName(String id) {
        Project p = findProject(id);
        return p == null ? "?" : p.getName();
    }

    public List<Task> tasksOfProject(String projectId) {
        List<Task> r = new ArrayList<>();
        for (Task t : tasks) if (t.getProjectId().equals(projectId)) r.add(t);
        return r;
    }

    public List<Task> tasksOfMember(String memberId) {
        List<Task> r = new ArrayList<>();
        for (Task t : tasks) if (t.getAssigneeId().equals(memberId)) r.add(t);
        return r;
    }

    // ------------------------------------------------------------------ ID generation
    private String nextId(String prefix, List<String> existing) {
        int max = 0;
        for (String id : existing) {
            try {
                max = Math.max(max, Integer.parseInt(id.substring(id.lastIndexOf('-') + 1)));
            } catch (NumberFormatException ignored) { }
        }
        return String.format("%s-%03d", prefix, max + 1);
    }

    public String nextProjectId() {
        List<String> ids = new ArrayList<>();
        for (Project p : projects) ids.add(p.getId());
        return nextId("PRJ", ids);
    }

    public String nextMemberId() {
        List<String> ids = new ArrayList<>();
        for (TeamMember m : members) ids.add(m.getId());
        return nextId("EMP", ids);
    }

    public String nextTaskId() {
        List<String> ids = new ArrayList<>();
        for (Task t : tasks) ids.add(t.getId());
        return nextId("TSK", ids);
    }

    // ------------------------------------------------------------------ PROJECTS
    public Project addProject(String name, String desc, String start, String due) throws ValidationException {
        name = Validator.required(name, "Project name", 50);
        desc = Validator.optional(desc, "Description", 300);
        LocalDate s = Validator.date(start, "Start date");
        LocalDate d = Validator.date(due, "Due date");
        if (d.isBefore(s)) throw new ValidationException("The due date cannot be earlier than the start date.");
        for (Project p : projects) {
            if (p.getName().equalsIgnoreCase(name))
                throw new ValidationException("A project named \"" + name + "\" already exists.");
        }
        Project p = new Project(nextProjectId(), name, desc, s, d, ProjectStatus.ACTIVE);
        projects.add(p);
        changed();
        return p;
    }

    public void updateProject(String id, String name, String desc, String start, String due,
                              ProjectStatus status) throws ValidationException {
        Project p = findProject(id);
        if (p == null) throw new ValidationException("Please select a project from the table first.");
        name = Validator.required(name, "Project name", 50);
        desc = Validator.optional(desc, "Description", 300);
        LocalDate s = Validator.date(start, "Start date");
        LocalDate d = Validator.date(due, "Due date");
        if (d.isBefore(s)) throw new ValidationException("The due date cannot be earlier than the start date.");
        for (Project other : projects) {
            if (other != p && other.getName().equalsIgnoreCase(name))
                throw new ValidationException("Another project is already named \"" + name + "\".");
        }
        List<Task> own = tasksOfProject(id);
        for (Task t : own) {
            if (t.getDueDate().isAfter(d))
                throw new ValidationException("Task " + t.getId() + " is due on " + Validator.format(t.getDueDate())
                        + ", which is after the new project due date. Adjust the task first.");
        }
        if (status == ProjectStatus.COMPLETED) {
            for (Task t : own) {
                if (t.getStatus() != TaskStatus.DONE)
                    throw new ValidationException("Cannot mark the project as Completed: task " + t.getId()
                            + " (" + t.getTitle() + ") is not Done yet.");
            }
        }
        p.setName(name); p.setDescription(desc); p.setStartDate(s); p.setDueDate(d); p.setStatus(status);
        changed();
    }

    public void deleteProject(String id) throws ValidationException {
        Project p = findProject(id);
        if (p == null) throw new ValidationException("Please select a project from the table first.");
        int n = tasksOfProject(id).size();
        if (n > 0) {
            throw new ValidationException("Cannot delete \"" + p.getName() + "\" because it still has " + n
                    + " task(s). Delete its tasks first, or set the project status to Completed instead.");
        }
        projects.remove(p);
        changed();
    }

    /** Average progress of all tasks in a project (0 if it has no tasks). */
    public int projectProgress(Project p) {
        List<Task> own = tasksOfProject(p.getId());
        if (own.isEmpty()) return 0;
        int sum = 0;
        for (Task t : own) sum += t.getProgress();
        return Math.round((float) sum / own.size());
    }

    // ------------------------------------------------------------------ TEAM MEMBERS
    public void addRole(String name) throws ValidationException {
        name = Validator.required(name, "Role name", 30);
        for (String role : roles) {
            if (role.equalsIgnoreCase(name))
                throw new ValidationException("A role named \"" + name + "\" already exists.");
        }
        roles.add(name);
        roleAccess.put(name, defaultPermissions());
        changed();
    }

    public void updateRole(String currentName, String newName) throws ValidationException {
        int index = findRoleIndex(currentName);
        if (index < 0) throw new ValidationException("Please select a role to update.");
        newName = Validator.required(newName, "Role name", 30);
        for (int i = 0; i < roles.size(); i++) {
            if (i != index && roles.get(i).equalsIgnoreCase(newName))
                throw new ValidationException("A role named \"" + newName + "\" already exists.");
        }

        String oldName = roles.get(index);
        LinkedHashMap<String, Boolean> permissions = roleAccess.remove(oldName);
        roles.set(index, newName);
        roleAccess.put(newName, permissions);
        for (TeamMember member : members) {
            if (member.getRole().equalsIgnoreCase(oldName)) member.setRole(newName);
        }
        changed();
    }

    public void deleteRole(String name) throws ValidationException {
        int index = findRoleIndex(name);
        if (index < 0) throw new ValidationException("Please select a role to delete.");
        if (roles.size() == 1)
            throw new ValidationException("At least one role must remain available.");
        for (TeamMember member : members) {
            if (member.getRole().equalsIgnoreCase(roles.get(index)))
                throw new ValidationException("Cannot delete \"" + roles.get(index)
                        + "\" while team members are assigned to it. Reassign them first.");
        }
        String role = roles.remove(index);
        roleAccess.remove(role);
        changed();
    }

    private int findRoleIndex(String name) {
        if (name == null) return -1;
        for (int i = 0; i < roles.size(); i++) {
            if (roles.get(i).equalsIgnoreCase(name.trim())) return i;
        }
        return -1;
    }

    public TeamMember addMember(String name, String role, String email) throws ValidationException {
        name = Validator.required(name, "Name", 40);
        role = Validator.required(role, "Role", 30);
        email = Validator.email(email);
        for (TeamMember m : members) {
            if (m.getEmail().equalsIgnoreCase(email))
                throw new ValidationException("The email \"" + email + "\" is already used by " + m.getName() + ".");
        }
        TeamMember m = new TeamMember(nextMemberId(), name, role, email);
        addRoleIfMissing(role);
        members.add(m);
        changed();
        return m;
    }

    public void updateMember(String id, String name, String role, String email) throws ValidationException {
        TeamMember m = findMember(id);
        if (m == null) throw new ValidationException("Please select a team member from the table first.");
        name = Validator.required(name, "Name", 40);
        role = Validator.required(role, "Role", 30);
        email = Validator.email(email);
        for (TeamMember other : members) {
            if (other != m && other.getEmail().equalsIgnoreCase(email))
                throw new ValidationException("The email \"" + email + "\" is already used by " + other.getName() + ".");
        }
        addRoleIfMissing(role);
        m.setName(name); m.setRole(role); m.setEmail(email);
        changed();
    }

    public void deleteMember(String id) throws ValidationException {
        TeamMember m = findMember(id);
        if (m == null) throw new ValidationException("Please select a team member from the table first.");
        int n = tasksOfMember(id).size();
        if (n > 0) {
            throw new ValidationException(m.getName() + " cannot be deleted because " + n
                    + " task(s) are assigned to this member. Re-assign those tasks first.");
        }
        members.remove(m);
        changed();
    }

    // ------------------------------------------------------------------ TASKS
    public Task addTask(String projectId, String title, String desc, String assigneeId,
                        String due, Priority priority) throws ValidationException {
        Project p = findProject(projectId);
        if (p == null) throw new ValidationException("Please select a project for this task.");
        if (p.getStatus() == ProjectStatus.COMPLETED)
            throw new ValidationException("Project \"" + p.getName() + "\" is Completed. Re-open it before adding tasks.");
        title = Validator.required(title, "Task title", 60);
        desc = Validator.optional(desc, "Description", 300);
        LocalDate d = Validator.date(due, "Due date");
        if (d.isBefore(LocalDate.now()))
            throw new ValidationException("The due date of a new task cannot be in the past.");
        if (d.isAfter(p.getDueDate()))
            throw new ValidationException("The task is due after the project's due date ("
                    + Validator.format(p.getDueDate()) + "). Choose an earlier date.");
        if (assigneeId == null) assigneeId = "";
        if (!assigneeId.isEmpty() && findMember(assigneeId) == null)
            throw new ValidationException("The selected team member does not exist.");
        for (Task t : tasksOfProject(projectId)) {
            if (t.getTitle().equalsIgnoreCase(title))
                throw new ValidationException("This project already has a task titled \"" + title + "\".");
        }
        if (priority == null) priority = Priority.MEDIUM;
        Task t = new Task(nextTaskId(), projectId, title, desc, assigneeId, d, priority,
                TaskStatus.TO_DO, 0, LocalDate.now(), null);
        tasks.add(t);
        changed();
        return t;
    }

    public void updateTask(String id, String title, String desc, String assigneeId, String due,
                           Priority priority, TaskStatus status, int progress) throws ValidationException {
        Task t = findTask(id);
        if (t == null) throw new ValidationException("Please select a task from the table first.");
        Project p = findProject(t.getProjectId());
        title = Validator.required(title, "Task title", 60);
        desc = Validator.optional(desc, "Description", 300);
        LocalDate d = Validator.date(due, "Due date");
        if (p != null && d.isAfter(p.getDueDate()))
            throw new ValidationException("The task is due after the project's due date ("
                    + Validator.format(p.getDueDate()) + ").");
        if (assigneeId == null) assigneeId = "";
        if (!assigneeId.isEmpty() && findMember(assigneeId) == null)
            throw new ValidationException("The selected team member does not exist.");
        for (Task other : tasksOfProject(t.getProjectId())) {
            if (other != t && other.getTitle().equalsIgnoreCase(title))
                throw new ValidationException("This project already has a task titled \"" + title + "\".");
        }
        checkTransition(t.getStatus(), status);
        int finalProgress = resolveProgress(status, progress);

        t.setTitle(title); t.setDescription(desc); t.setAssigneeId(assigneeId); t.setDueDate(d);
        t.setPriority(priority);
        applyStatus(t, status, finalProgress);
        changed();
    }

    /** Moves a task to the next step of the workflow (To Do -> In Progress -> In Review -> Done). */
    public TaskStatus advanceStatus(String id) throws ValidationException {
        Task t = findTask(id);
        if (t == null) throw new ValidationException("Please select a task from the table first.");
        if (t.getStatus() == TaskStatus.DONE)
            throw new ValidationException("This task is already Done. Change its status manually to re-open it.");
        changeStatus(id, t.getStatus().next());
        return t.getStatus();
    }

    public void changeStatus(String id, TaskStatus target) throws ValidationException {
        Task t = findTask(id);
        if (t == null) throw new ValidationException("Please select a task from the table first.");
        checkTransition(t.getStatus(), target);
        int p = t.getProgress();
        if ((target == TaskStatus.IN_PROGRESS || target == TaskStatus.IN_REVIEW) && p >= 100) p = 90;
        applyStatus(t, target, resolveProgress(target, p));
        changed();
    }

    public void deleteTask(String id) throws ValidationException {
        Task t = findTask(id);
        if (t == null) throw new ValidationException("Please select a task from the table first.");
        if (t.getStatus() == TaskStatus.DONE)
            throw new ValidationException("Completed tasks cannot be deleted because they are kept as project records.");
        tasks.remove(t);
        changed();
    }

    private void checkTransition(TaskStatus from, TaskStatus to) throws ValidationException {
        if (!from.canChangeTo(to)) {
            StringBuilder allowed = new StringBuilder();
            for (TaskStatus s : from.allowedNext()) {
                if (allowed.length() > 0) allowed.append(", ");
                allowed.append(s.getLabel());
            }
            throw new ValidationException("Invalid status change: " + from.getLabel() + " -> " + to.getLabel()
                    + ". From " + from.getLabel() + " you can only move to: " + allowed + ".");
        }
    }

    private int resolveProgress(TaskStatus s, int p) throws ValidationException {
        if (p < 0 || p > 100) throw new ValidationException("Progress must be between 0 and 100.");
        switch (s) {
            case DONE:   return 100;
            case TO_DO:  return 0;
            default:
                if (p >= 100)
                    throw new ValidationException("100% progress means the task is finished. "
                            + "Set the status to Done, or lower the progress.");
                return p;
        }
    }

    private void applyStatus(Task t, TaskStatus s, int progress) {
        t.setStatus(s);
        t.setProgress(progress);
        t.setCompletedDate(s == TaskStatus.DONE
                ? (t.getCompletedDate() != null ? t.getCompletedDate() : LocalDate.now()) : null);
    }

    // ------------------------------------------------------------------ SEARCH / FILTER / SORT
    /**
     * @param projectId  null = any project
     * @param assigneeId null = anyone, "" = unassigned only
     */
    public List<Task> searchTasks(String keyword, String projectId, TaskStatus status, Priority priority,
                                  String assigneeId, boolean overdueOnly, boolean hideDone, String sortBy) {
        String k = keyword == null ? "" : keyword.trim().toLowerCase();
        List<Task> result = new ArrayList<>();
        for (Task t : tasks) {
            if (projectId != null && !t.getProjectId().equals(projectId)) continue;
            if (status != null && t.getStatus() != status) continue;
            if (priority != null && t.getPriority() != priority) continue;
            if (assigneeId != null && !t.getAssigneeId().equals(assigneeId)) continue;
            if (overdueOnly && !t.isOverdue()) continue;
            if (hideDone && t.getStatus() == TaskStatus.DONE) continue;
            if (!k.isEmpty()) {
                String hay = (t.getId() + " " + t.getTitle() + " " + t.getDescription() + " "
                        + getMemberName(t.getAssigneeId()) + " " + getProjectName(t.getProjectId())).toLowerCase();
                if (!hay.contains(k)) continue;
            }
            result.add(t);
        }
        Comparator<Task> byDue = Comparator.comparing(Task::getDueDate);
        Comparator<Task> cmp;
        switch (sortBy == null ? "" : sortBy) {
            case "Priority":
                cmp = Comparator.comparing((Task t) -> t.getPriority()).reversed().thenComparing(byDue);
                break;
            case "Title":
                cmp = Comparator.comparing((Task t) -> t.getTitle().toLowerCase());
                break;
            case "Status":
                cmp = Comparator.comparing((Task t) -> t.getStatus()).thenComparing(byDue);
                break;
            case "Progress":
                cmp = Comparator.comparingInt((Task t) -> t.getProgress()).reversed();
                break;
            default:
                cmp = byDue.thenComparing((Task t) -> t.getPriority(), Comparator.reverseOrder());
        }
        result.sort(cmp);
        return result;
    }

    // ------------------------------------------------------------------ STATISTICS
    public int countByStatus(TaskStatus s) {
        int n = 0;
        for (Task t : tasks) if (t.getStatus() == s) n++;
        return n;
    }

    public int countOverdue() {
        int n = 0;
        for (Task t : tasks) if (t.isOverdue()) n++;
        return n;
    }
}
