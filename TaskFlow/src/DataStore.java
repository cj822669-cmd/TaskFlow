import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;

/**
 * Saves and loads all records in a simple tab-separated text file so the data
 * is kept after the program is closed and reopened.
 */
public class DataStore {
    private final File file;

    public DataStore(String path) { this.file = new File(path); }

    public boolean exists() { return file.exists(); }

    public String getPath() { return file.getAbsolutePath(); }

    public void save(TaskManager m) throws IOException {
        Path target = file.toPath().toAbsolutePath();
        Path tmp = Files.createTempFile(target.getParent(), "taskflow-", ".tmp");
        boolean moved = false;
        try {
            try (BufferedWriter w = Files.newBufferedWriter(tmp, StandardCharsets.UTF_8)) {
                for (Project p : m.getProjects()) {
                    writeRecord(w, "P", p.getId(), p.getName(), p.getDescription(),
                            p.getStartDate().toString(), p.getDueDate().toString(), p.getStatus().name());
                }
                for (String role : m.getRoles()) {
                    String[] record = new String[TaskManager.ACCESS_FEATURES.length + 2];
                    record[0] = "R";
                    record[1] = role;
                    for (int i = 0; i < TaskManager.ACCESS_FEATURES.length; i++) {
                        record[i + 2] = String.valueOf(m.hasRoleAccess(role, TaskManager.ACCESS_FEATURES[i]));
                    }
                    writeRecord(w, record);
                }
                for (TeamMember t : m.getMembers()) {
                    writeRecord(w, "M", t.getId(), t.getName(), t.getRole(), t.getEmail());
                }
                for (Task t : m.getTasks()) {
                    writeRecord(w, "T", t.getId(), t.getProjectId(), t.getTitle(), t.getDescription(),
                            t.getAssigneeId(), t.getDueDate().toString(), t.getPriority().name(),
                            t.getStatus().name(), String.valueOf(t.getProgress()),
                            t.getCreatedDate().toString(),
                            t.getCompletedDate() == null ? "" : t.getCompletedDate().toString());
                }
            }
            try {
                Files.move(tmp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException ex) {
                Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
            }
            moved = true;
        } finally {
            if (!moved) Files.deleteIfExists(tmp);
        }
    }

    public void load(TaskManager m) throws IOException {
        try (BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8))) {
            String line;
            while ((line = r.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] f = line.split("\t", -1);
                for (int i = 0; i < f.length; i++) f[i] = unescape(f[i]);
                switch (f[0]) {
                    case "P":
                        m.loadProject(new Project(f[1], f[2], f[3], LocalDate.parse(f[4]),
                                LocalDate.parse(f[5]), ProjectStatus.valueOf(f[6])));
                        break;
                    case "M":
                        m.loadMember(new TeamMember(f[1], f[2], f[3], f[4]));
                        break;
                    case "R": {
                        boolean[] permissions = new boolean[TaskManager.ACCESS_FEATURES.length];
                        java.util.Arrays.fill(permissions, true);
                        for (int i = 0; i < permissions.length && i + 2 < f.length; i++) {
                            if ("true".equalsIgnoreCase(f[i + 2])) permissions[i] = true;
                            else if ("false".equalsIgnoreCase(f[i + 2])) permissions[i] = false;
                        }
                        m.loadRole(f[1], permissions);
                        break;
                    }
                    case "T":
                        m.loadTask(new Task(f[1], f[2], f[3], f[4], f[5], LocalDate.parse(f[6]),
                                Priority.valueOf(f[7]), TaskStatus.valueOf(f[8]), Integer.parseInt(f[9]),
                                LocalDate.parse(f[10]), f[11].isEmpty() ? null : LocalDate.parse(f[11])));
                        break;
                    default:
                        break;
                }
            }
        }
    }

    private static String join(String... parts) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < parts.length; i++) {
            if (i > 0) sb.append('\t');
            sb.append(escape(parts[i]));
        }
        return sb.toString();
    }

    private static void writeRecord(BufferedWriter writer, String... parts) throws IOException {
        writer.write(join(parts));
        writer.newLine();
    }

    private static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\t", "\\t").replace("\r", "").replace("\n", "\\n");
    }

    private static String unescape(String s) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\\' && i + 1 < s.length()) {
                char n = s.charAt(++i);
                sb.append(n == 't' ? '\t' : n == 'n' ? '\n' : n);
            } else {
                sb.append(c);
            }
        }
        return sb.toString();
    }
}
