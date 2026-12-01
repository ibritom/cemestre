
package cemestre.controlador;

import cemestre.estrategia.FabricaCriterios;
import cemestre.estrategia.Ordenador;
import cemestre.modelo.ModeloHorarios;
import cemestre.observador.EstadoAplicacion;
import cemestre.vista.PanelHorario;
import cemestre.vista.PanelResumenCreditos;
import cemestre.vista.VentanaPrincipal;

import java.util.Objects;

/**
 * Controlador principal de CEmestre.
 *
 * Coordina el modelo, los criterios de ordenamiento
 * y las vistas mediante el patron Observer.
 */
public final class ControladorPrincipal {

    private final ModeloHorarios modelo;
    private final Ordenador ordenador;
    private final EstadoAplicacion estado;
    private final VentanaPrincipal ventana;

    public ControladorPrincipal(ModeloHorarios modelo) {

        this.modelo = Objects.requireNonNull(modelo);

        ordenador = new Ordenador(
                FabricaCriterios.crearTodos().get(0)
        );

        estado = new EstadoAplicacion(
                ordenador.getCriterio().getNombre()
        );

        // Crear las dos vistas sincronizadas.
        PanelHorario horario = new PanelHorario();

        PanelResumenCreditos resumen =
                new PanelResumenCreditos();

        // Registrar las vistas como observadores.
        estado.agregarObservador(horario);
        estado.agregarObservador(resumen);

        // Construir la ventana principal.
        ventana = new VentanaPrincipal(
                FabricaCriterios.nombres(),
                horario,
                resumen
        );

        // Conectar los eventos de la interfaz.
        ventana.setAlSeleccionarCombinacion(
                estado::seleccionarCombinacion
        );

        ventana.setAlCambiarCriterio(
                this::cambiarCriterio
        );

        // Aplicar el criterio inicial.
        cambiarCriterio(
                estado.getCriterioSeleccionado()
        );
    }

    /**
     * Cambia la estrategia de ordenamiento y
     * notifica a las vistas registradas.
     */
    private void cambiarCriterio(String nombre) {

        ordenador.setCriterio(
                FabricaCriterios.crear(nombre)
        );

        ventana.setCombinaciones(
                ordenador.ordenar(
                        modelo.getCombinaciones()
                )
        );

        estado.cambiarCriterio(
                nombre,
                ventana.getCombinacionSeleccionada()
        );
    }

    public EstadoAplicacion getEstado() {
        return estado;
    }

    public VentanaPrincipal getVentana() {
        return ventana;
    }

    /**
     * Muestra la interfaz grafica.
     */
    public void iniciar() {
        ventana.setVisible(true);
    }
}
