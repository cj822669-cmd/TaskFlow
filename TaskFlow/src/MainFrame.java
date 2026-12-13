import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Main window: left navigation menu + a CardLayout that switches between the screens. */
public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private final CardLayout cards = new CardLayout();
    private final JPanel content = new JPanel(cards);
    private final transient List<NavButton> navButtons = new ArrayList<>();
    private final TaskManager manager;
    private final JComboBox<TeamMember> activeMemberBox = new JComboBox<>();
    private JPanel sidebar;
    private boolean refreshingMembers;
    private String currentScreen;

    public MainFrame(TaskManager mgr) {
        super("TaskFlow - Project and Task Management System");
        this.manager = mgr;
        Theme.applyPalette(Theme.getPalette());
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1100, 680));
        setSize(1366, 800);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        sidebar = buildSidebar();
        content.setBackground(Theme.BG);
        content.add(new DashboardPanel(mgr, this::showScreen), "Dashboard");
        content.add(new ProjectPanel(mgr), "Projects");
        content.add(new TeamPanel(mgr), "Team");
        content.add(new TaskPanel(mgr), "Tasks");
        content.add(new ReportPanel(mgr), "Reports");
        content.add(new SettingsPanel(this, mgr), "Settings");
        content.add(buildNoAccessPanel(), "NoAccess");

        add(sidebar, BorderLayout.WEST);
        add(content, BorderLayout.CENTER);
        mgr.addChangeListener(this::refreshSessionMembers);
        refreshSessionMembers();
        showScreen("Dashboard");
    }

    private JPanel buildSidebar() {
        JPanel side = new JPanel();
        side.setBackground(Theme.SIDEBAR);
        side.setPreferredSize(new Dimension(190, 100));
        side.setLayout(new BoxLayout(side, BoxLayout.Y_AXIS));
        side.setBorder(BorderFactory.createEmptyBorder(26, 12, 18, 12));

        JLabel logo = new JLabel("TaskFlow");
        logo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        JLabel sub = new JLabel("Project & Task Manager");
        sub.setFont(Theme.FONT);
        sub.setForeground(new Color(148, 163, 184));
        sub.setAlignmentX(LEFT_ALIGNMENT);
        side.add(logo);
        side.add(sub);
        side.add(Box.createVerticalStrut(30));

        String[][] items = {{"Dashboard", "Dashboard"}, {"Projects", "Projects"}, {"Team Members", "Team"},
                {"Tasks", "Tasks"}, {"Reports", "Reports"}, {"Settings", "Settings"}};
        for (String[] it : items) {
            NavButton b = new NavButton(it[0], it[1]);
            b.addActionListener(e -> showScreen(b.key));
            navButtons.add(b);
            side.add(b);
            side.add(Box.createVerticalStrut(6));
        }

        JLabel sessionLabel = new JLabel("SESSION MEMBER");
        sessionLabel.setFont(Theme.SMALL_BOLD);
        sessionLabel.setForeground(new Color(148, 163, 184));
        sessionLabel.setAlignmentX(LEFT_ALIGNMENT);
        Theme.styleCombo(activeMemberBox, 166);
        activeMemberBox.setMaximumSize(new Dimension(Integer.MAX_VALUE, 34));
        activeMemberBox.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean selected, boolean focus) {
                JLabel label = (JLabel) super.getListCellRendererComponent(list, value, index, selected, focus);
                if (value instanceof TeamMember) label.setText(((TeamMember) value).getName());
                return label;
            }
        });
        activeMemberBox.addActionListener(e -> {
            if (!refreshingMembers) applyMemberAccess();
        });
        side.add(Box.createVerticalStrut(12));
        side.add(sessionLabel);
        side.add(Box.createVerticalStrut(6));
        side.add(activeMemberBox);
        side.add(Box.createVerticalStrut(14));

        side.add(Box.createVerticalGlue());
        JLabel date = new JLabel(LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy")));
        date.setFont(Theme.FONT);
        date.setForeground(new Color(148, 163, 184));
        date.setAlignmentX(LEFT_ALIGNMENT);
        side.add(date);
        side.add(Box.createVerticalStrut(12));
        JButton exit = Theme.button("Exit", new Color(71, 85, 105));
        exit.setAlignmentX(LEFT_ALIGNMENT);
        exit.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        exit.addActionListener(e -> {
            if (Theme.confirm(this, "Exit TaskFlow? All your data is already saved.")) System.exit(0);
        });
        side.add(exit);
        return side;
    }

    public void showScreen(String key) {
        if (!"NoAccess".equals(key) && !hasAccess(key)) {
            Theme.warn(this, "The active team member does not have access to " + featureForScreen(key) + ".");
            return;
        }
        cards.show(content, key);
        currentScreen = key;
        for (NavButton b : navButtons) b.setActive(b.key.equals(key));
    }

    private JPanel buildNoAccessPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.BG);
        JPanel message = Theme.header("No menu access",
                "Choose a different session member from the sidebar or update this role's permissions in Settings.");
        panel.add(message);
        return panel;
    }

    private void refreshSessionMembers() {
        String selectedId = null;
        Object selected = activeMemberBox.getSelectedItem();
        if (selected instanceof TeamMember) selectedId = ((TeamMember) selected).getId();
        refreshingMembers = true;
        try {
            activeMemberBox.removeAllItems();
            TeamMember selectedMember = null;
            for (TeamMember member : manager.getMembers()) {
                activeMemberBox.addItem(member);
                if (member.getId().equals(selectedId)) selectedMember = member;
            }
            if (selectedMember != null) activeMemberBox.setSelectedItem(selectedMember);
            else if (activeMemberBox.getItemCount() > 0) activeMemberBox.setSelectedIndex(0);
        } finally {
            refreshingMembers = false;
        }
        applyMemberAccess();
    }

    private void applyMemberAccess() {
        for (NavButton button : navButtons) button.setVisible(hasAccess(button.key));
        if (currentScreen == null || "NoAccess".equals(currentScreen) || !hasAccess(currentScreen)) {
            boolean navigated = false;
            for (NavButton button : navButtons) {
                if (button.isVisible()) {
                    showScreen(button.key);
                    navigated = true;
                    break;
                }
            }
            if (!navigated) {
                cards.show(content, "NoAccess");
                currentScreen = "NoAccess";
                for (NavButton button : navButtons) button.setActive(false);
            }
        }
        sidebar.revalidate();
        sidebar.repaint();
    }

    private boolean hasAccess(String key) {
        TeamMember member = (TeamMember) activeMemberBox.getSelectedItem();
        if (member == null) return true;
        return manager.hasRoleAccess(member.getRole(), featureForScreen(key));
    }

    private String featureForScreen(String key) {
        return "Team".equals(key) ? "Team Members" : key;
    }

    public void applyTheme(Theme.Palette palette) {
        Theme.applyPalette(palette);
        Theme.refresh(sidebar);
        Theme.refresh(content);
        getContentPane().setBackground(Theme.BG);
        repaint();
    }

    /** Sidebar menu button with highlight for the active screen. */
    private static class NavButton extends JButton {
        private static final long serialVersionUID = 1L;
        final String key;
        private boolean active, hover;

        NavButton(String text, String key) {
            super(text);
            this.key = key;
            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setForeground(Color.WHITE);
            setHorizontalAlignment(LEFT);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 14));
            setAlignmentX(LEFT_ALIGNMENT);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        void setActive(boolean a) { active = a; repaint(); }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (active) g2.setColor(Theme.PRIMARY);
            else if (hover) g2.setColor(Theme.SIDEBAR_HOVER);
            else g2.setColor(Theme.SIDEBAR);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
