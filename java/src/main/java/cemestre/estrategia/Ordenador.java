package cemestre.estrategia;

import cemestre.modelo.Combinacion;

import java.util.List;

/** Contexto del Strategy: usa el criterio activo y permite cambiarlo mientras el programa corre. */
public class Ordenador {
    private CriterioOrden criterio;

    public Ordenador(CriterioOrden criterioInicial) {
        setCriterio(criterioInicial);
    }

    public CriterioOrden getCriterio() { return criterio; }

    public void setCriterio(CriterioOrden criterio) {
        if (criterio == null) {
            throw new IllegalArgumentException("El criterio no puede ser nulo");
        }
        this.criterio = criterio;
    }

    public List<Combinacion> ordenar(List<Combinacion> combinaciones) {
        return criterio.ordenar(combinaciones);
    }
}
