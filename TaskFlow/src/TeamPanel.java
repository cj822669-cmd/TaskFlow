import java.awt.*;
import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;

/** Screen for managing team members. */
public class TeamPanel extends JPanel {
    private static final long serialVersionUID = 1L;

    private final transient TaskManager mgr;
    private final JTextField idField = Theme.field();
    private final JTextField nameField = Theme.field("e.g. Maria Santos");
    private final JTextField emailField = Theme.field("name@example.com");
    private final JComboBox<String> roleBox = new JComboBox<>();
    private final JTextField searchField = Theme.field("Search by name, role or email...");
    private final JLabel banner = Theme.banner();
    private final JButton addBtn = Theme.button("Add Member", Theme.SUCCESS);
    private final JButton updateBtn = Theme.button("Save Changes", Theme.PRIMARY);
    private final JButton deleteBtn = Theme.button("Delete", Theme.DANGER);
    private final JButton clearBtn = Theme.button("Clear / New", Theme.GRAY_BTN);
    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Name", "Role", "Email", "Assigned", "Open"}, 0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = Theme.table(model);

    public TeamPanel(TaskManager mgr) {
        this.mgr = mgr;
        setLayout(new BorderLayout(18, 18));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));
        add(Theme.header("Team Members", "People who can be assigned to tasks. Click a row to edit."), BorderLayout.NORTH);
        add(buildTable(), BorderLayout.CENTER);
        add(buildForm(), BorderLayout.EAST);
        mgr.addChangeListener(() -> {
            reloadRoles();
            refresh();
        });
        reloadRoles();
        clearForm();
        refresh();
    }

    private JPanel buildTable() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));
        searchField.setPreferredSize(new Dimension(300, 36));
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override
            public void insertUpdate(DocumentEvent e) { refresh(); }
            @Override
            public void removeUpdate(DocumentEvent e) { refresh(); }
            @Override
            public void changedUpdate(DocumentEvent e) { refresh(); }
        });
        Theme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.getSelectionModel().addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) loadSelected(); });
        int[] w = {70, 150, 130, 220, 80, 60};
        for (int i = 0; i < w.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(w[i]);
        table.setRowHeight(58);
        for (int column : new int[]{1, 2, 3})
            table.getColumnModel().getColumn(column).setCellRenderer(new Theme.WrappedTextRenderer());
        card.add(searchField, BorderLayout.NORTH);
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
        Theme.styleCombo(roleBox, 100);
        roleBox.setEditable(true);

        Theme.addWide(card, Theme.section("Member Details"), 0);
        Theme.addWide(card, banner, 10);
        Theme.addField(card, "Member ID (automatic)", idField);
        Theme.addField(card, "Full name *", nameField);
        Theme.addField(card, "Role * (choose or enter one)", roleBox);
        Theme.addField(card, "Email *", emailField);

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
                : "NEW MEMBER. Fill in the form and click Add Member.");
    }

    private void onAdd() {
        try {
            TeamMember m = mgr.addMember(nameField.getText(), selectedRole(), emailField.getText());
            clearForm();
            Theme.success(this, m.getName() + " was added as " + m.getId() + ".");
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    private void onUpdate() {
        try {
            mgr.updateMember(idField.getText(), nameField.getText(), selectedRole(), emailField.getText());
            Theme.success(this, "Member " + idField.getText() + " was updated.");
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    private void onDelete() {
        try {
            if (idField.getText().isEmpty()) throw new ValidationException("Please select a team member from the table first.");
            if (!Theme.confirm(this, "Delete team member " + nameField.getText() + "?")) return;
            mgr.deleteMember(idField.getText());
            clearForm();
            Theme.success(this, "The team member was deleted.");
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    private void loadSelected() {
        int row = table.getSelectedRow();
        if (row < 0) return;
        TeamMember m = mgr.findMember((String) model.getValueAt(row, 0));
        if (m == null) return;
        idField.setText(m.getId());
        nameField.setText(m.getName());
        emailField.setText(m.getEmail());
        roleBox.setSelectedItem(m.getRole());
        setMode(true);
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        if (roleBox.getItemCount() > 0) roleBox.setSelectedIndex(0);
        setMode(false);
    }

    private String selectedRole() {
        Object value = roleBox.isEditable() ? roleBox.getEditor().getItem() : roleBox.getSelectedItem();
        return value == null ? "" : value.toString();
    }

    private void reloadRoles() {
        String selected = selectedRole();
        boolean selectedWasManaged = false;
        for (int i = 0; i < roleBox.getItemCount(); i++) {
            if (roleBox.getItemAt(i).equals(selected)) selectedWasManaged = true;
        }
        if (!idField.getText().isEmpty()) {
            TeamMember member = mgr.findMember(idField.getText());
            if (member != null) {
                selected = member.getRole();
                selectedWasManaged = true;
            }
        }
        roleBox.removeAllItems();
        for (String role : mgr.getRoles()) roleBox.addItem(role);
        boolean selectedStillManaged = false;
        for (int i = 0; i < roleBox.getItemCount(); i++) {
            if (roleBox.getItemAt(i).equals(selected)) selectedStillManaged = true;
        }
        if (selected != null && !selected.trim().isEmpty() && (!selectedWasManaged || selectedStillManaged)) {
            roleBox.setSelectedItem(selected);
        } else if (roleBox.getItemCount() > 0) {
            roleBox.setSelectedIndex(0);
        }
    }

    private void refresh() {
        String k = searchField.getText().trim().toLowerCase();
        model.setRowCount(0);
        for (TeamMember m : mgr.getMembers()) {
            String hay = (m.getId() + " " + m.getName() + " " + m.getRole() + " " + m.getEmail()).toLowerCase();
            if (!k.isEmpty() && !hay.contains(k)) continue;
            int open = 0;
            for (Task t : mgr.tasksOfMember(m.getId())) if (t.getStatus() != TaskStatus.DONE) open++;
            model.addRow(new Object[]{m.getId(), m.getName(), m.getRole(), m.getEmail(),
                    mgr.tasksOfMember(m.getId()).size(), open});
        }
    }
}
