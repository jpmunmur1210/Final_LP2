package predios.modelo;

import java.util.Optional;

/**
 * Modelo principal: guarda la lista de predios y sabe ordenarla y buscar en ella.
 */
public class CatalogoPredios {

    private Predio[] predios = new Predio[0];
    private ColumnaPredio columnaDeOrden;

    public void cargar(Predio[] nuevosPredios) {
        this.predios = nuevosPredios;
        this.columnaDeOrden = null;
    }

    public boolean estaVacio() {
        return predios.length == 0;
    }

    public int cantidad() {
        return predios.length;
    }

    /** Devuelve la lista tal como está ahora (la vista solo debe leerla). */
    public Predio[] predios() {
        return predios;
    }

    public Optional<ColumnaPredio> columnaDeOrden() {
        return Optional.ofNullable(columnaDeOrden);
    }

    public void ordenarPor(ColumnaPredio columna) {
        Quicksort.ordenar(predios, columna.comparador());
        columnaDeOrden = columna;
    }

    /**
     * Ordena por la columna elegida (si no lo estaba ya) y busca con búsqueda binaria
     * todos los predios que empiecen por el criterio.
     */
    public RangoCoincidencias buscar(ColumnaPredio columna, String criterio) {
        if (columnaDeOrden != columna) {
            ordenarPor(columna);
        }
        return BuscadorBinario.buscarPorPrefijo(predios, columna, criterio);
    }
}
