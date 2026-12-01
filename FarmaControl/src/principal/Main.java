package principal;

import controlador.Farmacia;
import vista.Ventana;
import javax.swing.*;
import java.nio.file.Path;
import java.time.Clock;

public final class Main {
    private Main() {}
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                Path directorio = Path.of(System.getProperty("user.home"), "FarmaControl", "datos-locales");
                Farmacia farmacia = new Farmacia(directorio, Clock.systemDefaultZone());
                Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                    try {
                        farmacia.close();
                    } catch (Exception ignored) {
                        /* Fin del proceso. */
                    }
                }));
                new Ventana(farmacia).setVisible(true);
            } catch (Exception e) {
                JOptionPane.showMessageDialog(null, "No se pudo iniciar FarmaControl: "+e.getMessage(),
                    "FarmaControl", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
