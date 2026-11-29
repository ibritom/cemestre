package cemestre.estrategia;

import java.util.ArrayList;
import java.util.List;

import cemestre.modelo.Combinacion;

public class MasCreditosCriterio implements Ordenamiento {
    @Override
    public String getNombre() {
        return "Más creditos";
    }

    @Override
    public List<Combinacion> ordenar(List<Combinacion> lista) {
        List<Combinacion> copia = new ArrayList<>(lista);   // la original no se puede modificar
        copia.sort((a, b) -> Integer.compare(b.getCreditosTotales(), a.getCreditosTotales()));
        return copia;
    }
}
