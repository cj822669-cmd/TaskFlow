import javax.swing.*;
import java.awt.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;

/** Screen that shows management reports and can save them as a .txt file. */
public class ReportPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private final transient ReportGenerator generator;
    private final JTextArea output = new JTextArea();
    private String current = ReportGenerator.REPORT_TYPES[0];

    public ReportPanel(TaskManager mgr) {
        this.generator = new ReportGenerator(mgr);
        setLayout(new BorderLayout(0, 18));
        setBackground(Theme.BG);
        setBorder(BorderFactory.createEmptyBorder(24, 28, 24, 28));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.header("Reports", "Pick a report below. It updates automatically when your data changes."), BorderLayout.WEST);
        JButton save = Theme.button("Save as .txt", Theme.SUCCESS);
        save.addActionListener(e -> onSave());
        JPanel saveWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        saveWrap.setOpaque(false);
        saveWrap.add(save);
        top.add(saveWrap, BorderLayout.EAST);

        JPanel tabs = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        tabs.setOpaque(false);
        ButtonGroup group = new ButtonGroup();
        for (String type : ReportGenerator.REPORT_TYPES) {
            JToggleButton b = Theme.toggle(type);
            b.setSelected(type.equals(current));
            b.addActionListener(e -> { current = type; refresh(); });
            group.add(b);
            tabs.add(b);
        }

        JPanel north = new JPanel(new BorderLayout(0, 16));
        north.setOpaque(false);
        north.add(top, BorderLayout.NORTH);
        north.add(tabs, BorderLayout.SOUTH);
        add(north, BorderLayout.NORTH);

        JPanel card = Theme.card();
        card.setLayout(new BorderLayout());
        output.setEditable(false);
        output.setFont(Theme.MONO);
        output.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));
        card.add(Theme.scroll(output, 0), BorderLayout.CENTER);
        add(card, BorderLayout.CENTER);

        mgr.addChangeListener(this::refresh);
        refresh();
    }

    private void refresh() {
        output.setText(generator.generate(current));
        output.setCaretPosition(0);
    }

    private void onSave() {
        JFileChooser fc = new JFileChooser();
        fc.setSelectedFile(new java.io.File(current.toLowerCase().replace(' ', '_') + ".txt"));
        if (fc.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) return;
        try {
            Files.write(fc.getSelectedFile().toPath(), output.getText().getBytes(StandardCharsets.UTF_8));
            Theme.success(this, "Report saved to " + fc.getSelectedFile().getName());
        } catch (IOException ex) {
            Theme.error(this, "The report could not be saved: " + ex.getMessage());
        }
    }
}
