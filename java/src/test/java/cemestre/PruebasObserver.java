
package cemestre;

import cemestre.modelo.Combinacion;
import cemestre.observador.EstadoAplicacion;
import cemestre.observador.Observador;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pruebas automatizadas del patron Observer.
 *
 * No requiere interfaz grafica ni dependencias
 * externas.
 *
 * Ejecutar:
 * java -cp out cemestre.PruebasObserver
 */
public final class PruebasObserver {

    private static int ok = 0;
    private static int fallos = 0;

    /**
     * Registra el resultado de cada prueba.
     */
    private static void verificar(
            String nombre,
            boolean condicion) {

        if (condicion) {

            ok++;

            System.out.println("OK    " + nombre);

        } else {

            fallos++;

            System.out.println("FALLO " + nombre);
        }
    }

    public static void main(String[] args) {

        EstadoAplicacion estado =
                new EstadoAplicacion(
                        "Menos días en el TEC"
                );

        // Combinaciones sinteticas para las pruebas.
        Combinacion a = new Combinacion(
                1,
                Collections.emptyList(),
                true,
                null,
                null
        );

        Combinacion b = new Combinacion(
                2,
                Collections.emptyList(),
                true,
                null,
                null
        );

        // Registro de notificaciones de cada vista.
        List<Combinacion> horario =
                new ArrayList<>();

        List<Combinacion> resumen =
                new ArrayList<>();

        Observador vista1 = horario::add;

        Observador vista2 = resumen::add;

        // PRUEBA 1: estado inicial.
        verificar(
                "estado inicial",

                estado.getCombinacionSeleccionada()
                        == null

                        && estado.getCriterioSeleccionado()
                        .equals("Menos días en el TEC")
        );

        // Registrar los observadores.
        estado.agregarObservador(vista1);
        estado.agregarObservador(vista2);

        // Intentar registrar un observador repetido.
        estado.agregarObservador(vista1);

        // PRUEBA 2: sincronizacion de observadores.
        estado.seleccionarCombinacion(a);

        verificar(
                "dos observadores reciben la misma selección",

                horario.size() == 1

                        && resumen.size() == 1

                        && horario.get(0) == a

                        && resumen.get(0) == a
        );

        // PRUEBA 3: seleccion almacenada.
        verificar(
                "selección almacenada",

                estado.getCombinacionSeleccionada() == a
        );

        // PRUEBA 4: cambio de criterio.
        estado.cambiarCriterio(
                "Más créditos",
                b
        );

        verificar(
                "cambio de criterio notifica ambas vistas",

                horario.size() == 2

                        && resumen.size() == 2

                        && horario.get(1) == b

                        && resumen.get(1) == b
        );

        // PRUEBA 5: actualizar estado.
        verificar(
                "criterio y selección almacenados",

                estado.getCriterioSeleccionado()
                        .equals("Más créditos")

                        && estado.getCombinacionSeleccionada()
                        == b
        );

        // PRUEBA 6: mismo horario, distinto criterio.
        estado.cambiarCriterio(
                "Menos huecos entre clases",
                b
        );

        verificar(
                "notifica aunque la selección sea la misma",

                horario.size() == 3

                        && resumen.size() == 3
        );

        // PRUEBA 7: seleccion vacia.
        estado.seleccionarCombinacion(null);

        verificar(
                "selección vacía limpia ambas vistas",

                horario.size() == 4

                        && resumen.size() == 4

                        && horario.get(3) == null

                        && resumen.get(3) == null
        );

        // PRUEBA 8: eliminar un observador.
        estado.eliminarObservador(vista2);

        estado.seleccionarCombinacion(a);

        verificar(
                "observador eliminado no recibe avisos",

                horario.size() == 5

                        && resumen.size() == 4
        );

        // PRUEBA 9: notificacion explicita.
        estado.notificarObservadores();

        verificar(
                "notificación explícita",

                horario.size() == 6

                        && horario.get(5) == a
        );

        // PRUEBA 10: observador nulo.
        boolean rechazo = false;

        try {

            estado.agregarObservador(null);

        } catch (NullPointerException e) {

            rechazo = true;
        }

        verificar(
                "rechaza observador nulo",
                rechazo
        );

        // PRUEBA 11: criterio nulo.
        rechazo = false;

        try {

            estado.cambiarCriterio(null, b);

        } catch (NullPointerException e) {

            rechazo = true;
        }

        verificar(
                "rechaza criterio nulo sin modificar estado",

                rechazo

                        && estado.getCombinacionSeleccionada()
                        == a
        );

        // Resumen final.
        System.out.println(
                "\n" + ok
                        + " pruebas OK, "
                        + fallos
                        + " fallidas"
        );

        if (fallos > 0) {

            System.exit(1);
        }
    }
}