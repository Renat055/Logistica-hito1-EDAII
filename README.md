# Optimizador de Red Logística (Hito 1)

Aplicación de escritorio Java Swing para cargar y explorar una red logística dirigida y ponderada.

## Requisitos

- JDK 17 o superior.
- Maven 3.8 o superior (para ejecutar las pruebas y construir el proyecto).
- Conexión a internet la primera vez que Maven descargue las dependencias declaradas en `pom.xml`.

## Ejecución

Desde la carpeta que contiene `pom.xml`:

```bash
mvn clean test
mvn exec:java
```

También se puede abrir el proyecto en NetBeans o IntelliJ IDEA como proyecto Maven.

## Datos

Los archivos de ejemplo se encuentran en `data/`. La carga CSV requiere encabezados:

- `nodos.csv`: `id_nodo,nombre,tipo`
- `aristas.csv`: `origen,destino,costo_distancia,capacidad_max,activa`

Los casos de borde están en `data/casos_de_borde/`, cada uno con sus archivos `nodos.csv` y `aristas.csv`.

## Arquitectura

- `modelo/`: clases propias `Grafo`, `Nodo` y `Arista`.
- `io/`: lectura de archivos CSV/JSON mediante Gson.
- `algoritmos/Recorridos.java`: BFS, DFS, reconstrucción de ruta, componentes conexas y detección de ciclos implementados en código propio.
- `algoritmos/Mst.java`: Prim y Kruskal implementados en código propio.
- `algoritmos/Trazas.java`: generación de tablas explicativas para la interfaz.
- `ui/`: interfaz gráfica y visualización con Swing/AWT.
- `src/test/`: pruebas unitarias JUnit.

## Convención de la matriz de adyacencia

La matriz secundaria usa `0` en la diagonal y `Double.POSITIVE_INFINITY` para indicar que no existe una arista. Los costos finitos, incluido el costo `0`, representan aristas existentes. Si hay aristas paralelas activas entre el mismo par ordenado de nodos, se conserva el menor costo en la matriz.

## Librerías externas

Las únicas dependencias declaradas son:

- Gson: lectura de archivos JSON.
- JUnit Jupiter: pruebas unitarias (alcance de prueba).

Los algoritmos BFS, DFS, Prim, Kruskal, componentes conexas y detección de ciclos no se delegan a bibliotecas externas. `ArrayDeque`, `PriorityQueue`, `List`, `Map` y demás colecciones utilizadas pertenecen a la biblioteca estándar de Java.
