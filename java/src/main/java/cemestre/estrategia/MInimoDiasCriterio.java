package cemestre.estrategia;

import java.util.List;

import cemestre.modelo.Combinacion;
import cemestre.modelo.BloqueHorario;
import cemestre.modelo.DiaSemana;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class MInimoDiasCriterio implements Ordenamiento {
    @Override
    public String getNombre() {
        return "Menos dias";
    }

    @Override
    public List<Combinacion> ordenar(List<Combinacion> lista) {
        List<Combinacion> copia = new ArrayList<>(lista);
        copia.sort((a, b) -> Integer.compare(diasEnTec(a), diasEnTec(b)));
        return copia;
    }

    private static int diasEnTec(Combinacion c) {
        Set<DiaSemana> dias = new HashSet<>();
        for (BloqueHorario b : c.getBloques()) {
            dias.add(b.getDia());
        }
        return dias.size();
    }
}
