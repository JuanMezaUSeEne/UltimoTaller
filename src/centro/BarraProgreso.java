package centro;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import javax.swing.*;

/**
 * Control de progreso invisible: solo se dibuja el marcador.
 * El área de interacción es el rectángulo del panel (setBounds);
 * el tamaño del marcador es solo visual.
 */
public class BarraProgreso extends JPanel {

    private final BufferedImage imagenMarcador =cargar("materiales\\imagenes\\punto2.png");    // null = círculo por defecto
    private int anchoMarcador;
    private int altoMarcador;

    private double progreso = 0;                   // 0.0 a 1.0
    private boolean arrastrando = false;
    private java.util.function.DoubleConsumer alMover;

    public BarraProgreso( int anchoMarcador, int altoMarcador) {
        
        this.anchoMarcador = anchoMarcador;
        this.altoMarcador = altoMarcador;

        setOpaque(false);
        setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));

        java.awt.event.MouseAdapter raton = new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                arrastrando = true;
                mover(e.getX());
            }

            @Override
            public void mouseDragged(java.awt.event.MouseEvent e) {
                if (arrastrando) mover(e.getX());
            }

            @Override
            public void mouseReleased(java.awt.event.MouseEvent e) {
                arrastrando = false;
            }
        };
        addMouseListener(raton);
        addMouseMotionListener(raton);
    }

    private BufferedImage cargar(String ruta) {
        if (ruta == null) return null;
        try {
            return ImageIO.read(new java.io.File(ruta));
        } catch (Exception ex) {
            System.out.println("No se pudo cargar la imagen: " + ruta + " (se usa el dibujo por defecto)");
            return null;
        }
    }

    /** Cambia solo el tamaño con que se dibuja el marcador. */
    public void setTamanoMarcador(int ancho, int alto) {
        this.anchoMarcador = ancho;
        this.altoMarcador = alto;
        repaint();
    }

    public void setAlMover(java.util.function.DoubleConsumer alMover) {
        this.alMover = alMover;
    }

    public boolean isArrastrando() {
        return arrastrando;
    }

    public void setProgreso(double valor) {
        double nuevo = Math.max(0, Math.min(1, valor));
        if (nuevo != progreso) {
            progreso = nuevo;
            repaint();
        }
    }

    /** El progreso depende solo de la posición del mouse dentro del panel. */
    private void mover(int x) {
        double recorrido = Math.max(1, getWidth() - anchoMarcador);
        double valor = Math.max(0, Math.min(1, (x - anchoMarcador+80 / 1.1) / recorrido));
        setProgreso(valor);
        if (alMover != null) alMover.accept(valor);
    }

    @Override
    protected void paintComponent(java.awt.Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        // x va de 0 a (ancho - anchoMarcador): el marcador nunca sale del panel
        int x = (int) (progreso * (getWidth() - anchoMarcador));
        int y = (getHeight() - altoMarcador) / 2;

        if (imagenMarcador != null) {
            g2.drawImage(imagenMarcador, x, y, anchoMarcador, altoMarcador, null);
        } else {
            g2.setColor(UIManager.getColor("text"));
            g2.fillOval(x, y, anchoMarcador, altoMarcador);
        }
    }
}