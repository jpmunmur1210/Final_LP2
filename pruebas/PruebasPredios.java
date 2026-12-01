import java.nio.file.Path;
import java.util.Random;
import predios.modelo.*;

/** Verifica Quicksort y la búsqueda binaria contra una búsqueda lineal. Uso: java ... PruebasPredios predios.csv */
public class PruebasPredios {

    public static void main(String[] args) throws Exception {
        Predio[] datos = LectorCsvPredios.leer(Path.of(args[0]));
        System.out.println("Filas leídas: " + datos.length);
        verificar(datos.length == 50_000, "se esperaban 50.000 filas");

        Random azar = new Random(7);
        for (ColumnaPredio columna : ColumnaPredio.values()) {
            CatalogoPredios catalogo = new CatalogoPredios();
            Predio[] copia = datos.clone();
            // Se desordena para que el Quicksort trabaje de verdad
            for (int i = copia.length - 1; i > 0; i--) {
                int j = azar.nextInt(i + 1);
                Predio t = copia[i]; copia[i] = copia[j]; copia[j] = t;
            }
            catalogo.cargar(copia);

            long inicio = System.nanoTime();
            catalogo.ordenarPor(columna);
            double msOrden = (System.nanoTime() - inicio) / 1e6;
            Predio[] orden = catalogo.predios();
            for (int i = 1; i < orden.length; i++) {
                verificar(columna.comparador().compare(orden[i - 1], orden[i]) <= 0, "orden roto en " + columna);
            }

            int pruebas = 0;
            double msBusqueda = 0;
            for (int k = 0; k < 300; k++) {
                String valor = columna.valorDe(orden[azar.nextInt(orden.length)]);
                int largo = 1 + azar.nextInt(Math.max(1, valor.length()));
                String criterio = valor.substring(0, Math.min(largo, valor.length()));
                if (k % 3 == 0) criterio = criterio.toLowerCase();
                long ini = System.nanoTime();
                RangoCoincidencias r = catalogo.buscar(columna, criterio);
                msBusqueda += (System.nanoTime() - ini) / 1e6;

                int esperadas = 0;
                for (Predio p : orden) {
                    if (columna.valorDe(p).regionMatches(true, 0, criterio, 0, criterio.length())
                            && columna.valorDe(p).length() >= criterio.length()) esperadas++;
                }
                verificar(r.cantidad() == esperadas,
                        columna + " '" + criterio + "': binaria=" + r.cantidad() + " lineal=" + esperadas);
                for (int i = r.desde(); i < r.hasta(); i++) {
                    verificar(columna.valorDe(orden[i]).regionMatches(true, 0, criterio, 0, criterio.length()), "fila fuera del criterio");
                }
                pruebas++;
            }
            verificar(catalogo.buscar(columna, "ZZZZ_NO_EXISTE").estaVacio(), "debía estar vacío");
            System.out.printf("%-10s OK  orden: %.1f ms | %d búsquedas verificadas, promedio %.4f ms%n",
                    columna, msOrden, pruebas, msBusqueda / pruebas);
        }
        System.out.println("TODAS LAS PRUEBAS PASARON");
    }

    private static void verificar(boolean condicion, String mensaje) {
        if (!condicion) throw new AssertionError(mensaje);
    }
}
