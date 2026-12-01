package predios.controlador;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutionException;
import javax.swing.SwingWorker;
import predios.modelo.CatalogoPredios;
import predios.modelo.ColumnaPredio;
import predios.modelo.LectorCsvPredios;
import predios.modelo.Predio;
import predios.modelo.RangoCoincidencias;
import predios.vista.VentanaPrincipal;

/**
 * Controlador: conecta la vista con el modelo. Recibe las acciones del usuario,
 * le pide el trabajo al modelo, mide el tiempo y le dice a la vista qué mostrar.
 */
public class ControladorPredios {

    private final CatalogoPredios modelo;
    private final VentanaPrincipal vista;

    public ControladorPredios(CatalogoPredios modelo, VentanaPrincipal vista) {
        this.modelo = modelo;
        this.vista = vista;
        vista.alBuscar(this::buscar);
        vista.alOrdenar(this::ordenar);
        vista.alAbrirArchivo(this::elegirYCargarArchivo);
    }

    /** Muestra la ventana y, si existe, carga el archivo indicado. */
    public void iniciar(Path archivoInicial) {
        vista.setVisible(true);
        if (Files.isReadable(archivoInicial)) {
            cargarArchivo(archivoInicial);
        } else {
            vista.mostrarEstado("No se encontró " + archivoInicial.getFileName()
                    + ". Use \"Abrir archivo...\" para cargar el listado de predios.");
        }
    }

    private void elegirYCargarArchivo() {
        vista.elegirArchivo().ifPresent(this::cargarArchivo);
    }

    private void cargarArchivo(Path archivo) {
        vista.habilitarControles(false);
        vista.mostrarEstado("Cargando " + archivo.getFileName() + "...");
        long inicio = System.nanoTime();

        new SwingWorker<Predio[], Void>() {
            @Override
            protected Predio[] doInBackground() throws IOException {
                return LectorCsvPredios.leer(archivo);
            }

            @Override
            protected void done() {
                try {
                    modelo.cargar(get());
                    vista.mostrarPredios(modelo.predios());
                    vista.mostrarTiempo(formatearTiempo(System.nanoTime() - inicio));
                    vista.mostrarEstado(String.format("%,d predios cargados de %s",
                            modelo.cantidad(), archivo.getFileName()));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    vista.mostrarError("No se pudo leer el archivo: " + e.getCause().getMessage());
                    vista.mostrarEstado("Error al cargar el archivo.");
                } finally {
                    vista.habilitarControles(true);
                }
            }
        }.execute();
    }

    private void ordenar() {
        if (!hayDatos()) {
            return;
        }
        ColumnaPredio columna = vista.columnaSeleccionada();
        long inicio = System.nanoTime();
        modelo.ordenarPor(columna);
        long duracion = System.nanoTime() - inicio;

        vista.mostrarPredios(modelo.predios());
        vista.mostrarTiempo(formatearTiempo(duracion));
        vista.mostrarEstado(String.format("%,d predios ordenados por %s con Quicksort en %s ms",
                modelo.cantidad(), columna, milisegundos(duracion)));
    }

    private void buscar() {
        if (!hayDatos()) {
            return;
        }
        String criterio = vista.criterio();
        if (criterio.isEmpty()) {
            vista.mostrarAviso("Digite el texto (o el comienzo del texto) que desea buscar.");
            return;
        }
        ColumnaPredio columna = vista.columnaSeleccionada();
        boolean yaEstabaOrdenada = modelo.columnaDeOrden().filter(columna::equals).isPresent();

        long inicio = System.nanoTime();
        RangoCoincidencias coincidencias = modelo.buscar(columna, criterio);   // ordena + búsqueda binaria
        long duracion = System.nanoTime() - inicio;

        if (!yaEstabaOrdenada) {
            vista.mostrarPredios(modelo.predios());
        }
        vista.seleccionarFilas(coincidencias.desde(), coincidencias.hasta());
        vista.mostrarTiempo(formatearTiempo(duracion));
        vista.mostrarEstado(describirBusqueda(columna, criterio, coincidencias, yaEstabaOrdenada, duracion));
    }

    private String describirBusqueda(ColumnaPredio columna, String criterio, RangoCoincidencias coincidencias,
                                     boolean yaEstabaOrdenada, long duracion) {
        String orden = yaEstabaOrdenada ? "lista ya ordenada por esa columna" : "ordenada con Quicksort antes de buscar";
        String resultado = coincidencias.estaVacio()
                ? "Sin coincidencias"
                : String.format("%,d coincidencias seleccionadas", coincidencias.cantidad());
        return String.format("%s en %s que empiezan por \"%s\" | %s | tiempo total: %s ms",
                resultado, columna, criterio, orden, milisegundos(duracion));
    }

    private boolean hayDatos() {
        if (modelo.estaVacio()) {
            vista.mostrarAviso("Primero cargue el archivo de predios.");
            return false;
        }
        return true;
    }

    /** Formato hh:mm:ss.mmm, igual al del ejemplo de la guía. */
    static String formatearTiempo(long nanosegundos) {
        long totalMs = nanosegundos / 1_000_000;
        return String.format("%02d:%02d:%02d.%03d",
                totalMs / 3_600_000, (totalMs / 60_000) % 60, (totalMs / 1000) % 60, totalMs % 1000);
    }

    private static String milisegundos(long nanosegundos) {
        return String.format("%.3f", nanosegundos / 1_000_000.0);
    }
}
