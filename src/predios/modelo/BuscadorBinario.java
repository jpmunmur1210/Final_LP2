package predios.modelo;

/**
 * Búsqueda binaria de todos los predios cuyo valor <b>empieza por</b> el criterio digitado
 * (sin distinguir mayúsculas). La lista debe estar ordenada por la misma columna.
 * <p>
 * Se hacen dos búsquedas binarias, una para el primer elemento que cumple y otra
 * para el primero que ya no cumple, así no hay que recorrer los resultados: O(log n).
 */
public final class BuscadorBinario {

    private BuscadorBinario() {
    }

    public static RangoCoincidencias buscarPorPrefijo(Predio[] ordenados, ColumnaPredio columna, String prefijo) {
        int desde = primerIndiceDonde(ordenados, columna, prefijo, false);
        int hasta = primerIndiceDonde(ordenados, columna, prefijo, true);
        return desde < hasta ? new RangoCoincidencias(desde, hasta) : RangoCoincidencias.VACIO;
    }

    /**
     * Primer índice cuyo valor es mayor o igual al prefijo ({@code estrictamente = false})
     * o estrictamente mayor que todo lo que empieza por el prefijo ({@code estrictamente = true}).
     */
    private static int primerIndiceDonde(Predio[] datos, ColumnaPredio columna, String prefijo, boolean estrictamente) {
        int bajo = 0;
        int alto = datos.length;
        while (bajo < alto) {
            int medio = bajo + (alto - bajo) / 2;
            int comparacion = compararConPrefijo(columna.valorDe(datos[medio]), prefijo);
            boolean hayQueIrALaDerecha = estrictamente ? comparacion <= 0 : comparacion < 0;
            if (hayQueIrALaDerecha) {
                bajo = medio + 1;
            } else {
                alto = medio;
            }
        }
        return bajo;
    }

    /**
     * Compara solo los primeros caracteres del texto contra el prefijo.
     * Devuelve 0 si el texto empieza por el prefijo. Usa la misma normalización de
     * mayúsculas que {@link String#compareToIgnoreCase}, para ser coherente con el orden.
     */
    static int compararConPrefijo(String texto, String prefijo) {
        int limite = Math.min(texto.length(), prefijo.length());
        for (int i = 0; i < limite; i++) {
            char a = normalizar(texto.charAt(i));
            char b = normalizar(prefijo.charAt(i));
            if (a != b) {
                return a - b;
            }
        }
        return texto.length() < prefijo.length() ? -1 : 0;
    }

    private static char normalizar(char c) {
        return Character.toLowerCase(Character.toUpperCase(c));
    }
}
