import javax.swing.*;
import java.awt.*;

/** Appearance settings for selecting a TaskFlow colour theme. */
public class SettingsPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final MainFrame frame;
    private final JLabel current = Theme.muted(" ");
    private final java.util.List<JToggleButton> themeButtons = new java.util.ArrayList<>();

    public SettingsPanel(MainFrame frame) {
        this.frame = frame;
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        add(Theme.header("Settings", "Choose the appearance used throughout TaskFlow."), BorderLayout.NORTH);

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

        add(card, BorderLayout.CENTER);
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
