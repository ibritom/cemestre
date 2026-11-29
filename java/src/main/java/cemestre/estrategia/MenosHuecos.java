package cemestre.estrategia;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import cemestre.modelo.DiaSemana;

/**
 * Primero las combinaciones con menos tiempo libre entre clases de un mismo día.
 * El valor es la suma, en minutos, de los espacios vacíos entre bloques consecutivos del día;
 * un día con un solo bloque no tiene huecos y los bloques solapados no suman nada.
 */
public class MenosHuecos extends CriterioPorValor {

    public MenosHuecos() { super("Menos huecos entre clases"); }

    @Override
    protected double valor(Combinacion c) {
        int total = 0;
        DiaSemana diaActual = null;
        int finMaximo = 0;
        for (BloqueHorario b : c.getBloques()) { // vienen ordenados por día y hora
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
