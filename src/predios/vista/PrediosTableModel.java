package predios.vista;

import javax.swing.table.AbstractTableModel;
import predios.modelo.Predio;

/** Adapta la lista de predios para mostrarla en un JTable. */
class PrediosTableModel extends AbstractTableModel {

    private static final String[] TITULOS = {"#", "NPN", "Municipio", "Dirección", "Ficha"};

    private Predio[] predios = new Predio[0];

    void mostrar(Predio[] nuevosPredios) {
        this.predios = nuevosPredios;
        fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return predios.length;
    }

    @Override
    public int getColumnCount() {
        return TITULOS.length;
    }

    @Override
    public String getColumnName(int columna) {
        return TITULOS[columna];
    }

    @Override
    public Object getValueAt(int fila, int columna) {
        Predio predio = predios[fila];
        return switch (columna) {
            case 0 -> predio.id();
            case 1 -> predio.npn();
            case 2 -> predio.municipio();
            case 3 -> predio.direccion();
            case 4 -> predio.ficha();
            default -> throw new IllegalArgumentException("Columna inexistente: " + columna);
        };
    }
}
