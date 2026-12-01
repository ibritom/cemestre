
#!/usr/bin/env bash

set -euo pipefail

cd "$(dirname "$0")"

# Verificar las herramientas necesarias.

for herramienta in java javac jar; do

    command -v "$herramienta" >/dev/null || {

        echo "Falta $herramienta. Instale JDK 11 o superior." >&2

        exit 1
    }

done

# Directorio temporal para evitar clases antiguas
# sin borrar archivos del usuario.

build=$(mktemp -d)

trap 'rm -rf -- "$build"' EXIT

mkdir -p "$build/clases"

# Obtener todos los archivos fuente.

mapfile -d '' -t fuentes < <(
    find src/main/java src/test/java -name '*.java' -print0
)

# Compilar el proyecto.

javac --release 11 -encoding UTF-8 \
    -d "$build/clases" "${fuentes[@]}"

# Ejecutar las pruebas de carga de datos.

java -cp "$build/clases" cemestre.PruebasCargaDatos datos

# Ejecutar las pruebas de Strategy.

java -cp "$build/clases" cemestre.PruebasEstrategia

# Ejecutar las pruebas de Observer.

java -cp "$build/clases" cemestre.PruebasObserver

# Ejecutar las pruebas de integracion.

java -cp "$build/clases" cemestre.PruebasIntegracion datos

# Ejecutar las pruebas del controlador.

java -cp "$build/clases" cemestre.PruebasControlador datos

# Generar el ejecutable JAR.

jar cfe "$build/cemestre.jar" \
    cemestre.Main -C "$build/clases" .

cp "$build/cemestre.jar" cemestre.jar

printf '\nJAR generado: cemestre.jar\n'

printf 'Ejecutar: java -jar cemestre.jar [catalogo.json salida_prolog.json]\n'
