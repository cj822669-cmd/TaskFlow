import javax.swing.*;
import javax.swing.plaf.FontUIResource;
import java.util.Collections;

/** Program entry point. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());
            } catch (Exception ignored) { }
            for (Object key : Collections.list(UIManager.getDefaults().keys())) {
                if (UIManager.get(key) instanceof FontUIResource) UIManager.put(key, new FontUIResource(Theme.FONT));
            }
            // last safety net: an unexpected error shows a message instead of silently failing
            Thread.setDefaultUncaughtExceptionHandler((t, e) ->
                    JOptionPane.showMessageDialog(null, "Something went wrong: " + e.getMessage(),
                            "Unexpected error", JOptionPane.ERROR_MESSAGE));

            TaskManager manager = new TaskManager(new DataStore("taskflow-data.txt"));
            manager.load();
            new MainFrame(manager).setVisible(true);
        });
    }
}
 