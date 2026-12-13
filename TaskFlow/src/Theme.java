import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellRenderer;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.function.Function;

/** Shared colours, fonts, styled components and message dialogs so every screen looks consistent. */
public final class Theme {
    public enum Palette {
        LIGHT("Light"),
        DARK("Dark"),
        OCEAN("Ocean"),
        FOREST("Forest");

        private final String label;
        Palette(String label) { this.label = label; }
        public String getLabel() { return label; }
    }

    public static Color PRIMARY = new Color(37, 99, 235);
    public static Color PRIMARY_LIGHT = new Color(219, 234, 254);
    public static Color SIDEBAR = new Color(15, 23, 42);
    public static Color SIDEBAR_HOVER = new Color(30, 41, 59);
    public static Color BG = new Color(241, 245, 249);
    public static Color CARD = Color.WHITE;
    public static Color TEXT = new Color(15, 23, 42);
    public static Color MUTED = new Color(100, 116, 139);
    public static Color BORDER = new Color(226, 232, 240);
    public static Color ZEBRA = new Color(248, 250, 252);
    public static final Color SUCCESS = new Color(22, 163, 74);
    public static final Color DANGER = new Color(220, 38, 38);
    public static final Color WARNING = new Color(217, 119, 6);
    public static final Color PURPLE = new Color(124, 58, 237);
    public static final Color TEAL = new Color(13, 148, 136);
    public static final Color GRAY_BTN = new Color(100, 116, 139);

    public static final Font FONT = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font BOLD = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font SMALL_BOLD = new Font("Segoe UI", Font.BOLD, 12);
    public static final Font SECTION = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font TITLE = new Font("Segoe UI", Font.BOLD, 28);
    public static final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font MONO = new Font(Font.MONOSPACED, Font.PLAIN, 14);

    private static Color previousBg = BG;
    private static Color previousCard = CARD;
    private static Color previousText = TEXT;
    private static Color previousMuted = MUTED;
    private static Color previousBorder = BORDER;
    private static Color previousSidebar = SIDEBAR;
    private static Color previousSidebarHover = SIDEBAR_HOVER;
    private static Color previousPrimary = PRIMARY;
    private static Color previousPrimaryLight = PRIMARY_LIGHT;
    private static Color previousZebra = ZEBRA;

    private Theme() { }

    public static Palette getPalette() {
        String value = java.util.prefs.Preferences.userNodeForPackage(Theme.class).get("theme", Palette.LIGHT.name());
        try {
            return Palette.valueOf(value);
        } catch (IllegalArgumentException e) {
            return Palette.LIGHT;
        }
    }

    public static void applyPalette(Palette palette) {
        previousBg = BG;
        previousCard = CARD;
        previousText = TEXT;
        previousMuted = MUTED;
        previousBorder = BORDER;
        previousSidebar = SIDEBAR;
        previousSidebarHover = SIDEBAR_HOVER;
        previousPrimary = PRIMARY;
        previousPrimaryLight = PRIMARY_LIGHT;
        previousZebra = ZEBRA;

        switch (palette) {
            case DARK:
                PRIMARY = new Color(96, 165, 250);
                PRIMARY_LIGHT = new Color(30, 58, 95);
                SIDEBAR = new Color(15, 23, 42);
                SIDEBAR_HOVER = new Color(51, 65, 85);
                BG = new Color(30, 41, 59);
                CARD = new Color(51, 65, 85);
                TEXT = new Color(248, 250, 252);
                MUTED = new Color(203, 213, 225);
                BORDER = new Color(71, 85, 105);
                ZEBRA = new Color(45, 55, 72);
                break;
            case OCEAN:
                PRIMARY = new Color(14, 165, 233);
                PRIMARY_LIGHT = new Color(224, 242, 254);
                SIDEBAR = new Color(12, 74, 110);
                SIDEBAR_HOVER = new Color(7, 89, 133);
                BG = new Color(240, 249, 255);
                CARD = Color.WHITE;
                TEXT = new Color(12, 74, 110);
                MUTED = new Color(71, 111, 134);
                BORDER = new Color(186, 230, 253);
                ZEBRA = new Color(248, 250, 252);
                break;
            case FOREST:
                PRIMARY = new Color(22, 163, 74);
                PRIMARY_LIGHT = new Color(220, 252, 231);
                SIDEBAR = new Color(20, 83, 45);
                SIDEBAR_HOVER = new Color(21, 128, 61);
                BG = new Color(240, 253, 244);
                CARD = Color.WHITE;
                TEXT = new Color(20, 83, 45);
                MUTED = new Color(82, 121, 91);
                BORDER = new Color(187, 247, 208);
                ZEBRA = new Color(247, 254, 231);
                break;
            default:
                PRIMARY = new Color(37, 99, 235);
                PRIMARY_LIGHT = new Color(219, 234, 254);
                SIDEBAR = new Color(15, 23, 42);
                SIDEBAR_HOVER = new Color(30, 41, 59);
                BG = new Color(241, 245, 249);
                CARD = Color.WHITE;
                TEXT = new Color(15, 23, 42);
                MUTED = new Color(100, 116, 139);
                BORDER = new Color(226, 232, 240);
                ZEBRA = new Color(248, 250, 252);
                break;
        }

        java.util.prefs.Preferences.userNodeForPackage(Theme.class).put("theme", palette.name());
    }

    public static void refresh(Container root) {
        if (root == null) return;
        refreshComponent(root);
        SwingUtilities.updateComponentTreeUI(root);
        root.revalidate();
        root.repaint();
    }

    private static void refreshComponent(Container container) {
        for (Component component : container.getComponents()) {
            if (component instanceof JComponent) {
                JComponent c = (JComponent) component;
                Color bg = c.getBackground();
                if (bg.equals(previousBg)) c.setBackground(BG);
                else if (bg.equals(previousCard)) c.setBackground(CARD);
                else if (bg.equals(previousSidebar)) c.setBackground(SIDEBAR);
                else if (bg.equals(previousSidebarHover)) c.setBackground(SIDEBAR_HOVER);
                else if (bg.equals(previousPrimaryLight)) c.setBackground(PRIMARY_LIGHT);
                else if (bg.equals(previousPrimary)) c.setBackground(PRIMARY);
                else if (bg.equals(previousZebra)) c.setBackground(ZEBRA);

                Color fg = c.getForeground();
                if (fg.equals(previousText)) c.setForeground(TEXT);
                else if (fg.equals(previousMuted)) c.setForeground(MUTED);
                else if (fg.equals(previousPrimary)) c.setForeground(PRIMARY);
            }
            if (component instanceof Container) refreshComponent((Container) component);
        }
    }

    // ------------------------------------------------------------------ text components
    /** Page title with a short muted explanation underneath. */
    public static JPanel header(String title, String subtitle) {
        JPanel p = new JPanel(new BorderLayout(0, 2));
        p.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(TITLE);
        t.setForeground(TEXT);
        JLabel s = new JLabel(subtitle);
        s.setFont(FONT);
        s.setForeground(MUTED);
        p.add(t, BorderLayout.NORTH);
        p.add(s, BorderLayout.SOUTH);
        return p;
    }

    public static JLabel label(String text) {
        JLabel l = new JLabel(text);
        l.setFont(BOLD);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel section(String text) {
        JLabel l = new JLabel(text);
        l.setFont(SECTION);
        l.setForeground(TEXT);
        return l;
    }

    public static JLabel muted(String text) {
        JLabel l = new JLabel(text);
        l.setFont(FONT);
        l.setForeground(MUTED);
        return l;
    }

    public static JTextField field() { return new HintField(""); }

    public static JTextField field(String hint) { return new HintField(hint); }

    public static JTextArea textArea(int rows) {
        JTextArea a = new JTextArea(rows, 20);
        a.setFont(FONT);
        a.setLineWrap(true);
        a.setWrapStyleWord(true);
        a.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        return a;
    }

    /** Coloured strip that tells the user whether the form is in "new" or "editing" mode. */
    public static JLabel banner() {
        JLabel l = new JLabel(" ");
        l.setOpaque(true);
        l.setFont(BOLD);
        l.setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
        return l;
    }

    public static void setBanner(JLabel l, boolean editing, String text) {
        l.setText("<html>" + text + "</html>");
        l.setBackground(editing ? new Color(254, 243, 199) : PRIMARY_LIGHT);
        l.setForeground(editing ? new Color(146, 64, 14) : new Color(30, 64, 175));
    }

    public static JScrollPane scroll(JComponent c, int height) {
        JScrollPane sp = new JScrollPane(c);
        sp.setBorder(BorderFactory.createLineBorder(BORDER));
        sp.getVerticalScrollBar().setUnitIncrement(16);
        if (height > 0) {
            sp.setPreferredSize(new Dimension(100, height));
            sp.setMinimumSize(new Dimension(100, height));
        }
        return sp;
    }

    /** White panel with a soft border, used as a "card". */
    public static JPanel card() {
        JPanel p = new JPanel();
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        return p;
    }

    /** Card that always matches the width of its scroll pane (no sideways scrolling) and stretches to fill its height. */
    public static JPanel scrollableCard() {
        JPanel p = new ScrollCard();
        p.setBackground(CARD);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER), BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        return p;
    }

    private static class ScrollCard extends JPanel implements Scrollable {
        private static final long serialVersionUID = 1L;
        public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        public int getScrollableUnitIncrement(Rectangle r, int o, int d) { return 16; }
        public int getScrollableBlockIncrement(Rectangle r, int o, int d) { return 80; }
        public boolean getScrollableTracksViewportWidth() { return true; }
        public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
        }
    }

    // ------------------------------------------------------------------ form layout helpers (GridBagLayout)
    public static void addField(JPanel p, String label, JComponent c) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = p.getComponentCount();
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;
        g.insets = new Insets(10, 0, 4, 0);
        p.add(label(label), g);
        g.gridy++;
        g.insets = new Insets(0, 0, 0, 0);
        p.add(c, g);
    }

    /** Two labelled fields side by side (saves vertical space). */
    public static void addPair(JPanel p, String l1, JComponent c1, String l2, JComponent c2) {
        JPanel row = new JPanel(new GridLayout(1, 2, 10, 0));
        row.setOpaque(false);
        row.add(stack(l1, c1));
        row.add(stack(l2, c2));
        addWide(p, row, 10);
    }

    private static JPanel stack(String l, JComponent c) {
        JPanel s = new JPanel(new BorderLayout(0, 4));
        s.setOpaque(false);
        s.add(label(l), BorderLayout.NORTH);
        s.add(c, BorderLayout.CENTER);
        return s;
    }

    public static void addWide(JPanel p, JComponent c, int top) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.gridy = p.getComponentCount();
        g.weightx = 1;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(top, 0, 0, 0);
        p.add(c, g);
    }

    public static void addFiller(JPanel p) {
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = p.getComponentCount();
        g.weighty = 1;
        p.add(Box.createVerticalGlue(), g);
    }

    // ------------------------------------------------------------------ buttons / combos
    public static JButton button(String text, Color color) { return new RoundedButton(text, color); }

    public static JToggleButton toggle(String text) { return new SegmentButton(text); }

    public static void styleCombo(JComboBox<?> box, int width) {
        box.setFont(FONT);
        box.setBackground(CARD);
        box.setPreferredSize(new Dimension(width, 34));
    }

    // ------------------------------------------------------------------ tables
    /** Creates a table that shows the full cell text as a tooltip when it is cut off. */
    public static JTable table(javax.swing.table.TableModel model) {
        return new JTable(model) {
            private static final long serialVersionUID = 1L;
            @Override
            public String getToolTipText(java.awt.event.MouseEvent e) {
                int r = rowAtPoint(e.getPoint()), c = columnAtPoint(e.getPoint());
                if (r < 0 || c < 0) return null;
                Object v = getValueAt(r, c);
                return v == null || v.toString().isEmpty() ? null : v.toString();
            }
        };
    }

    public static void styleTable(JTable t) {
        t.setFont(TABLE_FONT);
        t.setRowHeight(36);
        t.setShowGrid(false);
        t.setIntercellSpacing(new Dimension(0, 0));
        t.setSelectionBackground(PRIMARY_LIGHT);
        t.setSelectionForeground(TEXT);
        t.setFillsViewportHeight(true);
        t.setAutoResizeMode(JTable.AUTO_RESIZE_ALL_COLUMNS);
        t.setDefaultRenderer(Object.class, new ZebraRenderer());
        JTableHeader h = t.getTableHeader();
        h.setFont(BOLD);
        h.setReorderingAllowed(false);
        h.setPreferredSize(new Dimension(100, 40));
        h.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tb, Object v, boolean s, boolean f, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tb, v, false, false, r, c);
                l.setBackground(new Color(226, 232, 240));
                l.setForeground(TEXT);
                l.setFont(BOLD);
                l.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                return l;
            }
        });
    }

    public static Color statusColor(TaskStatus s) {
        switch (s) {
            case DONE: return SUCCESS;
            case IN_REVIEW: return PURPLE;
            case IN_PROGRESS: return PRIMARY;
            default: return MUTED;
        }
    }

    public static Color priorityColor(Priority p) {
        switch (p) {
            case URGENT: return DANGER;
            case HIGH: return WARNING;
            case MEDIUM: return PRIMARY;
            default: return MUTED;
        }
    }

    /** Colour for a status/priority/project-status label shown as a badge. */
    public static Color badgeColor(String label) {
        for (TaskStatus s : TaskStatus.values()) if (s.getLabel().equals(label)) return statusColor(s);
        for (Priority p : Priority.values()) if (p.getLabel().equals(label)) return priorityColor(p);
        if (ProjectStatus.COMPLETED.getLabel().equals(label)) return SUCCESS;
        if (ProjectStatus.ON_HOLD.getLabel().equals(label)) return WARNING;
        if (ProjectStatus.ACTIVE.getLabel().equals(label)) return PRIMARY;
        return MUTED;
    }

    // ------------------------------------------------------------------ messages
    /** Non-blocking green notice that fades away by itself. */
    public static void success(Component parent, String msg) {
        Window owner = parent == null ? null : SwingUtilities.getWindowAncestor(parent);
        if (owner == null || !owner.isShowing()) {
            JOptionPane.showMessageDialog(parent, msg, "Success", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        JWindow w = new JWindow(owner);
        w.setFocusableWindowState(false);
        JLabel l = new JLabel("<html><body style='width:300px'>" + msg + "</body></html>");
        l.setOpaque(true);
        l.setBackground(SUCCESS);
        l.setForeground(Color.WHITE);
        l.setFont(BOLD);
        l.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        w.setContentPane(l);
        w.pack();
        Point p = owner.getLocationOnScreen();
        w.setLocation(p.x + owner.getWidth() - w.getWidth() - 30, p.y + owner.getHeight() - w.getHeight() - 40);
        w.setVisible(true);
        Timer t = new Timer(3000, e -> w.dispose());
        t.setRepeats(false);
        t.start();
    }

    public static void warn(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Please check your input", JOptionPane.WARNING_MESSAGE);
    }

    public static void error(Component parent, String msg) {
        JOptionPane.showMessageDialog(parent, msg, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static boolean confirm(Component parent, String msg) {
        return JOptionPane.showConfirmDialog(parent, msg, "Please confirm",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    // ------------------------------------------------------------------ inner classes
    /** Text field that shows a grey hint while empty. */
    public static class HintField extends JTextField {
        private static final long serialVersionUID = 1L;
        private final String hint;

        HintField(String hint) {
            this.hint = hint;
            setFont(FONT);
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(203, 213, 225)),
                    BorderFactory.createEmptyBorder(7, 10, 7, 10)));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getText().isEmpty() && !hint.isEmpty()) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
                g2.setColor(new Color(148, 163, 184));
                g2.setFont(getFont());
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(hint, getInsets().left, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        }
    }

    /** Table renderer with alternating row colours and padding. */
    public static class ZebraRenderer extends DefaultTableCellRenderer {
        private static final long serialVersionUID = 1L;

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(t, v, sel, false, r, c);
            l.setBorder(BorderFactory.createEmptyBorder(0, 5, 0, 5));
            l.setFont(TABLE_FONT);
            if (!sel) {
                l.setBackground(r % 2 == 0 ? CARD : ZEBRA);
                l.setForeground(TEXT);
            }
            return l;
        }
    }

    /** Wraps long table values so they remain visible without relying only on tooltips. */
    public static class WrappedTextRenderer extends JTextArea implements TableCellRenderer {
        private static final long serialVersionUID = 1L;

        public WrappedTextRenderer() {
            setLineWrap(true);
            setWrapStyleWord(true);
            setEditable(false);
            setFocusable(false);
            setOpaque(true);
            setFont(TABLE_FONT);
            setBorder(BorderFactory.createEmptyBorder(3, 5, 3, 5));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean selected,
                                                       boolean focused, int row, int column) {
            setText(value == null ? "" : value.toString());
            setBackground(selected ? table.getSelectionBackground() : (row % 2 == 0 ? CARD : ZEBRA));
            setForeground(selected ? table.getSelectionForeground() : TEXT);
            return this;
        }
    }

    /** Draws a table cell's text as a small coloured badge ("pill"). */
    public static class PillRenderer extends JComponent implements TableCellRenderer {
        private static final long serialVersionUID = 1L;
        private final transient Function<String, Color> colorFn;
        private String text = "";
        private Color color = MUTED;
        private Color rowBg = CARD;

        public PillRenderer(Function<String, Color> colorFn) { this.colorFn = colorFn; }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            text = v == null ? "" : v.toString();
            color = colorFn.apply(text);
            rowBg = sel ? t.getSelectionBackground() : (r % 2 == 0 ? CARD : ZEBRA);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g2.setColor(rowBg);
            g2.fillRect(0, 0, getWidth(), getHeight());
            if (!text.isEmpty()) {
                g2.setFont(SMALL_BOLD);
                FontMetrics fm = g2.getFontMetrics();
                int h = 24, w = Math.min(fm.stringWidth(text) + 22, getWidth() - 12), y = (getHeight() - h) / 2;
                g2.setColor(new Color((int) (color.getRed() * 0.14 + 219), (int) (color.getGreen() * 0.14 + 219),
                        (int) (color.getBlue() * 0.14 + 219)));
                g2.fillRoundRect(8, y, w, h, h, h);
                g2.setColor(color);
                g2.drawString(text, 8 + (w - fm.stringWidth(text)) / 2, y + (h + fm.getAscent() - fm.getDescent()) / 2);
            }
            g2.dispose();
        }
    }

    /** Slim rounded progress bar with the percentage written next to it. */
    public static class PercentBar extends JComponent implements TableCellRenderer {
        private static final long serialVersionUID = 1L;
        private int value;
        private Color rowBg = null;

        public void setValue(int v) { value = Math.max(0, Math.min(100, v)); repaint(); }

        @Override
        public Component getTableCellRendererComponent(JTable t, Object v, boolean sel, boolean foc, int r, int c) {
            value = v instanceof Integer ? (Integer) v : 0;
            rowBg = sel ? t.getSelectionBackground() : (r % 2 == 0 ? CARD : ZEBRA);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            if (rowBg != null) { g2.setColor(rowBg); g2.fillRect(0, 0, getWidth(), getHeight()); }
            g2.setFont(SMALL_BOLD);
            FontMetrics fm = g2.getFontMetrics();
            int textW = fm.stringWidth("100%") + 4, pad = 8;
            int barW = Math.max(20, getWidth() - textW - pad * 2 - 6), h = 10, y = (getHeight() - h) / 2;
            g2.setColor(new Color(226, 232, 240));
            g2.fillRoundRect(pad, y, barW, h, h, h);
            g2.setColor(value >= 100 ? SUCCESS : PRIMARY);
            if (value > 0) g2.fillRoundRect(pad, y, Math.max(h, barW * value / 100), h, h, h);
            g2.setColor(TEXT);
            g2.drawString(value + "%", pad + barW + 6, (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
            g2.dispose();
        }
    }

    /** Flat coloured button with rounded corners and hover effect (looks the same on every OS). */
    public static class RoundedButton extends JButton {
        private static final long serialVersionUID = 1L;
        private final Color base;
        private boolean hover;

        public RoundedButton(String text, Color base) {
            super(text);
            this.base = base;
            setFont(BOLD);
            setForeground(Color.WHITE);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 12, 9, 12));
            addMouseListener(new MouseAdapter() {
                @Override public void mouseEntered(MouseEvent e) { hover = true; repaint(); }
                @Override public void mouseExited(MouseEvent e) { hover = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color c = !isEnabled() ? new Color(203, 213, 225)
                    : getModel().isPressed() ? base.darker().darker()
                    : hover ? base.darker() : base;
            g2.setColor(c);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    /** Toggle button used like a tab (selected = blue, others = white). */
    public static class SegmentButton extends JToggleButton {
        private static final long serialVersionUID = 1L;

        public SegmentButton(String text) {
            super(text);
            setFont(BOLD);
            setFocusPainted(false);
            setBorderPainted(false);
            setContentAreaFilled(false);
            setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isSelected() ? PRIMARY : CARD);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            if (!isSelected()) {
                g2.setColor(new Color(203, 213, 225));
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 12, 12);
            }
            g2.dispose();
            setForeground(isSelected() ? Color.WHITE : TEXT);
            super.paintComponent(g);
        }
    }
}
