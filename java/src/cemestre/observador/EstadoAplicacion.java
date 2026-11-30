package cemestre.observador;

import cemestre.modelo.Combinacion;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Estado observable de la aplicación.
 * No depende de Swing ni de las vistas concretas.
 */
public final class EstadoAplicacion implements Observable {

    private final List<Observador> observadores =
            new ArrayList<>();

    private Combinacion combinacionSeleccionada;

    private String criterioSeleccionado;

    public EstadoAplicacion(String criterioInicial) {

        criterioSeleccionado = Objects.requireNonNull(
                criterioInicial,
                "Criterio obligatorio"
        );
    }

    public Combinacion getCombinacionSeleccionada() {
        return combinacionSeleccionada;
    }

    public String getCriterioSeleccionado() {
        return criterioSeleccionado;
    }

    /**
     * Registra un observador evitando duplicados.
     */
    @Override
    public void agregarObservador(Observador observador) {

        Objects.requireNonNull(
                observador,
                "Observador obligatorio"
        );

        if (!observadores.contains(observador)) {
            observadores.add(observador);
        }
    }

    /**
     * Elimina un observador previamente registrado.
     */
    @Override
    public void eliminarObservador(Observador observador) {

        observadores.remove(observador);
    }

    /**
     * Notifica a todos los observadores registrados.
     */
    @Override
    public void notificarObservadores() {

        Combinacion seleccion = combinacionSeleccionada;

        for (Observador observador :
                new ArrayList<>(observadores)) {

            observador.actualizar(seleccion);
        }
    }

    /**
     * Cambia la combinación seleccionada y actualiza
     * automáticamente las vistas.
     */
    public void seleccionarCombinacion(
            Combinacion combinacion) {

        combinacionSeleccionada = combinacion;

        notificarObservadores();
    }

    /**
     * Actualiza el criterio y la combinación resultante
     * de forma conjunta antes de notificar a las vistas.
     */
    public void cambiarCriterio(
            String criterio,
            Combinacion combinacion) {

        criterioSeleccionado = Objects.requireNonNull(
                criterio,
                "Criterio obligatorio"
        );

        combinacionSeleccionada = combinacion;

        notificarObservadores();
    }
}