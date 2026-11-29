package cemestre.estrategia;

import cemestre.modelo.Combinacion;
import java.util.List;

public class Ordenador {
    private Ordenamiento criterio;

    public Ordenador(Ordenamiento criterioInicial) {
        this.criterio = criterioInicial;
    }

    public void setCriterio(Ordenamiento nuevo) {
        this.criterio = nuevo;
    }

    public List<Combinacion> ordenar(List<Combinacion> lista) {
        return criterio.ordenar(lista);
    }
}
