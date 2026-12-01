package cemestre.observador;

/**
 * Contrato del sujeto observable.
 */
public interface Observable {

    void agregarObservador(Observador observador);

    void eliminarObservador(Observador observador);

    void notificarObservadores();
}