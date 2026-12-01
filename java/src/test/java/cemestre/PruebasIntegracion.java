
package cemestre;

import cemestre.datos.CargadorDatos;
import cemestre.estrategia.FabricaCriterios;
import cemestre.estrategia.Ordenador;
import cemestre.modelo.*;
import cemestre.observador.EstadoAplicacion;

import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Collectors;

/**
 * Integra los datos de ejemplo, Strategy y Observer
 * sin abrir una ventana.
 */
public final class PruebasIntegracion {

    private static int ok, fallos;

    private static void verificar(String nombre, boolean condicion) {

        if (condicion) {
            ok++;
            System.out.println("OK    " + nombre);
        } else {
            fallos++;
            System.out.println("FALLO " + nombre);
        }
    }

    private static List<Integer> ids(List<Combinacion> lista) {

        return lista.stream()
                .map(Combinacion::getId)
                .collect(Collectors.toList());
    }

    public static void main(String[] args) throws Exception {

        String dir = args.length == 0 ? "datos" : args[0];

        ModeloHorarios modelo = new CargadorDatos().cargar(
                Paths.get(dir, "catalogo_validado.json"),
                Paths.get(dir, "salida_prolog_ejemplo.json")
        );

        List<Combinacion> original = modelo.getCombinaciones();

        verificar(
                "cinco combinaciones",
                original.size() == 5
        );

        verificar(
                "dos validas y tres rechazadas",
                modelo.getValidas().size() == 2
                        && modelo.getRechazadas().size() == 3
        );

        Combinacion c1 = modelo.buscarPorId(1).orElseThrow();
        Combinacion c3 = modelo.buscarPorId(3).orElseThrow();

        verificar(
                "catalogo aporta nombre y horario",
                c1.getCursos().get(0).getNombre()
                        .equals("Paradigmas de programación")
                        && c1.getBloques().size() == 2
        );

        verificar(
                "razon y sugerencia de Prolog conservadas",
                !c3.isCumple()
                        && c3.getRazon() instanceof RazonBalanceCarreras
                        && c3.getSugerencia().getRetiro()
                        .orElseThrow().getCodigo().equals("MA1102")
        );

        Ordenador ordenador = new Ordenador(
                FabricaCriterios.crear("Más créditos")
        );

        List<Combinacion> ordenadas = ordenador.ordenar(original);

        verificar(
                "mas creditos: primera combinacion #3",
                ordenadas.get(0) == c3
        );

        verificar(
                "ordenamiento conserva todas las combinaciones",
                new HashSet<>(ids(ordenadas))
                        .equals(new HashSet<>(ids(original)))
                        && ordenadas.size() == original.size()
        );

        verificar(
                "orden original intacto",
                ids(original).equals(Arrays.asList(1, 2, 3, 4, 5))
        );

        EstadoAplicacion estado = new EstadoAplicacion(
                ordenador.getCriterio().getNombre()
        );

        List<Combinacion> horario = new ArrayList<>();
        List<Combinacion> resumen = new ArrayList<>();

        estado.agregarObservador(horario::add);
        estado.agregarObservador(resumen::add);

        estado.seleccionarCombinacion(ordenadas.get(0));

        verificar(
                "ambos observadores reciben el horario ordenado",
                horario.size() == 1
                        && resumen.size() == 1
                        && horario.get(0) == c3
                        && resumen.get(0) == c3
        );

        ordenador.setCriterio(
                FabricaCriterios.crear("Menos días en el TEC")
        );

        Combinacion siguiente =
                ordenador.ordenar(original).get(0);

        estado.cambiarCriterio(
                ordenador.getCriterio().getNombre(),
                siguiente
        );

        verificar(
                "cambio de Strategy y Observer sincronizados",
                horario.size() == 2
                        && resumen.size() == 2
                        && horario.get(1) == siguiente
                        && resumen.get(1) == siguiente
                        && estado.getCombinacionSeleccionada() == siguiente
                        && estado.getCriterioSeleccionado()
                        .equals("Menos días en el TEC")
        );

        estado.seleccionarCombinacion(null);

        verificar(
                "ambos observadores reciben seleccion vacia",
                horario.size() == 3
                        && resumen.size() == 3
                        && horario.get(2) == null
                        && resumen.get(2) == null
        );

        System.out.println(
                "\n" + ok + " pruebas OK, "
                        + fallos + " fallidas"
        );

        if (fallos > 0) {
            System.exit(1);
        }
    }
}
