import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/** Main working screen: create, assign, update, filter, sort and delete tasks. */
public class TaskPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final TeamMember UNASSIGNED = new TeamMember("", "Unassigned", "", "");
    private static final String ALL_PROJECTS = "All projects";
    private static final String ALL_STATUS = "All statuses";
    private static final String ALL_PRIORITY = "All priorities";
    private static final String ALL_PEOPLE = "Anyone";

    private final transient TaskManager mgr;
    private boolean updating = false; // true while code (not the user) changes the combo boxes

    // form
    private final JTextField idField = Theme.field();
    private final JTextField titleField = Theme.field("What needs to be done?");
    private final JTextField dueField = Theme.field("yyyy-MM-dd");
    private final JTextArea descArea = Theme.textArea(2);
    private final JComboBox<Object> projectBox = new JComboBox<>();
    private final JComboBox<Object> assigneeBox = new JComboBox<>();
    private final JComboBox<Priority> priorityBox = new JComboBox<>(Priority.values());
    private final JComboBox<TaskStatus> statusBox = new JComboBox<>();
    private final JSlider progressSlider = new JSlider(0, 100, 0);
    private final JLabel progressLabel = new JLabel("0%");
    private final JLabel banner = Theme.banner();
    private final JButton addBtn = Theme.button("Add Task", Theme.SUCCESS);
    private final JButton updateBtn = Theme.button("Save Changes", Theme.PRIMARY);
    private final JButton advanceBtn = Theme.button("Next Step >>", Theme.PURPLE);
    private final JButton doneBtn = Theme.button("Mark Done", Theme.TEAL);
    private final JButton deleteBtn = Theme.button("Delete", Theme.DANGER);
    private final JButton clearBtn = Theme.button("Clear / New", Theme.GRAY_BTN);

    // filters
    private final JTextField searchField = Theme.field("Search tasks...");
    private final JComboBox<Object> fProject = new JComboBox<>();
    private final JComboBox<Object> fStatus = new JComboBox<>();
    private final JComboBox<Object> fPriority = new JComboBox<>();
    private final JComboBox<Object> fAssignee = new JComboBox<>();
    private final JComboBox<String> sortBox = new JComboBox<>(TaskManager.SORT_OPTIONS);
    private final JCheckBox overdueOnly = new JCheckBox("Overdue only");
    private final JCheckBox hideDone = new JCheckBox("Hide completed");
    private final JCheckBox inProgressOnly = new JCheckBox("In Progress only");
    private final JLabel countLabel = Theme.muted(" ");

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Project", "Task", "Assignee", "Due", "Priority", "Status", "Progress"}, 0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = Theme.table(model);

    public TaskPanel(TaskManager mgr) {
        this.mgr = mgr;
        setLayout(new BorderLayout(16, 0));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(20, 22, 20, 22));

        JPanel left = new JPanel(new BorderLayout(0, 12));
        left.setOpaque(false);
        JPanel north = new JPanel(new BorderLayout(0, 12));
        north.setOpaque(false);
        north.add(Theme.header("Tasks", "Create tasks, assign them and move them through the workflow. Click a row to edit it."),
                BorderLayout.NORTH);
        north.add(buildFilters(), BorderLayout.CENTER);
        left.add(north, BorderLayout.NORTH);
        left.add(buildTable(), BorderLayout.CENTER);
        add(left, BorderLayout.CENTER);
        add(buildForm(), BorderLayout.EAST);

        mgr.addChangeListener(this::onDataChanged);
        reloadCombos();
        clearForm();
        refreshTable();
    }

    // ------------------------------------------------------------------ UI building
    private JPanel buildFilters() {
        JPanel card = Theme.card();
        card.setLayout(new GridLayout(3, 1, 0, 8));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER), BorderFactory.createEmptyBorder(10, 14, 10, 14)));

        Theme.styleCombo(fProject, 190);
        Theme.styleCombo(fStatus, 125);
        Theme.styleCombo(fPriority, 130);
        Theme.styleCombo(fAssignee, 150);
        Theme.styleCombo(sortBox, 105);
        searchField.setPreferredSize(new Dimension(190, 34));
        searchField.setToolTipText("Search by task ID, title, description, project or assignee");
        for (JCheckBox c : new JCheckBox[]{overdueOnly, hideDone, inProgressOnly}) {
            c.setFont(Theme.FONT);
            c.setOpaque(false);
        }

        fStatus.addItem(ALL_STATUS);
        for (TaskStatus s : TaskStatus.values()) fStatus.addItem(s);
        fPriority.addItem(ALL_PRIORITY);
        for (Priority p : Priority.values()) fPriority.addItem(p);

        JPanel r1 = flow();
        r1.add(searchField);
        r1.add(fProject); r1.add(fStatus);
        JPanel r2 = flow();
        r2.add(fPriority); r2.add(fAssignee);
        r2.add(Theme.label("Sort by:")); r2.add(sortBox);
        JPanel r3 = flow();
        r3.add(overdueOnly); r3.add(hideDone); r3.add(inProgressOnly);
        JButton reset = Theme.button("Reset Filters", Theme.GRAY_BTN);
        reset.setBorder(BorderFactory.createEmptyBorder(6, 12, 6, 12));
        reset.addActionListener(e -> resetFilters());
        r3.add(reset);
        r3.add(countLabel);

        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refreshTable(); }
            @Override
            public void removeUpdate(DocumentEvent e) { refreshTable(); }
            @Override
            public void changedUpdate(DocumentEvent e) { refreshTable(); }
        });
        java.awt.event.ActionListener al = e -> { if (!updating) refreshTable(); };
        fProject.addActionListener(al); fStatus.addActionListener(al); fPriority.addActionListener(al);
        fAssignee.addActionListener(al); sortBox.addActionListener(al);
        overdueOnly.addActionListener(al); hideDone.addActionListener(al); inProgressOnly.addActionListener(al);

        card.add(r1); card.add(r2); card.add(r3);
        return card;
    }

    private JPanel flow() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        p.setOpaque(false);
        return p;
    }

    private JPanel buildTable() {
        JPanel card = new JPanel(new BorderLayout());
        card.setOpaque(false);
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadSelected(); });
        int[] w = {66, 96, 150, 96, 88, 72, 96, 90};
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        table.setRowHeight(58);
        for (int column : new int[]{1, 2, 3})
            table.getColumnModel().getColumn(column).setCellRenderer(new Theme.WrappedTextRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new DueRenderer());
        table.getColumnModel().getColumn(5).setCellRenderer(new Theme.PillRenderer(Theme::badgeColor));
        table.getColumnModel().getColumn(6).setCellRenderer(new Theme.PillRenderer(Theme::badgeColor));
        table.getColumnModel().getColumn(7).setCellRenderer(new Theme.PercentBar());
        card.add(Theme.scroll(table, 0), BorderLayout.CENTER);
        return card;
    }

    private JScrollPane buildForm() {
        JPanel card = Theme.scrollableCard();
        card.setLayout(new GridBagLayout());
        idField.setEditable(false);
        idField.setBackground(Theme.BG);
        idField.setForeground(Theme.TEXT);
        Theme.styleCombo(projectBox, 100);
        Theme.styleCombo(assigneeBox, 100);
        Theme.styleCombo(priorityBox, 100);
        Theme.styleCombo(statusBox, 100);
        progressSlider.setOpaque(false);
        progressSlider.setMajorTickSpacing(25);
        progressSlider.setPaintTicks(true);
        progressSlider.addChangeListener(e -> progressLabel.setText(progressSlider.getValue() + "%"));
        progressLabel.setFont(Theme.BOLD);
        progressLabel.setPreferredSize(new Dimension(44, 20));
        statusBox.addActionListener(e -> onStatusChosen());

        Theme.addWide(card, Theme.section("Task Details"), 0);
        Theme.addWide(card, banner, 10);
        Theme.addField(card, "Project *", projectBox);
        Theme.addField(card, "Task title *", titleField);
        Theme.addField(card, "Description (optional)", Theme.scroll(descArea, 56));
        Theme.addPair(card, "Assign to", assigneeBox, "Priority", priorityBox);
        Theme.addPair(card, "Due date *", dueField, "Status", statusBox);
        JPanel prog = new JPanel(new BorderLayout(8, 0));
        prog.setOpaque(false);
        prog.add(progressSlider, BorderLayout.CENTER);
        prog.add(progressLabel, BorderLayout.EAST);
        Theme.addField(card, "Progress", prog);

        JPanel btns = new JPanel(new GridLayout(3, 2, 8, 8));
        btns.setOpaque(false);
        addBtn.addActionListener(e -> onAdd());
        updateBtn.addActionListener(e -> onUpdate());
        advanceBtn.addActionListener(e -> onAdvance());
        doneBtn.addActionListener(e -> onMarkDone());
        deleteBtn.addActionListener(e -> onDelete());
        clearBtn.addActionListener(e -> { table.clearSelection(); clearForm(); });
        advanceBtn.setToolTipText("Moves the selected task to the next workflow status");
        btns.add(addBtn); btns.add(updateBtn); btns.add(advanceBtn); btns.add(doneBtn); btns.add(deleteBtn); btns.add(clearBtn);
        Theme.addWide(card, btns, 14);
        Theme.addFiller(card);

        JScrollPane sp = new JScrollPane(card);
        sp.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sp.setBorder(null);
        sp.getVerticalScrollBar().setUnitIncrement(16);
        sp.setPreferredSize(new Dimension(350, 100));
        return sp;
    }

    /** New mode: only "Add" works. Editing mode: everything except "Add" works. */
    private void setMode(boolean editing) {
        addBtn.setEnabled(!editing);
        updateBtn.setEnabled(editing);
        advanceBtn.setEnabled(editing);
        doneBtn.setEnabled(editing);
        deleteBtn.setEnabled(editing);
        Theme.setBanner(banner, editing, editing
                ? "EDITING " + idField.getText() + ". Change details and Save, or use Next Step / Mark Done."
                : "NEW TASK. Fill in the form and click Add Task.");
    }

    // ------------------------------------------------------------------ button handlers
    private void onAdd() {
        try {
            Task t = mgr.addTask(idOf(projectBox.getSelectedItem()), titleField.getText(), descArea.getText(),
                    idOf(assigneeBox.getSelectedItem()), dueField.getText(), (Priority) priorityBox.getSelectedItem());
            clearForm();
            Theme.success(this, "Task " + t.getId() + " was added to " + mgr.getProjectName(t.getProjectId()) + ".");
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    private void onUpdate() {
        try {
            String id = idField.getText();
            mgr.updateTask(id, titleField.getText(), descArea.getText(), idOf(assigneeBox.getSelectedItem()),
                    dueField.getText(), (Priority) priorityBox.getSelectedItem(),
                    (TaskStatus) statusBox.getSelectedItem(), progressSlider.getValue());
            reselect(id);
            Theme.success(this, "Task " + id + " was updated.");
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    private void onAdvance() {
        try {
            String id = idField.getText();
            TaskStatus s = mgr.advanceStatus(id);
            reselect(id);
            Theme.success(this, "Task " + id + " moved to \"" + s.getLabel() + "\".");
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    private void onMarkDone() {
        try {
            String id = idField.getText();
            mgr.changeStatus(id, TaskStatus.DONE);
            reselect(id);
            Theme.success(this, "Task " + id + " is now Done.");
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    private void onDelete() {
        try {
            String id = idField.getText();
            if (id.isEmpty()) throw new ValidationException("Please select a task from the table first.");
            if (!Theme.confirm(this, "Delete task " + id + " (" + titleField.getText() + ")?")) return;
            mgr.deleteTask(id);
            clearForm();
            Theme.success(this, "Task " + id + " was deleted.");
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    /** When the user picks a status, keep the progress slider consistent with it. */
    private void onStatusChosen() {
        if (updating) return;
        TaskStatus s = (TaskStatus) statusBox.getSelectedItem();
        if (s == null) return;
        if (s == TaskStatus.DONE) progressSlider.setValue(100);
        else if (s == TaskStatus.TO_DO) progressSlider.setValue(0);
        else if (progressSlider.getValue() >= 100) progressSlider.setValue(90);
    }

    // ------------------------------------------------------------------ form helpers
    private void loadSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        Task t = mgr.findTask((String) model.getValueAt(row, 0));
        if (t == null) return;
        updating = true;
        try {
            idField.setText(t.getId());
            selectById(projectBox, t.getProjectId());
            projectBox.setEnabled(false); // a task stays in its project
            titleField.setText(t.getTitle());
            descArea.setText(t.getDescription());
            selectById(assigneeBox, t.getAssigneeId());
            dueField.setText(Validator.format(t.getDueDate()));
            priorityBox.setSelectedItem(t.getPriority());
            loadStatusOptions(t);
            statusBox.setSelectedItem(t.getStatus());
            progressSlider.setValue(t.getProgress());
            setMode(true);
        } finally {
            updating = false;
        }
    }

    private void clearForm() {
        updating = true;
        try {
            idField.setText("");
            projectBox.setEnabled(true);
            if (projectBox.getItemCount() > 0) projectBox.setSelectedIndex(0);
            assigneeBox.setSelectedItem(UNASSIGNED);
            titleField.setText("");
            descArea.setText("");
            dueField.setText(Validator.format(LocalDate.now().plusDays(7)));
            priorityBox.setSelectedItem(Priority.MEDIUM);
            loadStatusOptions(null);
            progressSlider.setValue(0);
            setMode(false);
        } finally {
            updating = false;
        }
    }

    /** Only the current status and the statuses allowed by the workflow are offered. */
    private void loadStatusOptions(Task t) {
        statusBox.removeAllItems();
        if (t == null) {
            statusBox.addItem(TaskStatus.TO_DO);
        } else {
            statusBox.addItem(t.getStatus());
            for (TaskStatus s : t.getStatus().allowedNext()) statusBox.addItem(s);
        }
    }

    private void reselect(String id) {
        for (int i = 0; i < model.getRowCount(); i++) {
            if (id.equals(model.getValueAt(i, 0))) {
                table.setRowSelectionInterval(i, i);
                table.scrollRectToVisible(table.getCellRect(i, 0, true));
                return;
            }
        }
        clearForm(); // the task is hidden by the current filters
    }

    private String idOf(Object o) {
        if (o instanceof Project) return ((Project) o).getId();
        if (o instanceof TeamMember) return ((TeamMember) o).getId();
        return null;
    }

    private void selectById(JComboBox<Object> box, String id) {
        for (int i = 0; i < box.getItemCount(); i++) {
            if (id != null && id.equals(idOf(box.getItemAt(i)))) {
                box.setSelectedIndex(i);
                return;
            }
        }
    }

    private void rebuild(JComboBox<Object> box, List<?> items, Object first) {
        String oldId = idOf(box.getSelectedItem());
        box.removeAllItems();
        if (first != null) box.addItem(first);
        for (Object o : items) box.addItem(o);
        if (oldId != null) selectById(box, oldId);
        if (box.getSelectedIndex() < 0 && box.getItemCount() > 0) box.setSelectedIndex(0);
    }

    private void reloadCombos() {
        updating = true;
        try {
            rebuild(projectBox, mgr.getProjects(), null);
            List<Object> people = new ArrayList<>();
            people.add(UNASSIGNED);
            people.addAll(mgr.getMembers());
            rebuild(assigneeBox, mgr.getMembers(), UNASSIGNED);
            rebuild(fProject, mgr.getProjects(), ALL_PROJECTS);
            rebuild(fAssignee, people, ALL_PEOPLE);
        } finally {
            updating = false;
        }
    }

    private void onDataChanged() {
        reloadCombos();
        refreshTable();
    }

    private void resetFilters() {
        updating = true;
        searchField.setText("");
        fProject.setSelectedIndex(0);
        fStatus.setSelectedIndex(0);
        fPriority.setSelectedIndex(0);
        fAssignee.setSelectedIndex(0);
        sortBox.setSelectedIndex(0);
        overdueOnly.setSelected(false);
        hideDone.setSelected(false);
        inProgressOnly.setSelected(false);
        updating = false;
        refreshTable();
    }

    private void refreshTable() {
        Object p = fProject.getSelectedItem(), s = fStatus.getSelectedItem(),
                pr = fPriority.getSelectedItem(), a = fAssignee.getSelectedItem();
        TaskStatus statusFilter = inProgressOnly.isSelected()
                ? TaskStatus.IN_PROGRESS
                : (s instanceof TaskStatus ? (TaskStatus) s : null);
        List<Task> list = mgr.searchTasks(searchField.getText(),
                p instanceof Project ? ((Project) p).getId() : null,
                statusFilter,
                pr instanceof Priority ? (Priority) pr : null,
                a instanceof TeamMember ? ((TeamMember) a).getId() : null,
                overdueOnly.isSelected(), hideDone.isSelected(), (String) sortBox.getSelectedItem());
        model.setRowCount(0);
        for (Task t : list) {
            model.addRow(new Object[]{t.getId(), mgr.getProjectName(t.getProjectId()), t.getTitle(),
                    mgr.getMemberName(t.getAssigneeId()), Validator.format(t.getDueDate()),
                    t.getPriority().getLabel(), t.getStatus().getLabel(), t.getProgress()});
        }
        countLabel.setText("Showing " + list.size() + " of " + mgr.getTasks().size() + " tasks");
    }

    // ------------------------------------------------------------------ renderers
    /** Shows the due date in bold red when the task is overdue. */
    private class DueRenderer extends Theme.ZebraRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, foc, r, c);
            Task task = mgr.findTask((String) model.getValueAt(r, 0));
            if (task != null && task.isOverdue()) {
                l.setForeground(Theme.DANGER);
            }
            return l;
        }
    }
}
