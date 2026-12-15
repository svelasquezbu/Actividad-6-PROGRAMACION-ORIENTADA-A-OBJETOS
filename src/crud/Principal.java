package crud;

import java.nio.file.Path;
import java.util.Locale;
import javax.swing.JComponent;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.UnsupportedLookAndFeelException;

public class Principal {
    public static void main(String[] args) {
        Locale.setDefault(Locale.forLanguageTag("es-CO"));
        JComponent.setDefaultLocale(Locale.getDefault());
        Path ruta = Path.of(args.length > 0 ? args[0] : "contactos.txt");
        SwingUtilities.invokeLater(
                () -> {
                    try {
                        UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                    } catch (ReflectiveOperationException | UnsupportedLookAndFeelException error) {
                        System.err.println("Se usa el aspecto por defecto: " + error.getMessage());
                    }
                    new VentanaContactos(new ArchivoContactos(ruta)).setVisible(true);
                });
    }
}
