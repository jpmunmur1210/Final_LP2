package predios.modelo;

import java.util.Comparator;
import java.util.function.Function;

/**
 * Columnas del archivo por las que se puede ordenar y buscar.
 * Cada columna sabe extraer su valor de un {@link Predio} y construir su comparador.
 */
public enum ColumnaPredio {
    NPN("NPN", Predio::npn),
    MUNICIPIO("Municipio", Predio::municipio),
    DIRECCION("Dirección", Predio::direccion),
    FICHA("Ficha", Predio::ficha);

    private final String etiqueta;
    private final Function<Predio, String> extractor;

    ColumnaPredio(String etiqueta, Function<Predio, String> extractor) {
        this.etiqueta = etiqueta;
        this.extractor = extractor;
    }

    public String valorDe(Predio predio) {
        return extractor.apply(predio);
    }

    /**
     * Orden alfabético sin distinguir mayúsculas; el desempate por {@code id}
     * hace que el resultado sea siempre el mismo.
     */
    public Comparator<Predio> comparador() {
        return Comparator.comparing(this::valorDe, String::compareToIgnoreCase)
                .thenComparingInt(Predio::id);
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
