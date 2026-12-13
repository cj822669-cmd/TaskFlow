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

            DataStore store = new DataStore("taskflow-data.txt");
            TaskManager manager = new TaskManager(store);
            try {
                manager.load();
            } catch (java.io.IOException | RuntimeException ex) {
                JOptionPane.showMessageDialog(null,
                        "TaskFlow could not load or initialize its data file:\n" + store.getPath()
                                + "\n\n" + ex.getMessage() + "\n\nThe application will close without replacing the data.",
                        "Data Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new MainFrame(manager).setVisible(true);
        });
    }
}
 