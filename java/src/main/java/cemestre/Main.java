
package cemestre;

import cemestre.controlador.ControladorPrincipal;
import cemestre.datos.CargadorDatos;
import cemestre.datos.DatosInvalidosException;
import cemestre.modelo.ModeloHorarios;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import java.awt.GraphicsEnvironment;
import java.nio.file.Paths;

/**
 * CEmestre - Etapa 4.
 *
 * Punto de entrada de la aplicacion.
 */
public final class Main {

    private Main() { }

    public static void main(String[] args) {

        // Validar argumentos.
        if (args.length != 0 && args.length != 2) {

            System.err.println(
                    "Uso: java -jar cemestre.jar "
                            + "[catalogo.json salida_prolog.json]"
            );

            System.exit(1);
        }

        // Determinar las rutas de entrada.
        String catalogo = args.length == 2
                ? args[0]
                : "datos/catalogo_validado.json";

        String prolog = args.length == 2
                ? args[1]
                : "datos/salida_prolog_ejemplo.json";

        final ModeloHorarios modelo;

        try {

            // Cargar y unificar los archivos.
            modelo = new CargadorDatos().cargar(
                    Paths.get(catalogo),
                    Paths.get(prolog)
            );

        } catch (DatosInvalidosException
                 | IllegalArgumentException e) {

            System.err.println(
                    "Error al cargar datos: "
                            + e.getMessage()
            );

            if (!GraphicsEnvironment.isHeadless()) {

                JOptionPane.showMessageDialog(
                        null,
                        e.getMessage(),
                        "Error al cargar datos",
                        JOptionPane.ERROR_MESSAGE
                );
            }

            System.exit(1);

            return;
        }

        // Iniciar la GUI en el hilo de eventos de Swing.
        SwingUtilities.invokeLater(() -> {

            ControladorPrincipal controlador =
                    new ControladorPrincipal(modelo);

            controlador.iniciar();
        });
    }
}
