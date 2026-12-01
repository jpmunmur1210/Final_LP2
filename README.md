# Ordenamiento de Predios (Java Swing, MVC)

## Cómo ejecutarlo
Requiere JDK 17 o superior (probado con 21). Con `predios.csv` en la carpeta del proyecto:

- Windows: doble clic en `ejecutar.bat`
- Linux/Mac: `./ejecutar.sh`
- NetBeans/IntelliJ/Eclipse: crear proyecto Java, copiar la carpeta `src` y ejecutar `predios.Main`
  (el `predios.csv` debe estar en la carpeta desde donde se lanza; si no, use el botón **Abrir archivo...**).

## Estructura (MVC)
| Capa | Clase | Responsabilidad |
|---|---|---|
| Modelo | `Predio` | Datos de una fila (id, npn, municipio, dirección, ficha) |
| Modelo | `ColumnaPredio` | Columnas ordenables/buscables y su comparador |
| Modelo | `Quicksort` | Ordenamiento rápido (Hoare + mediana de tres) |
| Modelo | `BuscadorBinario` | Búsqueda binaria por prefijo (límite inferior y superior) |
| Modelo | `LectorCsvPredios` | Lectura del archivo (maneja direcciones con comas) |
| Modelo | `CatalogoPredios` | Lista de predios; ordena y busca |
| Vista | `VentanaPrincipal`, `PrediosTableModel`, `IconoLupa` | Interfaz Swing, sin lógica |
| Controlador | `ControladorPredios` | Une vista y modelo, mide tiempos |

## Funcionamiento
1. Elegir la columna en la lista desplegable (NPN, Municipio, Dirección, Ficha).
2. Escribir el criterio (completo o solo el comienzo) y pulsar la lupa o Enter.
3. La aplicación ordena la lista por esa columna con Quicksort (si no lo estaba ya),
   busca con búsqueda binaria y **selecciona todas las filas** que empiezan por el criterio.
4. El tiempo total (orden + búsqueda) se muestra arriba, formato `hh:mm:ss.mmm`,
   y en la barra inferior con decimales de milisegundo.
5. El botón **Ordenar** ordena por la columna elegida sin buscar.

La columna `#` es el número de fila original del archivo.

## Pruebas
`pruebas/PruebasPredios.java` compara Quicksort y la búsqueda binaria con una búsqueda lineal
(300 criterios aleatorios por columna).
