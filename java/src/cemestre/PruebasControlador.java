
package cemestre;

import cemestre.controlador.ControladorPrincipal;
import cemestre.datos.CargadorDatos;
import cemestre.estrategia.FabricaCriterios;
import cemestre.modelo.*;
import cemestre.vista.*;

import javax.swing.*;

import java.awt.*;
import java.lang.reflect.Field;
import java.nio.file.Paths;
import java.util.Collections;

/**
 * Prueba eventos reales de Swing en su hilo de eventos.
 */
public final class PruebasControlador {

    private static int ok, fallos;

    private static void verificar(String nombre, boolean condicion) {

        if (condicion) {
            ok++;
            System.out.println("OK    " + nombre);
        } else {
            fallos++;
            System.out.println("FALLO " + nombre);
        }
    }

    /**
     * Busca componentes sin modificar la API de las vistas.
     */
    private static <T extends Component> T buscar(
            Component c,
            Class<T> tipo) {

        if (tipo.isInstance(c)) {
            return tipo.cast(c);
        }

        if (c instanceof Container) {

            for (Component hijo :
                    ((Container) c).getComponents()) {

                T resultado = buscar(hijo, tipo);

                if (resultado != null) {
                    return resultado;
                }
            }
        }

        return null;
    }

    /**
     * Comprueba que el estado, el horario y el resumen
     * correspondan a la misma combinacion.
     */
    private static boolean sincronizadas(
            ControladorPrincipal c) throws Exception {

        Combinacion seleccion =
                c.getVentana().getCombinacionSeleccionada();

        PanelHorario horario =
                buscar(c.getVentana(), PanelHorario.class);

        PanelResumenCreditos resumen =
                buscar(c.getVentana(), PanelResumenCreditos.class);

        JTable tabla = buscar(resumen, JTable.class);

        // Se inspecciona el estado privado del horario
        // exclusivamente para las pruebas.

        Field campo = PanelHorario.class
                .getDeclaredField("combinacion");

        campo.setAccessible(true);

        if (campo.get(horario) != seleccion
                || c.getEstado().getCombinacionSeleccionada()
                != seleccion) {

            return false;
        }

        if (seleccion == null) {
            return tabla.getRowCount() == 0;
        }

        if (tabla.getRowCount()
                != seleccion.getCursos().size()) {

            return false;
        }

        for (int i = 0; i < tabla.getRowCount(); i++) {

            CursoGrupo cg = seleccion.getCursos().get(i);

            if (!cg.getCodigo().equals(tabla.getValueAt(i, 0))
                    || !Integer.valueOf(cg.getCreditos())
                    .equals(tabla.getValueAt(i, 3))) {

                return false;
            }
        }

        return true;
    }

    private static void probar(
            ModeloHorarios modelo) throws Exception {

        ControladorPrincipal c =
                new ControladorPrincipal(modelo);

        VentanaPrincipal v = c.getVentana();

        try {

            JList<?> lista = buscar(v, JList.class);

            JPanel barra = (JPanel)
                    v.getContentPane().getComponent(0);

            JComboBox<?> criterio =
                    (JComboBox<?>) barra.getComponent(1);

            JComboBox<?> filtro =
                    (JComboBox<?>) barra.getComponent(3);

            // Prueba 1.

            verificar(
                    "lista inicial de cinco combinaciones",
                    lista.getModel().getSize() == 5
            );

            // Prueba 2.

            verificar(
                    "cuatro criterios disponibles",
                    criterio.getItemCount() == 4
            );

            // Prueba 3.

            verificar(
                    "seleccion inicial sincronizada",
                    sincronizadas(c)
            );

            // Prueba 4.

            lista.setSelectedIndex(1);

            verificar(
                    "seleccion manual sincroniza las vistas",
                    sincronizadas(c)
            );

            // Prueba 5.

            criterio.setSelectedItem("Más créditos");

            verificar(
                    "cambio de criterio ordena y actualiza",
                    sincronizadas(c)
                            && c.getEstado().getCriterioSeleccionado()
                            .equals("Más créditos")
                            && v.getCombinacionSeleccionada().getId() == 3
            );

            // Prueba 6.

            filtro.setSelectedItem("Válidas");

            verificar(
                    "filtro de validas",
                    lista.getModel().getSize() == 2
                            && v.getCombinacionSeleccionada().isCumple()
                            && sincronizadas(c)
            );

            // Prueba 7.

            filtro.setSelectedItem("Rechazadas");

            verificar(
                    "filtro de rechazadas",
                    lista.getModel().getSize() == 3
                            && !v.getCombinacionSeleccionada().isCumple()
                            && sincronizadas(c)
            );

            // Prueba 8.

            JTextArea detalle = buscar(v, JTextArea.class);

            verificar(
                    "detalle de rechazo visible",
                    detalle.getText().contains("RECHAZADA:")
            );

            // Prueba 9.

            for (String nombre : FabricaCriterios.nombres()) {

                criterio.setSelectedItem(nombre);
            }

            verificar(
                    "cambios sucesivos mantienen sincronizacion",
                    sincronizadas(c)
            );

            // Prueba 10.

            lista.clearSelection();

            verificar(
                    "limpiar seleccion limpia ambas vistas",
                    sincronizadas(c)
                            && c.getEstado()
                            .getCombinacionSeleccionada() == null
            );

        } finally {

            v.dispose();
        }

        // Prueba 11: filtro sin resultados.

        ControladorPrincipal soloValidas =
                new ControladorPrincipal(
                        new ModeloHorarios(
                                modelo.getCatalogo(),
                                modelo.getValidas()
                        )
                );

        try {

            JPanel barra = (JPanel) soloValidas.getVentana()
                    .getContentPane().getComponent(0);

            ((JComboBox<?>) barra.getComponent(3))
                    .setSelectedItem("Rechazadas");

            verificar(
                    "filtro sin resultados limpia ambas vistas",
                    sincronizadas(soloValidas)
                            && soloValidas.getEstado()
                            .getCombinacionSeleccionada() == null
            );

        } finally {

            soloValidas.getVentana().dispose();
        }

        // Prueba 12: modelo completamente vacio.

        ControladorPrincipal vacio =
                new ControladorPrincipal(
                        new ModeloHorarios(
                                modelo.getCatalogo(),
                                Collections.emptyList()
                        )
                );

        try {

            verificar(
                    "modelo vacio inicia sin seleccion",
                    sincronizadas(vacio)
                            && vacio.getEstado()
                            .getCombinacionSeleccionada() == null
            );

        } finally {

            vacio.getVentana().dispose();
        }
    }

    public static void main(String[] args) throws Exception {

        if (GraphicsEnvironment.isHeadless()) {

            System.out.println(
                    "OMITIDA: PruebasControlador requiere entorno grafico."
            );

            return;
        }

        String dir = args.length == 0 ? "datos" : args[0];

        ModeloHorarios modelo = new CargadorDatos().cargar(
                Paths.get(dir, "catalogo_validado.json"),
                Paths.get(dir, "salida_prolog_ejemplo.json")
        );

        SwingUtilities.invokeAndWait(() -> {

            try {

                probar(modelo);

            } catch (Exception e) {

                throw new IllegalStateException(
                        "Error de integracion GUI",
                        e
                );
            }
        });

        System.out.println(
                "\n" + ok + " pruebas OK, "
                        + fallos + " fallidas"
        );

        if (fallos > 0) {
            System.exit(1);
        }
    }
}
