package cemestre.estrategia;

import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import cemestre.modelo.DiaSemana;

import java.util.EnumSet;
import java.util.Set;

/** Primero las combinaciones que obligan a ir menos días distintos al TEC. */
public class MenosDiasEnTec extends CriterioPorValor {

    public MenosDiasEnTec() { super("Menos días en el TEC"); }

    @Override
    protected double valor(Combinacion c) {
        Set<DiaSemana> dias = EnumSet.noneOf(DiaSemana.class);
        for (BloqueHorario b : c.getBloques()) {
            dias.add(b.getDia());
        }
        return dias.size();
    }
}
