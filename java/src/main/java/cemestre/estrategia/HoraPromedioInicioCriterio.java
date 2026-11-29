package cemestre.estrategia;

import java.util.List;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import java.util.ArrayList;

public class HoraPromedioInicioCriterio implements Ordenamiento {
    @Override
    public String getNombre() {
        return "Hora promedio de inicio";
    }

    @Override
    public List<Combinacion> ordenar(List<Combinacion> lista) {
        List<Combinacion> copia = new ArrayList<>(lista);
        copia.sort((a, b) -> Double.compare(promedioInicio(a), promedioInicio(b)));
        return copia;
    }

    private static double promedioInicio(Combinacion c) {
        List<BloqueHorario> bloques = c.getBloques();
        if (bloques.isEmpty()) {
            return 0;
        }
        double suma = 0;
        for (BloqueHorario b : bloques) {
            suma += b.getInicioMinutos();
        }
        return suma / bloques.size();
    }
}
