package cemestre.observador;

import cemestre.modelo.Combinacion;

/**
 * Contrato para las vistas que reaccionan a la selección.
 */
@FunctionalInterface
public interface Observador {

    void actualizar(Combinacion combinacion);
}