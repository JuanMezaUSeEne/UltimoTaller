package centro;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import javax.swing.*;

/** Barra de progreso dibujada a mano; la barra y el marcador pueden ser imágenes propias. */
public class BarraProgreso extends JPanel {

    private  BufferedImage imagenBarra = cargar("C:\\Users\\Juan\\eclipse-workspace\\UltimoTaller\\materiales\\imagenes\\image_1f782b33.png");       // null = dibujo por defecto
    private  BufferedImage imagenMarcador = cargar("C:\\Users\\Juan\\eclipse-workspace\\UltimoTaller\\materiales\\imagenes\\punto2.png");    // null = dibujo por defecto

    private final int altoBarra;
    private final int anchoMarcador;
    private final int altoMarcador;
    private final int altoPanel;

    private double progreso = 0;
    private java.util.function.DoubleConsumer alMover;
    private boolean arrastrando = false;

                  // 0.0 a 1.0

    public BarraProgreso(int altoBarra, int anchoMarcador, int altoMarcador) {

		this.altoBarra = altoBarra;
		this.anchoMarcador = anchoMarcador;
		this.altoMarcador = altoMarcador;
		
		// Alto físico del panel: fijo y delgado, independiente de la imagen
		this.altoPanel = Math.max(24, altoMarcador + 4);
		
		setOpaque(false);
		setPreferredSize(new java.awt.Dimension(400, altoPanel));
		setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, altoPanel));
		
		// Mouse: clic y arrastre para mover el progreso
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
		setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.HAND_CURSOR));
    }

    
    
    
    
    
    
    
    
    
    
    
    
    /** Quien use la barra registra aquí qué hacer al moverla (recibe 0.0 a 1.0). */
    public void setAlMover(java.util.function.DoubleConsumer alMover) {
        this.alMover = alMover;
    }

    public boolean isArrastrando() {
        return arrastrando;
    }

    private void mover(int x) {
        int ancho = Math.max(1, getWidth() - anchoMarcador);
        double valor = Math.max(0, Math.min(1, (double) (x - anchoMarcador / 2) / ancho));
        setProgreso(valor);                      // el marcador sigue al mouse de inmediato
        if (alMover != null) alMover.accept(valor);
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

    /** Actualiza el progreso (0.0 a 1.0) y repinta. */
    public void setProgreso(double valor) {
        double nuevo = Math.max(0, Math.min(1, valor));
        if (nuevo != progreso) {
            progreso = nuevo;
            repaint();
        }
    }

    @Override
    protected void paintComponent(java.awt.Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;

        int w = getWidth();
        int h = getHeight();
        int yBarra = (h - altoBarra) / 2;
        int xMarcador = (int) (progreso * (w - anchoMarcador));
        int yMarcador = (h - altoMarcador) / 2;

        // Barra
        if (imagenBarra != null) {
            g2.drawImage(imagenBarra, 0, yBarra, w, altoBarra, null);
        } else {
            g2.setColor(UIManager.getColor("controlShadow"));
            g2.fillRect(0, yBarra, w, altoBarra);
            g2.setColor(UIManager.getColor("text"));
            g2.fillRect(0, yBarra, xMarcador + anchoMarcador / 2, altoBarra);   // parte recorrida
        }

        // Marcador
        if (imagenMarcador != null) {
            g2.drawImage(imagenMarcador, xMarcador, yMarcador, anchoMarcador, altoMarcador, null);
        } else {
            g2.setColor(UIManager.getColor("text"));
            g2.fillOval(xMarcador, yMarcador, anchoMarcador, altoMarcador);
        }
    }
}