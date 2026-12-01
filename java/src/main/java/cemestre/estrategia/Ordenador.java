package cemestre.estrategia;

import cemestre.modelo.Combinacion;

import java.util.List;

/**
 * Contexto del patrón Strategy.
 * Permite intercambiar los criterios de ordenamiento
 * durante la ejecución.
 */
public class Ordenador {

    private CriterioOrden criterio;

    public Ordenador(CriterioOrden criterioInicial) {

        setCriterio(criterioInicial);
    }

    /**
     * Cambia la estrategia de ordenamiento.
     */
    public void setCriterio(CriterioOrden nuevo) {

        if (nuevo == null) {

            throw new IllegalArgumentException(
                    "El criterio no puede ser nulo"
            );
        }

        this.criterio = nuevo;
    }

    /**
     * Devuelve el criterio activo.
     */
    public CriterioOrden getCriterio() {

        return criterio;
    }

    /**
     * Delega el ordenamiento a la estrategia activa.
     */
    public List<Combinacion> ordenar(
            List<Combinacion> lista) {

        return criterio.ordenar(lista);
    }
}