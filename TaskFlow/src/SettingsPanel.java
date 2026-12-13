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
    private final JLabel sidebarWidthValue = Theme.muted("");
    private final JSlider sidebarWidthSlider = new JSlider(MainFrame.MIN_SIDEBAR_WIDTH,
            MainFrame.MAX_SIDEBAR_WIDTH, MainFrame.DEFAULT_SIDEBAR_WIDTH);
    private final java.util.List<JToggleButton> themeButtons = new java.util.ArrayList<>();
    private final JTextField roleField = Theme.field("e.g. Product Designer");
    private final JButton addRoleButton = Theme.button("Add Role", Theme.SUCCESS);
    private final JButton updateRoleButton = Theme.button("Save Changes", Theme.PRIMARY);
    private final JButton deleteRoleButton = Theme.button("Delete Role", Theme.DANGER);
    private final JButton clearRoleButton = Theme.button("Clear", Theme.GRAY_BTN);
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

        manager.addChangeListener(this::refreshAccessMatrix);
        setRoleMode(false);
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

        sidebarWidthSlider.setValue(frame.getSidebarWidth());
        sidebarWidthSlider.setMajorTickSpacing(45);
        sidebarWidthSlider.setMinorTickSpacing(15);
        sidebarWidthSlider.setPaintTicks(true);
        sidebarWidthSlider.setToolTipText("Adjust the sidebar width. You can also drag its divider.");
        sidebarWidthValue.setPreferredSize(new Dimension(48, 20));
        sidebarWidthValue.setText(sidebarWidthSlider.getValue() + " px");
        frame.setSidebarWidthListener(width -> {
            if (sidebarWidthSlider.getValue() != width) sidebarWidthSlider.setValue(width);
            sidebarWidthValue.setText(width + " px");
        });
        sidebarWidthSlider.addChangeListener(e -> {
            int width = sidebarWidthSlider.getValue();
            sidebarWidthValue.setText(width + " px");
            frame.setSidebarWidth(width);
        });

        JPanel widthControl = new JPanel(new BorderLayout(8, 0));
        widthControl.setOpaque(false);
        widthControl.add(Theme.label("Sidebar width"), BorderLayout.NORTH);
        JPanel sliderRow = new JPanel(new BorderLayout(8, 0));
        sliderRow.setOpaque(false);
        sliderRow.add(sidebarWidthSlider, BorderLayout.CENTER);
        sliderRow.add(sidebarWidthValue, BorderLayout.EAST);
        widthControl.add(sliderRow, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new BorderLayout(16, 0));
        bottom.setOpaque(false);
        bottom.add(current, BorderLayout.WEST);
        bottom.add(widthControl, BorderLayout.EAST);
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

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        buttons.setOpaque(false);
        addRoleButton.addActionListener(e -> onAddRole());
        updateRoleButton.addActionListener(e -> onUpdateRole());
        deleteRoleButton.addActionListener(e -> onDeleteRole());
        clearRoleButton.addActionListener(e -> {
            accessTable.clearSelection();
            roleField.setText("");
            setRoleMode(false);
        });
        buttons.add(addRoleButton);
        buttons.add(updateRoleButton);
        buttons.add(deleteRoleButton);
        buttons.add(clearRoleButton);

        JPanel roleTools = new JPanel(new BorderLayout(0, 8));
        roleTools.setOpaque(false);
        JPanel roleFieldPanel = new JPanel(new BorderLayout(0, 6));
        roleFieldPanel.setOpaque(false);
        roleFieldPanel.add(Theme.label("Role name"), BorderLayout.NORTH);
        roleFieldPanel.add(roleField, BorderLayout.CENTER);
        roleTools.add(roleFieldPanel, BorderLayout.CENTER);
        roleTools.add(buttons, BorderLayout.SOUTH);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(Theme.section("Side Menu Access"), BorderLayout.NORTH);
        Theme.styleTable(accessTable);
        accessTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        accessTable.setRowHeight(38);
        accessTable.getColumnModel().getColumn(0).setPreferredWidth(170);
        for (int i = 1; i < accessTable.getColumnCount(); i++)
            accessTable.getColumnModel().getColumn(i).setPreferredWidth(125);
        accessTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) loadSelectedRole();
        });
        accessModel.addTableModelListener(this::onAccessChanged);
        card.add(Theme.scroll(accessTable, 0), BorderLayout.CENTER);
        card.add(roleTools, BorderLayout.SOUTH);
        panel.add(card, BorderLayout.CENTER);
        return panel;
    }

    private static String[] accessColumns() {
        String[] columns = new String[TaskManager.ACCESS_FEATURES.length + 1];
        columns[0] = "Role";
        System.arraycopy(TaskManager.ACCESS_FEATURES, 0, columns, 1, TaskManager.ACCESS_FEATURES.length);
        return columns;
    }

    private void refreshAccessMatrix() {
        String selected = roleField.getText();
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
        int selectedRow = -1;
        for (int row = 0; row < accessModel.getRowCount(); row++) {
            if (selected.equals(accessModel.getValueAt(row, 0))) {
                selectedRow = row;
                break;
            }
        }
        if (selectedRow >= 0) {
            accessTable.setRowSelectionInterval(selectedRow, selectedRow);
            setRoleMode(true);
        } else {
            accessTable.clearSelection();
            setRoleMode(false);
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
        int row = accessTable.getSelectedRow();
        if (row < 0) return;
        roleField.setText((String) accessModel.getValueAt(row, 0));
        setRoleMode(true);
    }

    private void onAddRole() {
        try {
            manager.addRole(roleField.getText());
            accessTable.clearSelection();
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
            int row = accessTable.getSelectedRow();
            if (row < 0) throw new ValidationException("Please select a role from the table first.");
            String oldName = (String) accessModel.getValueAt(row, 0);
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
            int row = accessTable.getSelectedRow();
            if (row < 0) throw new ValidationException("Please select a role from the table first.");
            String name = (String) accessModel.getValueAt(row, 0);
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
