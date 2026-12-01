package predios.vista;

import java.awt.BasicStroke;
import java.awt.Component;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.Icon;

/** Lupa dibujada por código, para no depender de archivos de imagen. */
class IconoLupa implements Icon {

    private final int tamano;

    IconoLupa(int tamano) {
        this.tamano = tamano;
    }

    @Override
    public void paintIcon(Component componente, Graphics g, int x, int y) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(componente.getForeground());
        float grosor = tamano / 7f;
        g2.setStroke(new BasicStroke(grosor, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        int lente = (int) (tamano * 0.62);
        g2.drawOval(x + (int) grosor, y + (int) grosor, lente, lente);
        int inicio = (int) (tamano * 0.68);
        g2.drawLine(x + inicio, y + inicio, x + tamano - (int) grosor, y + tamano - (int) grosor);
        g2.dispose();
    }

    @Override
    public int getIconWidth() {
        return tamano;
    }

    @Override
    public int getIconHeight() {
        return tamano;
    }
}
