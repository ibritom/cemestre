package cemestre.estrategia;

import cemestre.modelo.Combinacion;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * Base de los criterios que ordenan por un número calculado a partir de cada combinación.
 * Cada subclase solo define {@link #valor} (y, si aplica, {@link #mayorPrimero}); el ordenamiento
 * en sí se resuelve aquí (método plantilla) y las subclases lo usan por polimorfismo.
 */
public abstract class CriterioPorValor implements CriterioOrden {
    private final String nombre;

    protected CriterioPorValor(String nombre) {
        this.nombre = nombre;
    }

    @Override
    public String getNombre() { return nombre; }

    /** Número que representa a la combinación bajo este criterio. */
    protected abstract double valor(Combinacion combinacion);

    /** Por defecto gana el valor menor; las subclases que prefieren el mayor devuelven true. */
    protected boolean mayorPrimero() { return false; }

    @Override
    public List<Combinacion> ordenar(List<Combinacion> combinaciones) {
        List<Combinacion> resultado = new ArrayList<>(combinaciones);
        Comparator<Combinacion> cmp = Comparator.comparingDouble(this::valor);
        resultado.sort(mayorPrimero() ? cmp.reversed() : cmp); // List.sort es estable
        return resultado;
    }

    @Override
    public String toString() { return nombre; }
}
