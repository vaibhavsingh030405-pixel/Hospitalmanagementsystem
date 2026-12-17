import javax.swing.*;
import java.awt.GraphicsEnvironment;
import java.io.IOException;
import java.nio.file.Paths;

/** Application entry point. Run this class to launch the graphical interface. */
public final class Main {
    public static void main(String[] args) {
        if (GraphicsEnvironment.isHeadless()) {
            System.err.println("A graphical desktop is required to open the Swing interface.");
            return;
        }

        // Use --empty on first launch to start without the fictional demo records.
        boolean demo = true;
        for (String arg : args) if ("--empty".equals(arg)) demo = false;
        final boolean seedDemo = demo;
        SwingUtilities.invokeLater(() -> {
            Ui.install();
            try {
                HospitalService service = new HospitalService(new DataStore(Paths.get("data", "hospital.dat")), seedDemo);
                new MainFrame(service).setVisible(true);
            } catch (IOException | RuntimeException ex) {
                JOptionPane.showMessageDialog(null, "Cannot open hospital data.\n" + ex.getMessage(),
                    "Startup error", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
