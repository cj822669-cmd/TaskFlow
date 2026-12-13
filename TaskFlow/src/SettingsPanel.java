import javax.swing.*;
import java.awt.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.event.TableModelEvent;

/** Appearance and team-role settings. */
public class SettingsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final MainFrame frame;
    private final TaskManager manager;
    private final JLabel current = Theme.muted(" ");
    private final java.util.List<JToggleButton> themeButtons = new java.util.ArrayList<>();
    private final JTextField roleField = Theme.field("e.g. Product Designer");
    private final JButton addRoleButton = Theme.button("Add Role", Theme.SUCCESS);
    private final JButton updateRoleButton = Theme.button("Save Changes", Theme.PRIMARY);
    private final JButton deleteRoleButton = Theme.button("Delete Role", Theme.DANGER);
    private final JButton clearRoleButton = Theme.button("Clear", Theme.GRAY_BTN);
    private final DefaultTableModel roleModel = new DefaultTableModel(new String[]{"Role"}, 0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable roleTable = Theme.table(roleModel);
    private final DefaultTableModel accessModel = new DefaultTableModel(accessColumns(), 0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int row, int column) { return column > 0; }
        @Override public Class<?> getColumnClass(int column) {
            return column == 0 ? String.class : Boolean.class;
        }
    };
    private final JTable accessTable = Theme.table(accessModel);
    private boolean refreshingAccess;

    public SettingsPanel(MainFrame frame, TaskManager manager) {
        this.frame = frame;
        this.manager = manager;
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(Theme.header("Settings", "Manage the TaskFlow appearance and team roles."), BorderLayout.NORTH);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Appearance", buildThemePanel());
        tabs.addTab("Team Roles", buildRolePanel());
        add(tabs, BorderLayout.CENTER);

        manager.addChangeListener(() -> {
            refreshRoles();
            refreshAccessMatrix();
        });
        setRoleMode(false);
        refreshRoles();
        refreshAccessMatrix();
    }

    private JPanel buildThemePanel() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 16));
        card.add(Theme.section("Theme"), BorderLayout.NORTH);
        JPanel themes = new JPanel(new GridLayout(2, 2, 14, 14));
        themes.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        addTheme(themes, group, Theme.Palette.LIGHT,
                new Color(37, 99, 235), new Color(241, 245, 249), new Color(15, 23, 42));
        addTheme(themes, group, Theme.Palette.DARK,
                new Color(96, 165, 250), new Color(30, 41, 59), new Color(51, 65, 85));
        addTheme(themes, group, Theme.Palette.OCEAN,
                new Color(14, 165, 233), new Color(240, 249, 255), new Color(12, 74, 110));
        addTheme(themes, group, Theme.Palette.FOREST,
                new Color(22, 163, 74), new Color(240, 253, 244), new Color(20, 83, 45));
        card.add(themes, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(current, BorderLayout.WEST);
        card.add(bottom, BorderLayout.SOUTH);
        updateCurrent();
        return card;
    }

    private void addTheme(JPanel themes, ButtonGroup group, Theme.Palette palette,
                          Color accent, Color background, Color sidebar) {
        JToggleButton button = Theme.toggle(palette.getLabel());
        button.setPreferredSize(new Dimension(220, 90));
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setIcon(previewIcon(accent, background, sidebar));
        button.setSelected(Theme.getPalette() == palette);
        button.addActionListener(e -> {
            frame.applyTheme(palette);
            updateCurrent();
            for (JToggleButton b : themeButtons) b.repaint();
        });
        themeButtons.add(button);
        group.add(button);
        themes.add(button);
    }

    private JPanel buildRolePanel() {
        JPanel panel = new JPanel(new BorderLayout(0, 14));
        panel.setOpaque(false);

        JPanel roleCard = Theme.card();
        roleCard.setLayout(new BorderLayout(0, 12));
        roleCard.add(Theme.section("Available Roles"), BorderLayout.NORTH);
        Theme.styleTable(roleTable);
        roleTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        roleTable.getColumnModel().getColumn(0).setPreferredWidth(260);
        roleTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedRole();
        });
        roleCard.add(Theme.scroll(roleTable, 0), BorderLayout.CENTER);

        JPanel form = new JPanel(new BorderLayout(0, 8));
        form.setOpaque(false);
        form.add(Theme.label("Role name"), BorderLayout.NORTH);
        form.add(roleField, BorderLayout.CENTER);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        addRoleButton.addActionListener(e -> onAddRole());
        updateRoleButton.addActionListener(e -> onUpdateRole());
        deleteRoleButton.addActionListener(e -> onDeleteRole());
        clearRoleButton.addActionListener(e -> {
            roleTable.clearSelection();
            roleField.setText("");
            setRoleMode(false);
        });
        buttons.add(addRoleButton);
        buttons.add(updateRoleButton);
        buttons.add(deleteRoleButton);
        buttons.add(clearRoleButton);

        JPanel footer = new JPanel(new BorderLayout(0, 12));
        footer.setOpaque(false);
        footer.add(form, BorderLayout.NORTH);
        footer.add(buttons, BorderLayout.SOUTH);
        roleCard.add(footer, BorderLayout.SOUTH);

        JPanel accessCard = Theme.card();
        accessCard.setLayout(new BorderLayout(0, 12));
        accessCard.add(Theme.section("Side Menu Access"), BorderLayout.NORTH);
        Theme.styleTable(accessTable);
        accessTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        accessTable.setRowHeight(34);
        accessTable.getColumnModel().getColumn(0).setPreferredWidth(170);
        for (int i = 1; i < accessTable.getColumnCount(); i++)
            accessTable.getColumnModel().getColumn(i).setPreferredWidth(125);
        accessModel.addTableModelListener(this::onAccessChanged);
        accessCard.add(Theme.scroll(accessTable, 0), BorderLayout.CENTER);

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, roleCard, accessCard);
        split.setResizeWeight(0.42);
        split.setBorder(null);
        panel.add(split, BorderLayout.CENTER);
        return panel;
    }

    private static String[] accessColumns() {
        String[] columns = new String[TaskManager.ACCESS_FEATURES.length + 1];
        columns[0] = "Role";
        System.arraycopy(TaskManager.ACCESS_FEATURES, 0, columns, 1, TaskManager.ACCESS_FEATURES.length);
        return columns;
    }

    private void refreshAccessMatrix() {
        refreshingAccess = true;
        try {
            accessModel.setRowCount(0);
            for (String role : manager.getRoles()) {
                Object[] row = new Object[TaskManager.ACCESS_FEATURES.length + 1];
                row[0] = role;
                for (int i = 0; i < TaskManager.ACCESS_FEATURES.length; i++) {
                    row[i + 1] = manager.hasRoleAccess(role, TaskManager.ACCESS_FEATURES[i]);
                }
                accessModel.addRow(row);
            }
        } finally {
            refreshingAccess = false;
        }
    }

    private void onAccessChanged(TableModelEvent event) {
        if (refreshingAccess || event.getType() != TableModelEvent.UPDATE
                || event.getColumn() < 1 || event.getFirstRow() < 0) return;
        int row = event.getFirstRow();
        int column = event.getColumn();
        if (row >= accessModel.getRowCount() || column >= accessModel.getColumnCount()) return;
        String role = (String) accessModel.getValueAt(row, 0);
        String feature = TaskManager.ACCESS_FEATURES[column - 1];
        boolean allowed = Boolean.TRUE.equals(accessModel.getValueAt(row, column));
        try {
            manager.setRoleAccess(role, feature, allowed);
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
            refreshAccessMatrix();
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
            refreshAccessMatrix();
        }
    }

    private void setRoleMode(boolean editing) {
        addRoleButton.setEnabled(!editing);
        updateRoleButton.setEnabled(editing);
        deleteRoleButton.setEnabled(editing);
    }

    private void loadSelectedRole() {
        int row = roleTable.getSelectedRow();
        if (row < 0) return;
        roleField.setText((String) roleModel.getValueAt(row, 0));
        setRoleMode(true);
    }

    private void refreshRoles() {
        String selected = roleField.getText();
        roleModel.setRowCount(0);
        for (String role : manager.getRoles()) roleModel.addRow(new Object[]{role});

        boolean found = false;
        for (int i = 0; i < roleModel.getRowCount(); i++) {
            if (selected.equals(roleModel.getValueAt(i, 0))) {
                roleTable.setRowSelectionInterval(i, i);
                found = true;
                break;
            }
        }
        if (!found) {
            roleTable.clearSelection();
            if (!selected.isEmpty()) roleField.setText("");
            setRoleMode(false);
        }
    }

    private void onAddRole() {
        try {
            manager.addRole(roleField.getText());
            roleTable.clearSelection();
            roleField.setText("");
            setRoleMode(false);
            Theme.success(this, "The role was added.");
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    private void onUpdateRole() {
        try {
            int row = roleTable.getSelectedRow();
            if (row < 0) throw new ValidationException("Please select a role from the table first.");
            String oldName = (String) roleModel.getValueAt(row, 0);
            manager.updateRole(oldName, roleField.getText());
            Theme.success(this, "The role was updated.");
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    private void onDeleteRole() {
        try {
            int row = roleTable.getSelectedRow();
            if (row < 0) throw new ValidationException("Please select a role from the table first.");
            String name = (String) roleModel.getValueAt(row, 0);
            if (!Theme.confirm(this, "Delete the role \"" + name + "\"?")) return;
            manager.deleteRole(name);
            roleField.setText("");
            setRoleMode(false);
            Theme.success(this, "The role was deleted.");
        } catch (ValidationException ex) {
            Theme.warn(this, ex.getMessage());
        } catch (RuntimeException ex) {
            Theme.error(this, "Unexpected error: " + ex.getMessage());
        }
    }

    private Icon previewIcon(Color accent, Color background, Color sidebar) {
        return new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(sidebar);
                g2.fillRoundRect(x, y + 10, 18, 70, 8, 8);
                g2.setColor(background);
                g2.fillRoundRect(x + 22, y + 10, 130, 70, 8, 8);
                g2.setColor(accent);
                g2.fillRoundRect(x + 35, y + 25, 75, 10, 5, 5);
                g2.fillRoundRect(x + 35, y + 48, 48, 8, 4, 4);
            }
            @Override public int getIconWidth() { return 155; }
            @Override public int getIconHeight() { return 90; }
        };
    }

    private void updateCurrent() {
        current.setText("Current theme: " + Theme.getPalette().getLabel());
    }
}
