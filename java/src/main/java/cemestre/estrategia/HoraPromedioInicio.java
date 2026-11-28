package cemestre.estrategia;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;

import java.util.List;

/** Primero las combinaciones cuyo promedio de hora de inicio de clases es menor (de menor a mayor). */
public class HoraPromedioInicio extends CriterioPorValor {

    public HoraPromedioInicio() { super("Hora promedio de inicio"); }

    @Override
    protected double valor(Combinacion c) {
        List<BloqueHorario> bloques = c.getBloques();
        if (bloques.isEmpty()) return 0;
        long suma = 0;
        for (BloqueHorario b : bloques) {
            suma += b.getInicioMinutos();
        }
        return (double) suma / bloques.size();
    }
}
