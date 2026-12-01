package predios.modelo;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Lee el archivo plano {@code npn,municipio,direccion,ficha}.
 * <p>
 * Algunas direcciones traen comas dentro, por eso no se usa un simple split:
 * el NPN es lo que va antes de la primera coma, el municipio lo siguiente,
 * la ficha lo que va después de la última coma y la dirección todo lo del medio.
 */
public final class LectorCsvPredios {

    private LectorCsvPredios() {
    }

    public static Predio[] leer(Path archivo) throws IOException {
        List<Predio> predios = new ArrayList<>(52_000);
        try (BufferedReader lector = Files.newBufferedReader(archivo, StandardCharsets.UTF_8)) {
            lector.readLine();   // encabezado
            int numeroFila = 1;
            String linea;
            while ((linea = lector.readLine()) != null) {
                Predio predio = convertirLinea(linea, numeroFila);
                if (predio != null) {
                    predios.add(predio);
                    numeroFila++;
                }
            }
        }
        return predios.toArray(new Predio[0]);
    }

    /** Devuelve null si la línea está vacía o no tiene las 4 columnas. */
    static Predio convertirLinea(String linea, int id) {
        if (linea.isBlank()) {
            return null;
        }
        int primeraComa = linea.indexOf(',');
        int segundaComa = primeraComa < 0 ? -1 : linea.indexOf(',', primeraComa + 1);
        int ultimaComa = linea.lastIndexOf(',');
        if (primeraComa < 0 || segundaComa < 0 || ultimaComa <= segundaComa) {
            return null;
        }
        return new Predio(
                id,
                linea.substring(0, primeraComa).trim(),
                linea.substring(primeraComa + 1, segundaComa).trim(),
                linea.substring(segundaComa + 1, ultimaComa).trim(),
                linea.substring(ultimaComa + 1).trim());
    }
}
