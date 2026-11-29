package cemestre.estrategia;

import java.util.List;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import java.util.ArrayList;

public class MenosHuecosCriterio implements Ordenamiento {
    @Override
    public String getNombre() {
        return "Menos huecos";
    }

    @Override
    public List<Combinacion> ordenar(List<Combinacion> lista) {
        List<Combinacion> copia = new ArrayList<>(lista);
        copia.sort((a, b) -> Integer.compare(minutosDeHuecos(a), minutosDeHuecos(b)));
        return copia;
    }

    private static int minutosDeHuecos(Combinacion c) {
        List<BloqueHorario> bloques = c.getBloques();
        int total = 0;
        for (int i = 1; i < bloques.size(); i++) {
            BloqueHorario anterior = bloques.get(i - 1);
            BloqueHorario actual = bloques.get(i);
            if (anterior.getDia() == actual.getDia()) {
                total += Math.max(0, actual.getInicioMinutos() - anterior.getFinMinutos());
            }
        }
        return total;
    }
}
