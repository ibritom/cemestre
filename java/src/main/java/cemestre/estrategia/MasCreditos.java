package cemestre.estrategia;

import cemestre.modelo.Combinacion;

/** Criterio elegido por el grupo: primero las combinaciones con más créditos. */
public class MasCreditos extends CriterioPorValor {

    public MasCreditos() { super("Más créditos"); }

    @Override
    protected double valor(Combinacion c) { return c.getCreditosTotales(); }

    @Override
    protected boolean mayorPrimero() { return true; }
}
