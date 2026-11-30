package cemestre.estrategia;

import java.util.List;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import cemestre.modelo.DiaSemana;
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
        int total = 0;
        DiaSemana diaActual = null;
        int finMaximo = 0;
        for (BloqueHorario b : c.getBloques()) {
            if (b.getDia() != diaActual) {
                diaActual = b.getDia();
                finMaximo = b.getFinMinutos();
                continue;
            }
            if (b.getInicioMinutos() > finMaximo) {
                total += b.getInicioMinutos() - finMaximo;
            }
            finMaximo = Math.max(finMaximo, b.getFinMinutos());
        }
        return total;
    }
}
