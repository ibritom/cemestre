package cemestre.estrategia;

import java.util.List;
import cemestre.modelo.Combinacion;;

public interface Ordenamiento {
    String getNombre();
    List<Combinacion> ordenar(List<Combinacion> lista);
}