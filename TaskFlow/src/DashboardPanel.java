import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.function.Consumer;

/** Home screen: key numbers, quick actions, project progress and tasks that need attention. */
public class DashboardPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient TaskManager mgr;
    private final JLabel[] stats = new JLabel[6];
    private final JPanel progressList = new JPanel();
    private final DefaultTableModel attnModel = new DefaultTableModel(
            new String[]{"ID", "Task", "Assignee", "Due", "Status"}, 0) {
        private static final long serialVersionUID = 1L;
        @Override public boolean isCellEditable(int r, int c) { return false; }
    };

    public DashboardPanel(TaskManager mgr, Consumer<String> navigate) {
        this.mgr = mgr;
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        // header + quick actions
        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.header("Dashboard", "A quick look at how your projects are doing today."), BorderLayout.WEST);
        JPanel quick = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        quick.setOpaque(false);
        JButton newTask = Theme.button("+ New Task", Theme.SUCCESS);
        JButton newProject = Theme.button("+ New Project", Theme.PRIMARY);
        JButton reports = Theme.button("View Reports", Theme.GRAY_BTN);
        newTask.addActionListener(e -> navigate.accept("Tasks"));
        newProject.addActionListener(e -> navigate.accept("Projects"));
        reports.addActionListener(e -> navigate.accept("Reports"));
        quick.add(newTask); quick.add(newProject); quick.add(reports);
        top.add(quick, BorderLayout.EAST);

        JPanel north = new JPanel(new BorderLayout(0, 18));
        north.setOpaque(false);
        north.add(top, BorderLayout.NORTH);
        north.add(buildStats(), BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);

        JPanel mid = new JPanel(new GridLayout(1, 2, 18, 0));
        mid.setOpaque(false);
        mid.add(buildProgressCard());
        mid.add(buildAttentionCard());
        add(mid, BorderLayout.CENTER);

        mgr.addChangeListener(this::refresh);
        refresh();
    }

    private JPanel buildStats() {
        String[] names = {"Projects", "Team Members", "Total Tasks", "In Progress", "Completed", "Overdue"};
        Color[] colors = {Theme.PRIMARY, Theme.TEAL, Theme.TEXT, Theme.WARNING, Theme.SUCCESS, Theme.DANGER};
        JPanel row = new JPanel(new GridLayout(1, 6, 14, 0));
        row.setOpaque(false);
        for (int i = 0; i < 6; i++) {
            JPanel c = new JPanel(new BorderLayout(0, 2));
            c.setBackground(Theme.CARD);
            c.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, 0, 4, 0, colors[i]),
                    BorderFactory.createCompoundBorder(BorderFactory.createLineBorder(Theme.BORDER),
                            BorderFactory.createEmptyBorder(14, 18, 12, 18))));
            stats[i] = new JLabel("0");
            stats[i].setFont(new Font("Segoe UI", Font.BOLD, 34));
            stats[i].setForeground(colors[i]);
            c.add(stats[i], BorderLayout.CENTER);
            c.add(Theme.muted(names[i]), BorderLayout.SOUTH);
            row.add(c);
        }
        return row;
    }

    private JPanel buildProgressCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 12));
        card.add(Theme.section("Project Progress"), BorderLayout.NORTH);
        progressList.setLayout(new BoxLayout(progressList, BoxLayout.Y_AXIS));
        progressList.setBackground(Theme.CARD);
        JScrollPane sp = Theme.scroll(progressList, 0);
        sp.setBorder(null);
        card.add(sp, BorderLayout.CENTER);
        return card;
    }

    private JPanel buildAttentionCard() {
        JPanel card = Theme.card();
        card.setLayout(new BorderLayout(0, 4));
        JPanel head = new JPanel(new BorderLayout(0, 2));
        head.setOpaque(false);
        head.add(Theme.section("Needs Attention"), BorderLayout.NORTH);
        head.add(Theme.muted("Overdue (shown in red) or due within 7 days"), BorderLayout.SOUTH);
        head.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
        card.add(head, BorderLayout.NORTH);

        JTable table = Theme.table(attnModel);
        Theme.styleTable(table);
        table.getColumnModel().getColumn(0).setPreferredWidth(66);
        table.getColumnModel().getColumn(1).setPreferredWidth(190);
        table.getColumnModel().getColumn(2).setPreferredWidth(120);
        table.getColumnModel().getColumn(3).setPreferredWidth(100);
        table.getColumnModel().getColumn(4).setPreferredWidth(110);
        table.setRowHeight(52);
        for (int column : new int[]{1, 2})
            table.getColumnModel().getColumn(column).setCellRenderer(new Theme.WrappedTextRenderer());
        table.getColumnModel().getColumn(4).setCellRenderer(new Theme.PillRenderer(Theme::badgeColor));
        table.getColumnModel().getColumn(3).setCellRenderer(new Theme.ZebraRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, s, f, r, c);
                try {
                    if (LocalDate.parse(String.valueOf(v)).isBefore(LocalDate.now())
                            && !"Done".equals(String.valueOf(t.getValueAt(r, 4)))) {
                        l.setForeground(Theme.DANGER);
                        l.setFont(Theme.BOLD);
                    }
                } catch (RuntimeException ignored) { }
                return l;
            }
        });
        card.add(Theme.scroll(table, 0), BorderLayout.CENTER);
        return card;
    }

    private void refresh() {
        stats[0].setText(String.valueOf(mgr.getProjects().size()));
        stats[1].setText(String.valueOf(mgr.getMembers().size()));
        stats[2].setText(String.valueOf(mgr.getTasks().size()));
        stats[3].setText(String.valueOf(mgr.countByStatus(TaskStatus.IN_PROGRESS)));
        stats[4].setText(String.valueOf(mgr.countByStatus(TaskStatus.DONE)));
        stats[5].setText(String.valueOf(mgr.countOverdue()));

        progressList.removeAll();
        if (mgr.getProjects().isEmpty()) {
            progressList.add(Theme.muted("No projects yet. Click \"+ New Project\" to create one."));
        }
        for (Project p : mgr.getProjects()) {
            List<Task> own = mgr.tasksOfProject(p.getId());
            int done = 0;
            for (Task t : own) if (t.getStatus() == TaskStatus.DONE) done++;
            JPanel row = new JPanel(new BorderLayout(0, 6));
            row.setBackground(Theme.CARD);
            row.setBorder(BorderFactory.createEmptyBorder(8, 2, 12, 10));
            row.setMaximumSize(new Dimension(Integer.MAX_VALUE, 78));
            JLabel name = new JLabel(p.getName());
            name.setFont(Theme.BOLD);
            name.setForeground(Theme.TEXT);
            JLabel info = Theme.muted(done + " of " + own.size() + " tasks done  |  due " + Validator.format(p.getDueDate())
                    + "  |  " + p.getStatus().getLabel());
            JPanel text = new JPanel(new BorderLayout());
            text.setOpaque(false);
            text.add(name, BorderLayout.NORTH);
            text.add(info, BorderLayout.SOUTH);
            Theme.PercentBar bar = new Theme.PercentBar();
            bar.setValue(mgr.projectProgress(p));
            bar.setPreferredSize(new Dimension(100, 24));
            row.add(text, BorderLayout.NORTH);
            row.add(bar, BorderLayout.CENTER);
            progressList.add(row);
        }
        progressList.revalidate();
        progressList.repaint();

        attnModel.setRowCount(0);
        LocalDate limit = LocalDate.now().plusDays(7);
        List<Task> list = mgr.searchTasks(null, null, null, null, null, false, true, "Due date");
        for (Task t : list) {
            if (t.getDueDate().isAfter(limit)) continue;
            attnModel.addRow(new Object[]{t.getId(), t.getTitle(), mgr.getMemberName(t.getAssigneeId()),
                    Validator.format(t.getDueDate()), t.getStatus().getLabel()});
        }
        if (attnModel.getRowCount() == 0) {
            attnModel.addRow(new Object[]{"", "Nothing urgent. You are all caught up!", "", "", ""});
        }
    }
}
