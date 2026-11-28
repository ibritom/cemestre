package cemestre.estrategia;

import java.util.ArrayList;
import java.util.List;

/** Crea los criterios disponibles, de modo que el resto del programa no conozca las clases concretas. */
public final class FabricaCriterios {
    private FabricaCriterios() { }

    /** Todos los criterios, en el orden en que deben aparecer en el selector. */
    public static List<CriterioOrden> crearTodos() {
        List<CriterioOrden> criterios = new ArrayList<>();
        criterios.add(new MenosDiasEnTec());
        criterios.add(new MenosHuecos());
        criterios.add(new HoraPromedioInicio());
        criterios.add(new MasCreditos());
        return criterios;
    }

    /** Crea el criterio que tiene ese nombre exacto (el mismo que muestra el selector). */
    public static CriterioOrden crear(String nombre) {
        for (CriterioOrden c : crearTodos()) {
            if (c.getNombre().equals(nombre)) return c;
        }
        throw new IllegalArgumentException("Criterio de ordenamiento desconocido: " + nombre);
    }

    public static List<String> nombres() {
        List<String> nombres = new ArrayList<>();
        for (CriterioOrden c : crearTodos()) {
            nombres.add(c.getNombre());
        }
        return nombres;
    }
}
