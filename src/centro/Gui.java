package centro;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import javax.swing.*;

public class Gui {

    private static  String RUTA_ICONO = "C:\\Users\\Juan\\eclipse-workspace\\UltimoTaller\\materiales\\imagenes\\boton biblioteca.png";

    private JFrame ventanaPrincipal;
    private JLabel etiquetaImagen;     // capa de abajo (el fondo)
    private JLabel etiquetaCancion;    // capa de arriba (imagen de la canción)
    private boolean fondoMostrado = false;

    private Selector selector;
    private TransicionImagen transicionFondo = new FundidoOpacidad(1.0f, 1500);
    private TransicionImagen transicionCancion = new FundidoOpacidad(0.4f, 500);
    

    private BarraProgreso barraProgreso;
    

    public void iniciar() {
        SwingUtilities.invokeLater(() -> {
            crearVentanaPrincipal();
            programar(1500, selector::mostrar);
        });
    }

    private void programar(int ms, Runnable accion) {
        Timer t = new Timer(ms, ev -> accion.run());
        t.setRepeats(false);
        t.start();
    }

    // ---------------- Ventana principal ----------------

    private void crearVentanaPrincipal() {
        var negro = UIManager.getColor("textText");   // negro del tema de Swing

        ventanaPrincipal = new JFrame("Reproductor de Música");
        ventanaPrincipal.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventanaPrincipal.setExtendedState(JFrame.MAXIMIZED_BOTH);
        ventanaPrincipal.getContentPane().setBackground(negro);

        // Panel secundario (se crea la primera vez que se muestra)
        selector = new Selector(ventanaPrincipal, this::mostrarImagen);

        // Capas: fondo abajo, imagen de la canción arriba
        JLayeredPane capas = new JLayeredPane();

        etiquetaImagen = new JLabel("", JLabel.CENTER);
        etiquetaImagen.setOpaque(true);
        etiquetaImagen.setBackground(negro);

        etiquetaCancion = new JLabel("", JLabel.CENTER);
        etiquetaCancion.setOpaque(false);       // deja ver el fondo alrededor
        etiquetaCancion.setVisible(false);      // oculta hasta que se reproduzca algo
        etiquetaCancion.setBorder(BorderFactory.createEmptyBorder(0, 0, 100, -350));

        capas.add(etiquetaImagen, Integer.valueOf(0));   // capa de abajo
        capas.add(etiquetaCancion, Integer.valueOf(1));  // capa de arriba

        // JLayeredPane no tiene layout: se da el tamaño a mano al redimensionar
        capas.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                etiquetaImagen.setBounds(0, 0, capas.getWidth(), capas.getHeight());
                etiquetaCancion.setBounds(0, 0, capas.getWidth(), capas.getHeight());
                mostrarFondo();
                barraProgreso.setBounds(1000000, 10000000, 10000, 100000);
//              x    y                       ancho alto
            }
        });

        ventanaPrincipal.add(capas, "Center");

        // Botón con aspecto de imagen, abajo a la izquierda
        JButton botonPanel = crearBotonImagen(RUTA_ICONO, 160, 60);
        botonPanel.addActionListener(e -> selector.mostrar());

        // Barra de progreso (siempre visible; se mueve cuando hay una canción sonando)
        barraProgreso = new BarraProgreso(200, 16, 16);
        //                                                  alto barra ^   ^  ^ ancho y alto del marcador
        barraProgreso.setAlMover(p -> Biblioteca.getInstancia().saltarA(p));
        JPanel barra = new JPanel();
        barra.setLayout(new BoxLayout(barra, BoxLayout.X_AXIS));
        barra.setBackground(negro);
        barra.add(botonPanel);
        barra.add(Box.createHorizontalStrut(15));   // separación entre el botón y la barra
        barra.add(barraProgreso);                   // ocupa el resto del ancho
        barra.add(Box.createHorizontalStrut(15));
        ventanaPrincipal.add(barra, "South");

        // Actualiza la barra 20 veces por segundo
        Timer actualizador = new Timer(50, e -> {
            if (barraProgreso.isArrastrando()) return;   // <- nuevo
            long total = Biblioteca.getInstancia().getDuracionMicros();
            long actual = Biblioteca.getInstancia().getPosicionMicros();
            barraProgreso.setProgreso(total > 0 ? (double) actual / total : 0);
        });
        actualizador.start();

        ventanaPrincipal.setVisible(true);
    }

    /** Dibuja el fondo llenando toda la capa de abajo; la primera vez entra con fundido. */
    private void mostrarFondo() {
        int w = etiquetaImagen.getWidth();
        int h = etiquetaImagen.getHeight();
        if (w <= 0 || h <= 0) return;

        BufferedImage escalada;
        try {
            BufferedImage img = ImageIO.read(new java.io.File("materiales\\imagenes\\imagen del reproductor.png"));

            double zoom = 2.0;
            double centroX = 0.5;
            double centroY = 0.5;
            int desplazX = -500;
            int desplazY = -300;

            double escalaBase = Math.max((double) w / img.getWidth(),
                                         (double) h / img.getHeight());
            double escala = escalaBase * zoom;

            int recorteW = Math.min(img.getWidth(), (int) (w / escala));
            int recorteH = Math.min(img.getHeight(), (int) (h / escala));

            // Posición deseada = centro + desplazamiento
            int x = (int) (img.getWidth() * centroX) - recorteW / 2 + desplazX;
            int y = (int) (img.getHeight() * centroY) - recorteH / 2 + desplazY;

            // Protección DESPUÉS de desplazar
            x = Math.max(0, Math.min(x, img.getWidth() - recorteW));
            y = Math.max(0, Math.min(y, img.getHeight() - recorteH));

            BufferedImage zona = img.getSubimage(x, y, recorteW, recorteH);

            escalada = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = escalada.createGraphics();
            g2.drawImage(zona, 0, 0, w, h, null);
            g2.dispose();
        } catch (Exception ex) {
            etiquetaImagen.setForeground(UIManager.getColor("text"));
            etiquetaImagen.setText("No se pudo cargar la imagen de fondo");
            return;
        }

        if (fondoMostrado) {
            // Redimensionado: se muestra directo, sin animación
            transicionFondo.cancelar();
            etiquetaImagen.setIcon(new ImageIcon(escalada));
        } else {
            // Primera vez: fundido de entrada
            fondoMostrado = true;
            transicionFondo.mostrar(etiquetaImagen, escalada);
        }
    }

    /** Muestra la imagen de la canción, recortada en cuadrado de tamaño fijo, con fundido. */
    private void mostrarImagen() {
        BufferedImage img = Biblioteca.getInstancia().getImagen();

        if (img == null) {
            etiquetaCancion.setVisible(false);
            return;
        }

        int lado = 100;
        double zoom = 1.0;
        double centroX = 0.5;
        double centroY = 0.5;

        int recorte = (int) (Math.min(img.getWidth(), img.getHeight()) / zoom);
        int x = (int) (img.getWidth() * centroX) - recorte / 2;
        int y = (int) (img.getHeight() * centroY) - recorte / 2;
        x = Math.max(0, Math.min(x, img.getWidth() - recorte));
        y = Math.max(0, Math.min(y, img.getHeight() - recorte));

        BufferedImage zona = img.getSubimage(x, y, recorte, recorte);

        BufferedImage base = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = base.createGraphics();
        g2.drawImage(zona, 0, 0, lado, lado, null);
        g2.dispose();

        transicionCancion.mostrar(etiquetaCancion, base);
    }

    /** Crea un botón que se ve únicamente como la imagen indicada. */
    private JButton crearBotonImagen(String ruta, int ancho, int alto) {
        JButton boton = new JButton();

        try {
            BufferedImage img = ImageIO.read(new java.io.File(ruta));

            BufferedImage escalada = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = escalada.createGraphics();
            g2.drawImage(img, 0, 0, ancho, alto, null);
            g2.dispose();

            boton.setIcon(new ImageIcon(escalada));
        } catch (Exception ex) {
            boton.setText("Panel secundario");   // si falla la carga, muestra texto
            System.out.println("No se pudo cargar la imagen: " + ruta);
        }

        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setFocusPainted(false);
        boton.setOpaque(false);
        boton.setBorder(BorderFactory.createEmptyBorder());           // sin borde interno
        boton.setMargin(new java.awt.Insets(0, 0, 0, 0));             // sin margen interno
        boton.setPreferredSize(new java.awt.Dimension(ancho, alto));  // el botón mide igual que la imagen
        boton.setMaximumSize(new java.awt.Dimension(ancho, alto));  

        return boton;
    }
}