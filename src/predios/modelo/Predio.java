package predios.modelo;

/**
 * Un predio del archivo catastral.
 *
 * @param id        posición original de la fila en el archivo (empieza en 1)
 * @param npn       Número de Identificación Nacional del Predio
 * @param municipio municipio donde está el predio
 * @param direccion dirección del predio
 * @param ficha     número de ficha
 */
public record Predio(int id, String npn, String municipio, String direccion, String ficha) {
}
