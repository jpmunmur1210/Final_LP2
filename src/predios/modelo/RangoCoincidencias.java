package predios.modelo;

/**
 * Resultado de una búsqueda: como la lista está ordenada, todas las coincidencias
 * son filas consecutivas, desde {@code desde} (incluida) hasta {@code hasta} (excluida).
 */
public record RangoCoincidencias(int desde, int hasta) {

    public static final RangoCoincidencias VACIO = new RangoCoincidencias(0, 0);

    public int cantidad() {
        return hasta - desde;
    }

    public boolean estaVacio() {
        return cantidad() == 0;
    }
}
