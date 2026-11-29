package cemestre;

import cemestre.estrategia.CriterioOrden;
import cemestre.estrategia.FabricaCriterios;
import cemestre.estrategia.HoraPromedioInicio;
import cemestre.estrategia.MasCreditos;
import cemestre.estrategia.MenosDiasEnTec;
import cemestre.estrategia.MenosHuecos;
import cemestre.estrategia.Ordenador;
import cemestre.modelo.BloqueHorario;
import cemestre.modelo.Combinacion;
import cemestre.modelo.Curso;
import cemestre.modelo.CursoGrupo;
import cemestre.modelo.DiaSemana;
import cemestre.modelo.Grupo;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/** Pruebas de los criterios de ordenamiento. Uso: java -cp out cemestre.PruebasEstrategia */
public class PruebasEstrategia {
    private static int ok = 0, fallos = 0;

    private static void verificar(String nombre, boolean condicion) {
        if (condicion) { ok++; System.out.println("OK    " + nombre); }
        else { fallos++; System.out.println("FALLO " + nombre); }
    }

    private static BloqueHorario b(DiaSemana d, int hIni, int mIni, int hFin, int mFin) {
        return new BloqueHorario(d, hIni * 60 + mIni, hFin * 60 + mFin);
    }

    private static CursoGrupo cg(String codigo, int creditos, BloqueHorario... bloques) {
        Curso curso = new Curso(codigo, "Curso " + codigo, creditos);
        Grupo g = new Grupo(1, new ArrayList<String>(), Arrays.asList(bloques));
        curso.agregarGrupo(g);
        return new CursoGrupo(curso, g);
    }

    private static Combinacion comb(int id, CursoGrupo... cursos) {
        return new Combinacion(id, Arrays.asList(cursos), true, null, null);
    }

    private static List<Integer> ids(List<Combinacion> l) {
        List<Integer> r = new ArrayList<>();
        for (Combinacion c : l) r.add(c.getId());
        return r;
    }

    public static void main(String[] args) {
        // --- Menos días ---
        Combinacion dosDias = comb(1, cg("A", 3, b(DiaSemana.LUNES, 7, 0, 9, 0), b(DiaSemana.MIERCOLES, 7, 0, 9, 0)));
        Combinacion tresDias = comb(2, cg("B", 3, b(DiaSemana.LUNES, 7, 0, 9, 0), b(DiaSemana.MARTES, 7, 0, 9, 0),
                b(DiaSemana.JUEVES, 7, 0, 9, 0)));
        Combinacion unDia = comb(3, cg("C", 3, b(DiaSemana.VIERNES, 7, 0, 9, 0)));
        CriterioOrden dias = new MenosDiasEnTec();
        verificar("menos días: 1 día, 2 días, 3 días",
                ids(dias.ordenar(Arrays.asList(tresDias, dosDias, unDia))).equals(Arrays.asList(3, 1, 2)));
        Combinacion mismoDiaDosCursos = comb(4, cg("D", 3, b(DiaSemana.LUNES, 7, 0, 9, 0)),
                cg("E", 3, b(DiaSemana.LUNES, 9, 0, 11, 0)));
        verificar("menos días: dos bloques el mismo día cuentan un día",
                ids(dias.ordenar(Arrays.asList(dosDias, mismoDiaDosCursos))).equals(Arrays.asList(4, 1)));

        // --- Menos huecos ---
        Combinacion sinHueco = comb(5, cg("F", 3, b(DiaSemana.LUNES, 7, 0, 9, 0)), cg("G", 3, b(DiaSemana.LUNES, 9, 0, 11, 0)));
        Combinacion hueco2h = comb(6, cg("H", 3, b(DiaSemana.LUNES, 7, 0, 9, 0)), cg("I", 3, b(DiaSemana.LUNES, 11, 0, 13, 0)));
        Combinacion hueco30 = comb(7, cg("J", 3, b(DiaSemana.LUNES, 7, 0, 9, 0)), cg("K", 3, b(DiaSemana.LUNES, 9, 30, 11, 0)));
        CriterioOrden huecos = new MenosHuecos();
        verificar("menos huecos: 0 min, 30 min, 120 min",
                ids(huecos.ordenar(Arrays.asList(hueco2h, hueco30, sinHueco))).equals(Arrays.asList(5, 7, 6)));
        Combinacion otrosDias = comb(8, cg("L", 3, b(DiaSemana.LUNES, 7, 0, 9, 0)), cg("M", 3, b(DiaSemana.MARTES, 15, 0, 17, 0)));
        verificar("menos huecos: clases en días distintos no generan hueco",
                ids(huecos.ordenar(Arrays.asList(hueco30, otrosDias))).equals(Arrays.asList(8, 7)));
        Combinacion solapadas = comb(9, cg("N", 3, b(DiaSemana.LUNES, 7, 0, 10, 0)), cg("O", 3, b(DiaSemana.LUNES, 8, 0, 9, 0)),
                cg("P", 3, b(DiaSemana.LUNES, 10, 0, 11, 0)));
        verificar("menos huecos: bloques solapados no restan ni suman",
                ids(huecos.ordenar(Arrays.asList(hueco30, solapadas))).equals(Arrays.asList(9, 7)));

        // --- Hora promedio de inicio ---
        Combinacion temprano = comb(10, cg("Q", 3, b(DiaSemana.LUNES, 7, 0, 9, 0), b(DiaSemana.MIERCOLES, 7, 30, 9, 30)));
        Combinacion tarde = comb(11, cg("R", 3, b(DiaSemana.LUNES, 13, 0, 15, 0), b(DiaSemana.MIERCOLES, 15, 0, 17, 0)));
        Combinacion medio = comb(12, cg("S", 3, b(DiaSemana.LUNES, 7, 0, 9, 0), b(DiaSemana.MIERCOLES, 13, 0, 15, 0)));
        CriterioOrden hora = new HoraPromedioInicio();
        verificar("hora promedio: de menor a mayor",
                ids(hora.ordenar(Arrays.asList(tarde, medio, temprano))).equals(Arrays.asList(10, 12, 11)));

        // --- Más créditos ---
        Combinacion c3 = comb(13, cg("T", 3, b(DiaSemana.LUNES, 7, 0, 9, 0)));
        Combinacion c7 = comb(14, cg("U", 4, b(DiaSemana.MARTES, 7, 0, 9, 0)), cg("V", 3, b(DiaSemana.JUEVES, 7, 0, 9, 0)));
        Combinacion c4 = comb(15, cg("W", 4, b(DiaSemana.VIERNES, 7, 0, 9, 0)));
        CriterioOrden creditos = new MasCreditos();
        verificar("más créditos: de mayor a menor",
                ids(creditos.ordenar(Arrays.asList(c3, c4, c7))).equals(Arrays.asList(14, 15, 13)));

        // --- Propiedades generales ---
        List<Combinacion> original = new ArrayList<>(Arrays.asList(tresDias, dosDias, unDia));
        List<Combinacion> copia = new ArrayList<>(original);
        dias.ordenar(original);
        verificar("no modifica la lista recibida", original.equals(copia));

        Combinacion empateA = comb(20, cg("X", 3, b(DiaSemana.LUNES, 7, 0, 9, 0)));
        Combinacion empateB = comb(21, cg("Y", 3, b(DiaSemana.MARTES, 7, 0, 9, 0)));
        verificar("empates conservan el orden original (estable)",
                ids(dias.ordenar(Arrays.asList(empateB, empateA))).equals(Arrays.asList(21, 20))
                        && ids(dias.ordenar(Arrays.asList(empateA, empateB))).equals(Arrays.asList(20, 21)));

        verificar("lista vacía devuelve lista vacía", dias.ordenar(Collections.<Combinacion>emptyList()).isEmpty());

        // --- Contexto: intercambio en ejecución ---
        Ordenador ordenador = new Ordenador(dias);
        List<Combinacion> entrada = Arrays.asList(c3, c7, c4);
        List<Integer> porDias = ids(ordenador.ordenar(entrada));
        ordenador.setCriterio(creditos);
        List<Integer> porCreditos = ids(ordenador.ordenar(entrada));
        verificar("el Ordenador cambia de criterio en ejecución",
                porCreditos.equals(Arrays.asList(14, 15, 13)) && !porDias.equals(porCreditos)
                        && ordenador.getCriterio() == creditos);
        boolean lanza = false;
        try { ordenador.setCriterio(null); } catch (IllegalArgumentException e) { lanza = true; }
        verificar("criterio nulo es rechazado", lanza);

        // --- Fábrica ---
        List<CriterioOrden> todos = FabricaCriterios.crearTodos();
        verificar("la fábrica entrega 4 criterios con nombres distintos",
                todos.size() == 4 && new java.util.HashSet<>(FabricaCriterios.nombres()).size() == 4);
        verificar("la fábrica crea por nombre", FabricaCriterios.crear("Más créditos") instanceof MasCreditos);
        lanza = false;
        try { FabricaCriterios.crear("no existe"); } catch (IllegalArgumentException e) { lanza = true; }
        verificar("nombre desconocido lanza excepción", lanza);

        System.out.println("\n" + ok + " pruebas OK, " + fallos + " fallidas");
        if (fallos > 0) System.exit(1);
    }
}
