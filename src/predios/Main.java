package predios;

import java.nio.file.Path;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import predios.controlador.ControladorPredios;
import predios.modelo.CatalogoPredios;
import predios.vista.VentanaPrincipal;

/** Punto de entrada: arma modelo, vista y controlador. Opcional: ruta del CSV como argumento. */
public class Main {

    public static void main(String[] args) {
        Path archivo = Path.of(args.length > 0 ? args[0] : "predios.csv");
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignorada) {
                // Si falla, se usa el aspecto por defecto de Swing.
            }
            CatalogoPredios modelo = new CatalogoPredios();
            VentanaPrincipal vista = new VentanaPrincipal();
            new ControladorPredios(modelo, vista).iniciar(archivo);
        });
    }
}
