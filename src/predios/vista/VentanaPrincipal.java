package predios.vista;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Rectangle;
import java.nio.file.Path;
import java.util.Optional;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import predios.modelo.ColumnaPredio;
import predios.modelo.Predio;

/**
 * Vista: solo dibuja la pantalla y avisa al controlador de lo que hace el usuario.
 * No contiene lógica de ordenamiento ni de búsqueda.
 */
public class VentanaPrincipal extends JFrame {

    private static final Color COLOR_SELECCION = new Color(184, 207, 229);

    private final JComboBox<ColumnaPredio> listaColumnas = new JComboBox<>(ColumnaPredio.values());
    private final JLabel etiquetaTiempo = new JLabel("00:00:00.000");
    private final JTextField campoCriterio = new JTextField(25);
    private final JButton botonBuscar = new JButton(new IconoLupa(26));
    private final JButton botonOrdenar = new JButton("Ordenar");
    private final JButton botonAbrir = new JButton("Abrir archivo...");
    private final JLabel etiquetaEstado = new JLabel(" ");
    private final PrediosTableModel modeloTabla = new PrediosTableModel();
    private final JTable tabla = new JTable(modeloTabla);

    public VentanaPrincipal() {
        super("Ordenamiento Predios");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());
        add(crearPanelSuperior(), BorderLayout.NORTH);
        add(crearTabla(), BorderLayout.CENTER);
        add(crearBarraEstado(), BorderLayout.SOUTH);
        setSize(1100, 650);
        setLocationRelativeTo(null);
    }

    private JPanel crearPanelSuperior() {
        listaColumnas.setToolTipText("Columna por la que se ordena y se busca");
        etiquetaTiempo.setToolTipText("Tiempo total de la última operación (horas:minutos:segundos.milisegundos)");
        etiquetaTiempo.setFont(etiquetaTiempo.getFont().deriveFont(Font.BOLD));
        botonBuscar.setToolTipText("Buscar (también con Enter)");
        botonBuscar.setFocusable(false);
        botonOrdenar.setToolTipText("Ordenar la lista por la columna elegida con Quicksort");

        JPanel izquierda = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        izquierda.add(listaColumnas);
        izquierda.add(etiquetaTiempo);
        izquierda.add(botonOrdenar);
        izquierda.add(botonAbrir);

        JPanel derecha = new JPanel(new BorderLayout(6, 0));
        derecha.setBorder(new EmptyBorder(6, 6, 6, 8));
        derecha.add(botonBuscar, BorderLayout.WEST);
        derecha.add(campoCriterio, BorderLayout.CENTER);

        JPanel panel = new JPanel(new BorderLayout());
        panel.add(izquierda, BorderLayout.WEST);
        panel.add(derecha, BorderLayout.CENTER);
        return panel;
    }

    private JScrollPane crearTabla() {
        tabla.setSelectionMode(ListSelectionModel.MULTIPLE_INTERVAL_SELECTION);
        tabla.setSelectionBackground(COLOR_SELECCION);
        tabla.setSelectionForeground(Color.BLACK);
        tabla.setRowHeight(18);
        tabla.setFillsViewportHeight(true);
        tabla.getTableHeader().setReorderingAllowed(false);
        int[] anchos = {70, 260, 150, 380, 140};
        for (int i = 0; i < anchos.length; i++) {
            tabla.getColumnModel().getColumn(i).setPreferredWidth(anchos[i]);
        }
        return new JScrollPane(tabla);
    }

    private JPanel crearBarraEstado() {
        etiquetaEstado.setBorder(new EmptyBorder(4, 8, 4, 8));
        JPanel barra = new JPanel(new BorderLayout());
        barra.add(etiquetaEstado, BorderLayout.WEST);
        return barra;
    }

    // ---- Eventos que atiende el controlador ----

    public void alBuscar(Runnable accion) {
        botonBuscar.addActionListener(e -> accion.run());
        campoCriterio.addActionListener(e -> accion.run());
    }

    public void alOrdenar(Runnable accion) {
        botonOrdenar.addActionListener(e -> accion.run());
    }

    public void alAbrirArchivo(Runnable accion) {
        botonAbrir.addActionListener(e -> accion.run());
    }

    // ---- Lo que el usuario eligió ----

    public ColumnaPredio columnaSeleccionada() {
        return (ColumnaPredio) listaColumnas.getSelectedItem();
    }

    public String criterio() {
        return campoCriterio.getText().trim();
    }

    // ---- Lo que el controlador le pide mostrar ----

    public void mostrarPredios(Predio[] predios) {
        modeloTabla.mostrar(predios);
    }

    /** Selecciona las filas [desde, hasta) y lleva la primera a la parte de arriba de la tabla. */
    public void seleccionarFilas(int desde, int hasta) {
        tabla.clearSelection();
        if (desde >= hasta) {
            return;
        }
        tabla.setRowSelectionInterval(desde, hasta - 1);
        Rectangle primeraFila = tabla.getCellRect(desde, 0, true);
        primeraFila.height = Math.max(primeraFila.height, tabla.getVisibleRect().height);
        tabla.scrollRectToVisible(primeraFila);
    }

    public void mostrarTiempo(String tiempo) {
        etiquetaTiempo.setText(tiempo);
    }

    public void mostrarEstado(String mensaje) {
        etiquetaEstado.setText(mensaje);
    }

    public void habilitarControles(boolean habilitados) {
        listaColumnas.setEnabled(habilitados);
        campoCriterio.setEnabled(habilitados);
        botonBuscar.setEnabled(habilitados);
        botonOrdenar.setEnabled(habilitados);
        botonAbrir.setEnabled(habilitados);
    }

    public void mostrarAviso(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Aviso", JOptionPane.INFORMATION_MESSAGE);
    }

    public void mostrarError(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public Optional<Path> elegirArchivo() {
        JFileChooser selector = new JFileChooser(Path.of("").toAbsolutePath().toFile());
        selector.setFileFilter(new FileNameExtensionFilter("Archivos CSV / texto", "csv", "txt"));
        if (selector.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            return Optional.of(selector.getSelectedFile().toPath());
        }
        return Optional.empty();
    }
}
