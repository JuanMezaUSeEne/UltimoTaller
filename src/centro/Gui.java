package centro;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import javax.swing.*;

import audios.Audio;

public class Gui {

    private static final String RUTA_ICONO = "materiales/imagenes/boton biblioteca.png";
    private static final String RUTA_MARCADOR = null;     // o la ruta de tu imagen

    private JFrame ventanaPrincipal;
    private JLabel etiquetaImagen;     // capa de abajo (el fondo)
    private JLabel etiquetaCancion;    // capa intermedia (imagen de la canción)
    private BarraProgreso barraProgreso;
    private PanelInformacionAudio panelInfo;
    
    
    
    private static final String RUTA_PAUSA = "materiales/imagenes/Pausa.png";   // tu imagen
    private JButton botonPausa;
    private BufferedImage imagenPausa;
    private static final float OPACIDAD_SONANDO = 1.0f;
    private static final float OPACIDAD_PAUSA = 0.35f;

    private Ecualizador ecualizador;
    private Selector selector;
    private final TransicionImagen transicionCancion = new FundidoOpacidad(0.7f, 500);

    public void iniciar() {
        SwingUtilities.invokeLater(() -> {
            crearVentanaPrincipal();
            programar(1500, selector::mostrar);
            eq ecu = new eq();
            ecu.setVisible(true);
        });
    }

    private void programar(int ms, Runnable accion) {
        Timer t = new Timer(ms, ev -> accion.run());
        t.setRepeats(false);
        t.start();
    }

    // ---------------- Ventana principal ----------------

    private void crearVentanaPrincipal() {
        var negro = UIManager.getColor("textText");

        ventanaPrincipal = new JFrame("Frutiger Player");
        ventanaPrincipal.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        ventanaPrincipal.setExtendedState(JFrame.MAXIMIZED_BOTH);
        ventanaPrincipal.getContentPane().setBackground(negro);

        selector = new Selector(ventanaPrincipal, this::mostrarImagen);

        // Capas: fondo (0), portada (1), marcador (2)
        JLayeredPane capas = new JLayeredPane();
        
        panelInfo = new PanelInformacionAudio();
        panelInfo.setVisible(false);
        capas.add(panelInfo, Integer.valueOf(3));

        etiquetaImagen = new JLabel("", JLabel.CENTER);
        etiquetaImagen.setOpaque(true);
        etiquetaImagen.setBackground(negro);

        etiquetaCancion = new JLabel("", JLabel.CENTER);
        etiquetaCancion.setOpaque(false);
        etiquetaCancion.setVisible(false);
        etiquetaCancion.setBorder(BorderFactory.createEmptyBorder(0, 0, 100, -350));

        // Marcador: imagen (o null), ancho y alto VISUALES
        barraProgreso = new BarraProgreso(16, 800);
        barraProgreso.setTamanoMarcador(150, 60);
        barraProgreso.setAlMover(p -> Biblioteca.getInstancia().saltarA(p));

        capas.add(etiquetaImagen, Integer.valueOf(0));
        capas.add(etiquetaCancion, Integer.valueOf(1));
        capas.add(barraProgreso, Integer.valueOf(2));

        botonPausa = crearBotonImagen(RUTA_PAUSA, 44, 44);
        botonPausa.addActionListener(e -> Biblioteca.getInstancia().alternarPausa());
        capas.add(botonPausa, Integer.valueOf(3));
        
        capas.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
            	panelInfo.setBounds(20, 20, 300, 150);
            	botonPausa.setBounds(790, capas.getHeight() - 130, 44, 44);
                etiquetaImagen.setBounds(0, 0, capas.getWidth(), capas.getHeight());
                etiquetaCancion.setBounds(0, 0, capas.getWidth(), capas.getHeight());
                // Área de interacción y recorrido: x, y, ancho, alto
                barraProgreso.setBounds(510, 470 - 135, 600, 100);
                mostrarFondo();
            }
        });

        ventanaPrincipal.add(capas, "Center");

        // Barra inferior: solo el botón, a la izquierda
        JButton botonPanel = crearBotonImagen(RUTA_ICONO, 160, 60);
        botonPanel.addActionListener(e -> selector.mostrar());

        JPanel barra = new JPanel();
        barra.setLayout(new BoxLayout(barra, BoxLayout.X_AXIS));
        barra.setBackground(negro);
        barra.add(botonPanel);
        barra.add(Box.createHorizontalGlue());
        ventanaPrincipal.add(barra, "South");

        // Actualiza el marcador 20 veces por segundo
        Timer actualizador = new Timer(50, e -> {
            if (barraProgreso.isArrastrando()) return;
            long total = Biblioteca.getInstancia().getDuracionMicros();
            long actual = Biblioteca.getInstancia().getPosicionMicros();
            barraProgreso.setProgreso(total > 0 ? (double) actual / total : 0);
        });
        actualizador.start();

        ventanaPrincipal.setVisible(true);
        
        

        
        
        
        ecualizador = new Ecualizador(ventanaPrincipal);
        JButton botonEq = new JButton("Ecualizador");
        botonEq.addActionListener(e -> ecualizador.mostrar());
        barra.add(Box.createHorizontalStrut(10));
        barra.add(botonEq);
        
        try {
            BufferedImage img = ImageIO.read(new java.io.File("materiales/imagenes/ecualizador.png"));

            BufferedImage escalada = new BufferedImage(200, 100, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g2 = escalada.createGraphics();
            g2.drawImage(img, 0, 0, 200, 100, null);
            g2.dispose();

            botonEq.setIcon(new ImageIcon(escalada));
        } catch (Exception ex) {
            botonEq.setText("Equalizador");
            
        }
        
        botonEq.setForeground(Color.WHITE);
        botonEq.setBorderPainted(false);
        botonEq.setContentAreaFilled(false);
        botonEq.setFocusPainted(false);
        botonEq.setOpaque(false);
        botonEq.setBorder(BorderFactory.createEmptyBorder());
        botonEq.setMargin(new java.awt.Insets(0, 0, 0, 0));
        botonEq.setPreferredSize(new java.awt.Dimension(3000, 100));
        botonEq.setMaximumSize(new java.awt.Dimension(3000, 100));
        
    }

    /** Dibuja el fondo llenando toda la capa de abajo, sin animación. */
    private void mostrarFondo() {
        int w = etiquetaImagen.getWidth();
        int h = etiquetaImagen.getHeight();
        if (w <= 0 || h <= 0) return;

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

            int x = (int) (img.getWidth() * centroX) - recorteW / 2 + desplazX;
            int y = (int) (img.getHeight() * centroY) - recorteH / 2 + desplazY;
            x = Math.max(0, Math.min(x, img.getWidth() - recorteW));
            y = Math.max(0, Math.min(y, img.getHeight() - recorteH));

            BufferedImage zona = img.getSubimage(x, y, recorteW, recorteH);

            BufferedImage escalada = new BufferedImage(w, h, BufferedImage.TYPE_INT_RGB);
            Graphics2D g2 = escalada.createGraphics();
            g2.drawImage(zona, 0, 0, w, h, null);
            g2.dispose();

            etiquetaImagen.setIcon(new ImageIcon(escalada));
        } catch (Exception ex) {
            etiquetaImagen.setForeground(UIManager.getColor("text"));
            etiquetaImagen.setText("No se pudo cargar la imagen de fondo");
        }
    }

    /** Muestra la imagen de la canción, recortada en cuadrado de tamaño fijo, con fundido. */
    private void mostrarImagen() {
    	
    	
    	
        BufferedImage img = Biblioteca.getInstancia().getImagen();

        
        
        
        Audio actual = Biblioteca.getInstancia().getAudioActual();

        if (actual != null) {
            panelInfo.mostrarAudio(actual);
        } else {
            panelInfo.setVisible(false);
        }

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
            boton.setText("Biblioteca");
            System.out.println("No se pudo cargar la imagen: " + ruta);
        }

        boton.setForeground(Color.WHITE);
        boton.setBorderPainted(false);
        boton.setContentAreaFilled(false);
        boton.setFocusPainted(false);
        boton.setOpaque(false);
        boton.setBorder(BorderFactory.createEmptyBorder());
        boton.setMargin(new java.awt.Insets(0, 0, 0, 0));
        boton.setPreferredSize(new java.awt.Dimension(ancho, alto));
        boton.setMaximumSize(new java.awt.Dimension(ancho, alto));

        return boton;
    }
}