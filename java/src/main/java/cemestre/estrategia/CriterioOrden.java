package cemestre.estrategia;

import cemestre.modelo.Combinacion;

import java.util.List;

/** Estrategia de ordenamiento: interfaz común de todos los criterios (patrón Strategy). */
public interface CriterioOrden {

    /** Nombre legible, el que se muestra en el selector de la interfaz. */
    String getNombre();

    /**
     * Devuelve una lista nueva con las combinaciones ordenadas por este criterio.
     * No modifica la lista recibida. En empates se conserva el orden original (orden estable).
     */
    List<Combinacion> ordenar(List<Combinacion> combinaciones);
}
