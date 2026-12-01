
# CEmestre — Etapa 4: Java

Aplicación de escritorio que permite explorar y ordenar las combinaciones de horarios evaluadas por Prolog.

Integra datos del catálogo validado en C con el resultado de la etapa lógica; no genera combinaciones ni vuelve a evaluar requisitos, choques o políticas.

## Requisitos

- JDK 11 o superior (incluye java, javac y jar).
- Entorno gráfico compatible con Swing.
- Git Bash para ejecutar compilar.sh.
- Maven es opcional.
- No se requieren bibliotecas externas para ejecutar la aplicación.

## Compilación y ejecución

Desde esta carpeta (Java):

```bash
bash compilar.sh
java -jar cemestre.jar
```

El script compila las fuentes, ejecuta las pruebas y genera el JAR.

En un entorno sin pantalla, PruebasControlador se omite explícitamente; debe ejecutarse después en un entorno gráfico.

### Alternativa con Maven

Requiere Maven instalado y acceso a los plugins.

```bash
mvn clean package
java -jar target/cemestre.jar
```

Las pruebas son clases con main, no pruebas JUnit. El comando mvn package solo compila y empaqueta.

Para ejecutar las pruebas, utilizar el script o los comandos de la sección Pruebas.

## Entradas e integración de las etapas

### Etapa 1: C

Genera catalogo_validado.json, con cursos, créditos, grupos y horarios.

### Etapa 2: Racket

Genera combinaciones a partir del catálogo y sus restricciones.

### Etapa 3: Prolog

Evalúa las combinaciones y exporta su cumplimiento, razones y sugerencias en formato JSON.

### Etapa 4: Java

Unifica el catálogo de C y el resultado de Prolog a partir del código y número de grupo de cada curso.

Los archivos de ejemplo son:

- datos/catalogo_validado.json
- datos/salida_prolog_ejemplo.json

Se incluyen cinco combinaciones de demostración:

- Dos combinaciones válidas.
- Tres combinaciones rechazadas.

Estas combinaciones no representan necesariamente las políticas finales de Prolog.

Para utilizar resultados nuevos de las etapas anteriores, proporcionar ambos archivos de la misma ejecución:

```bash
java -jar cemestre.jar "ruta/catalogo_validado.json" "ruta/salida_prolog.json"
```

Con cero argumentos se utilizan los ejemplos. Con dos argumentos se utilizan las rutas especificadas.

Las rutas relativas se resuelven desde el directorio actual.

Los archivos JSON se mantienen externos al JAR.

Un error de carga se informa por consola y, si hay entorno gráfico, mediante un cuadro de diálogo.

## Manual de usuario

1. Ejecutar la aplicación.
2. Seleccionar una combinación de la lista.
3. Consultar su horario semanal y resumen de créditos.
4. Elegir un criterio de ordenamiento.
5. Filtrar todas las combinaciones, las válidas o las rechazadas.
6. Consultar la razón de rechazo y sugerencia cuando corresponda.

### Criterios de ordenamiento

- Menor cantidad de días en el TEC.
- Menor tiempo de huecos entre clases.
- Menor hora promedio de inicio.
- Mayor cantidad de créditos.

Al cambiar el criterio o la selección se sincronizan ambas vistas mediante Observer.

Si el filtro queda vacío, se limpian ambas vistas.

## Arquitectura

| Paquete | Responsabilidad |
|---|---|
| cemestre.modelo | Objetos del dominio, combinaciones y jerarquía de razones de rechazo. |
| cemestre.datos | Parser JSON, Adapter y fachada de carga. |
| cemestre.estrategia | Strategy y fábrica de criterios. |
| cemestre.vista | Ventana Swing, horario y resumen de créditos. |
| cemestre.observador | Contratos Observer y estado observable. |
| cemestre.controlador | Coordinación del modelo, estrategias y vistas. |

## Patrones de diseño

### Adapter

Traduce las representaciones externas de C y Prolog al modelo orientado a objetos de Java.

Permite que la aplicación utilice los datos de las etapas anteriores sin depender directamente de sus estructuras internas.

### Strategy

Permite cambiar el algoritmo de ordenamiento durante la ejecución.

Cada criterio implementa una interfaz común, lo que permite seleccionar diferentes algoritmos sin modificar el controlador.

### Observer

Registra el horario y el resumen de créditos en EstadoAplicacion, sin que este conozca las clases Swing concretas.

Cuando se modifica la combinación seleccionada o el criterio de ordenamiento, se notifican automáticamente los observadores registrados.

Las principales clases e interfaces involucradas son:

- Observador.
- Observable.
- EstadoAplicacion.
- ObservadorVista.
- PanelHorario.
- PanelResumenCreditos.
- ControladorPrincipal.

El patrón mantiene sincronizadas las dos vistas y evita el acoplamiento directo entre el estado de la aplicación y la interfaz gráfica.

## Pruebas

Después de ejecutar bash compilar.sh, las pruebas pueden repetirse individualmente:

```bash
java -cp cemestre.jar cemestre.PruebasCargaDatos datos
java -cp cemestre.jar cemestre.PruebasEstrategia
java -cp cemestre.jar cemestre.PruebasObserver
java -cp cemestre.jar cemestre.PruebasIntegracion datos
java -cp cemestre.jar cemestre.PruebasControlador datos
```

| Prueba | Casos esperados |
|---|---:|
| Carga de datos | 36 |
| Strategy | 15 |
| Observer | 11 |
| Integración | 10 |
| Controlador Swing | 12 |
| Total | 84 |

Las pruebas de datos e integración utilizan los archivos JSON de ejemplo y esperan sus valores concretos.

Las pruebas del controlador verifican:

- Selección inicial.
- Selección manual.
- Ordenamiento dinámico.
- Filtro de combinaciones válidas.
- Filtro de combinaciones rechazadas.
- Visualización de razones de rechazo.
- Sincronización de las vistas.
- Limpieza de la selección.
- Filtros sin resultados.
- Modelo sin combinaciones.

Estas pruebas requieren un entorno gráfico.

La comprobación de extremo a extremo con nuevos resultados de C, Racket y Prolog debe realizarse aparte, debido a que las pruebas Java no ejecutan esas etapas.

## Aportes por integrante

| Persona | Aporte |
|---|---|
| A | Modelo y carga/adaptación de datos. |
| B | Criterios de ordenamiento y pruebas de Strategy. |
| C | Interfaz gráfica, horario semanal y resumen de créditos. |
| D | Observer, controlador, integración, ajustes de compatibilidad, pruebas, empaquetado y README. |

## Limitaciones conocidas

- Se necesita el catálogo de C correspondiente al resultado de Prolog, debido a que este solo incluye código y grupo para cada curso.
- No se modifican las decisiones de las etapas anteriores ni se crean combinaciones nuevas.
- La aplicación requiere un entorno gráfico.
- El script puede compilar sin pantalla, pero no validar el controlador Swing en ese caso.
- Las pruebas automáticas no sustituyen la inspección visual del horario ni la defensa en vivo con parámetros nuevos.
