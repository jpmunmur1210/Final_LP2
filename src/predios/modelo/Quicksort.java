package predios.modelo;

import java.util.Comparator;

/**
 * Ordenamiento rápido (Quicksort) con partición de Hoare y pivote como mediana de tres.
 * <ul>
 *   <li>Recursión solo sobre la parte más pequeña: la pila crece como máximo O(log n).</li>
 *   <li>Los tramos pequeños se terminan con inserción.</li>
 *   <li>Tolera muchos valores repetidos (hay predios con el mismo NPN).</li>
 * </ul>
 */
public final class Quicksort {

    private static final int TAMANO_MINIMO = 16;

    private Quicksort() {
    }

    public static <T> void ordenar(T[] datos, Comparator<? super T> comparador) {
        ordenar(datos, 0, datos.length - 1, comparador);
    }

    private static <T> void ordenar(T[] datos, int bajo, int alto, Comparator<? super T> comparador) {
        while (alto - bajo + 1 > TAMANO_MINIMO) {
            int corte = particionar(datos, bajo, alto, comparador);
            if (corte - bajo < alto - corte) {
                ordenar(datos, bajo, corte, comparador);
                bajo = corte + 1;
            } else {
                ordenar(datos, corte + 1, alto, comparador);
                alto = corte;
            }
        }
        ordenarPorInsercion(datos, bajo, alto, comparador);
    }

    /** Devuelve j tal que [bajo..j] <= pivote <= [j+1..alto]. */
    private static <T> int particionar(T[] datos, int bajo, int alto, Comparator<? super T> comparador) {
        int medio = bajo + (alto - bajo) / 2;
        T pivote = medianaDeTres(datos, bajo, medio, alto, comparador);
        int i = bajo - 1;
        int j = alto + 1;
        while (true) {
            do {
                i++;
            } while (comparador.compare(datos[i], pivote) < 0);
            do {
                j--;
            } while (comparador.compare(datos[j], pivote) > 0);
            if (i >= j) {
                return j;
            }
            intercambiar(datos, i, j);
        }
    }

    /** Deja ordenados los tres índices y devuelve el valor central. */
    private static <T> T medianaDeTres(T[] datos, int a, int b, int c, Comparator<? super T> comparador) {
        if (comparador.compare(datos[b], datos[a]) < 0) {
            intercambiar(datos, a, b);
        }
        if (comparador.compare(datos[c], datos[a]) < 0) {
            intercambiar(datos, a, c);
        }
        if (comparador.compare(datos[c], datos[b]) < 0) {
            intercambiar(datos, b, c);
        }
        return datos[b];
    }

    private static <T> void ordenarPorInsercion(T[] datos, int bajo, int alto, Comparator<? super T> comparador) {
        for (int i = bajo + 1; i <= alto; i++) {
            T actual = datos[i];
            int j = i - 1;
            while (j >= bajo && comparador.compare(datos[j], actual) > 0) {
                datos[j + 1] = datos[j];
                j--;
            }
            datos[j + 1] = actual;
        }
    }

    private static <T> void intercambiar(T[] datos, int i, int j) {
        T temporal = datos[i];
        datos[i] = datos[j];
        datos[j] = temporal;
    }
}
