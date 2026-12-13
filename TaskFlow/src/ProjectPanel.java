import java.awt.*;
import java.time.LocalDate;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/** Screen for adding, viewing, searching, updating and deleting projects. */
public class ProjectPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient TaskManager mgr;

    private final JTextField idField = Theme.field();
    private final JTextField nameField = Theme.field("e.g. Website Redesign");
    private final JTextField startField = Theme.field("yyyy-MM-dd");
    private final JTextField dueField = Theme.field("yyyy-MM-dd");
    private final JTextArea descArea = Theme.textArea(3);
    private final JComboBox<ProjectStatus> statusBox = new JComboBox<>(ProjectStatus.values());
    private final JTextField searchField = Theme.field("Search by ID, name or status...");
    private final JLabel banner = Theme.banner();
    private final JButton addBtn = Theme.button("Add Project", Theme.SUCCESS);
    private final JButton updateBtn = Theme.button("Save Changes", Theme.PRIMARY);
    private final JButton deleteBtn = Theme.button("Delete", Theme.DANGER);
    private final JButton clearBtn = Theme.button("Clear / New", Theme.GRAY_BTN);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Project", "Start", "Due", "Status", "Tasks", "Progress"}, 0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = Theme.table(model);

    public ProjectPanel(TaskManager mgr) {
        this.mgr = mgr;
        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(Theme.header("Projects", "Create projects, then add tasks to them. Click a row to edit it."), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.EAST);

        mgr.addChangeListener(this::refresh);
        clearForm();
        refresh();
    }

    private JPanel buildTable() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));
        searchField.setPreferredSize(new Dimension(300, 36));
        JPanel top = new JPanel(new BorderLayout(10, 0));
        top.setOpaque(false);
        top.add(searchField, BorderLayout.CENTER);
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refresh(); }
            public void removeUpdate(DocumentEvent e) { refresh(); }
            public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadSelected(); });
        int[] w = {70, 220, 100, 100, 110, 60, 80};
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        table.setRowHeight(58);
        table.getColumnModel().getColumn(1).setCellRenderer(new Theme.WrappedTextRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new Theme.PillRenderer(Theme::badgeColor));
        card.add(top, BorderLayout.NORTH);
        card.add(Theme.scroll(table, 0), BorderLayout.CENTER);
        return card;
    }

    private JPanel buildForm() {
        JPanel card = Theme.card();
        card.setLayout(new GridBagLayout());
        card.setPreferredSize(new Dimension(360, 100));
        idField.setEditable(false);
        idField.setBackground(Theme.BG);
        idField.setForeground(Theme.TEXT);
        Theme.styleCombo(statusBox, 100);

        Theme.addWide(card, Theme.section("Project Details"), 0);
        Theme.addWide(card, banner, 10);
        Theme.addField(card, "Project ID (automatic)", idField);
        Theme.addField(card, "Project name *", nameField);
        Theme.addField(card, "Description", Theme.scroll(descArea, 76));
        Theme.addPair(card, "Start date *", startField, "Due date *", dueField);
        Theme.addField(card, "Status", statusBox);

        JPanel btns = new JPanel(new GridLayout(2, 2, 10, 10));
        btns.setOpaque(false);
        addBtn.addActionListener(e -> onAdd());
        updateBtn.addActionListener(e -> onUpdate());
        deleteBtn.addActionListener(e -> onDelete());
        clearBtn.addActionListener(e -> { table.clearSelection(); clearForm(); });
        btns.add(addBtn); btns.add(updateBtn); btns.add(deleteBtn); btns.add(clearBtn);
        Theme.addWide(card, btns, 18);
        Theme.addFiller(card);
        return card;
    }

    private void setMode(boolean editing) {
        addBtn.setEnabled(!editing);
        updateBtn.setEnabled(editing);
        deleteBtn.setEnabled(editing);
        Theme.setBanner(banner, editing, editing
                ? "EDITING " + idField.getText() + ". Change the details and click Save Changes."
                : "NEW PROJECT. Fill in the form and click Add Project.");
    }

    private void onAdd() {
        try {
            Project p = mgr.addProject(nameField.getText(), descArea.getText(), startField.getText(), dueField.getText());
            clearForm();
            Theme.success(this, "Project " + p.getId() + " (" + p.getName() + ") was created.");
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    private void onUpdate() {
        try {
            mgr.updateProject(idField.getText(), nameField.getText(), descArea.getText(),
                    startField.getText(), dueField.getText(), (ProjectStatus) statusBox.getSelectedItem());
            Theme.success(this, "Project " + idField.getText() + " was updated.");
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    private void onDelete() {
        try {
            if (idField.getText().isEmpty()) throw new ValidationException("Please select a project from the table first.");
            if (!Theme.confirm(this, "Delete project " + idField.getText() + " (" + nameField.getText() + ")?")) return;
            mgr.deleteProject(idField.getText());
            clearForm();
            Theme.success(this, "The project was deleted.");
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    private void loadSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Project p = mgr.findProject((String) model.getValueAt(row, 0));
        if (p == null) return;
        idField.setText(p.getId());
        nameField.setText(p.getName());
        descArea.setText(p.getDescription());
        startField.setText(Validator.format(p.getStartDate()));
        dueField.setText(Validator.format(p.getDueDate()));
        statusBox.setSelectedItem(p.getStatus());
        setMode(true);
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        descArea.setText("");
        startField.setText(Validator.format(LocalDate.now()));
        dueField.setText(Validator.format(LocalDate.now().plusDays(30)));
        statusBox.setSelectedItem(ProjectStatus.ACTIVE);
        setMode(false);
    }

    private void refresh() {
        String k = searchField.getText().trim().toLowerCase();
        model.setRowCount(0);
        for (Project p : mgr.getProjects()) {
            String hay = (p.getId() + " " + p.getName() + " " + p.getStatus().getLabel()).toLowerCase();
            if (!k.isEmpty() && !hay.contains(k)) continue;
            model.addRow(new Object[]{p.getId(), p.getName(), Validator.format(p.getStartDate()),
                    Validator.format(p.getDueDate()), p.getStatus().getLabel(),
                    mgr.tasksOfProject(p.getId()).size(), mgr.projectProgress(p) + "%"});
        }
    }
}
