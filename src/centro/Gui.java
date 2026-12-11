package centro;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import javax.swing.*;

public class Gui {

    private static final String RUTA_ICONO = "icono.png";

    private JFrame ventanaPrincipal;
    private JDialog ventanaSecundaria;
    private JLabel etiquetaImagen;     // capa de abajo (el fondo)
    private JLabel etiquetaCancion;    // capa de arriba (imagen de la canción)
    private Timer temporizadorFundido;
    private Timer temporizadorFondo;     // fundido del fondo
    private boolean fondoMostrado = false;
    private int fondoW, fondoH;   // atributos nuevos

    public void iniciar() {
        SwingUtilities.invokeLater(() -> {
            crearVentanaPrincipal();
            programar(1500, this::mostrarVentanaSecundaria);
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
            }
        });

        ventanaPrincipal.add(capas, "Center");

        // Botón con aspecto de imagen, abajo a la izquierda
        JButton botonPanel = crearBotonImagen(RUTA_ICONO, 40, 40);
        botonPanel.addActionListener(e -> mostrarVentanaSecundaria());

        JPanel barra = new JPanel();
        barra.setLayout(new BoxLayout(barra, BoxLayout.X_AXIS));
        barra.setBackground(negro);
        barra.add(botonPanel);
        barra.add(Box.createHorizontalGlue());          // empuja el botón a la izquierda
        ventanaPrincipal.add(barra, "South");

        ventanaPrincipal.setVisible(true);
    }

    /** Dibuja el fondo (imagen de Biblioteca) llenando toda la capa de abajo. */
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
            // Si el fundido sigue en curso, solo se interrumpe cuando cambia el tamaño
            boolean animando = temporizadorFondo != null && temporizadorFondo.isRunning();
            if (animando && w == fondoW && h == fondoH) return;
            if (temporizadorFondo != null) temporizadorFondo.stop();
            etiquetaImagen.setIcon(new ImageIcon(escalada));
        } else {
            fondoMostrado = true;
            fondoW = w;
            fondoH = h;
            temporizadorFondo = iniciarFundido(etiquetaImagen, temporizadorFondo, escalada, 1.0f, 1500);
        }
    }

    /** Muestra la imagen de la canción, recortada en cuadrado de tamaño fijo, sobre el fondo. */
    /** Muestra la imagen de la canción con un fundido de entrada (opacidad 0 -> final). */
    private void mostrarImagen() {
        BufferedImage img = Biblioteca.getInstancia().getImagen();

        if (img == null) {
            etiquetaCancion.setVisible(false);
            return;
        }

        int lado = 150;
        double zoom = 1.0;
        double centroX = 0.5;
        double centroY = 0.5;

        int recorte = (int) (Math.min(img.getWidth(), img.getHeight()) / zoom);
        int x = (int) (img.getWidth() * centroX) - recorte / 2;
        int y = (int) (img.getHeight() * centroY) - recorte / 2;
        x = Math.max(0, Math.min(x, img.getWidth() - recorte));
        y = Math.max(0, Math.min(y, img.getHeight() - recorte));

        BufferedImage zona = img.getSubimage(x, y, recorte, recorte);

        // Imagen base ya recortada y escalada (se escala una sola vez)
        BufferedImage base = new BufferedImage(lado, lado, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = base.createGraphics();
        g2.drawImage(zona, 0, 0, lado, lado, null);
        g2.dispose();

        temporizadorFundido = iniciarFundido(etiquetaCancion, temporizadorFundido, base, 0.60f, 500);
    }

    /** Anima la opacidad de la imagen desde 0 hasta opacidadFinal. */
    /** Anima la opacidad de una imagen sobre una etiqueta, de 0 a opacidadFinal. */
    private Timer iniciarFundido(JLabel etiqueta, Timer anterior,BufferedImage base, float opacidadFinal, int duracionMs) {
        if (anterior != null) {
            anterior.stop();                 // cancela un fundido previo de esa etiqueta
        }

        int intervalo = 25;
        int pasos = Math.max(1, duracionMs / intervalo);
        int[] paso = {0};

        etiqueta.setIcon(null);
        etiqueta.setVisible(true);

        Timer t = new Timer(intervalo, e -> {
            paso[0]++;
            float opacidad = opacidadFinal * Math.min(1f, (float) paso[0] / pasos);

            BufferedImage cuadro = new BufferedImage(
                    base.getWidth(), base.getHeight(), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = cuadro.createGraphics();
            g.setComposite(java.awt.AlphaComposite.getInstance(
                    java.awt.AlphaComposite.SRC_OVER, opacidad));
            g.drawImage(base, 0, 0, null);
            g.dispose();

            etiqueta.setIcon(new ImageIcon(cuadro));

            if (paso[0] >= pasos) {
                ((Timer) e.getSource()).stop();
            }
        });
        t.start();
        return t;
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

        return boton;
    }

    // ---------------- Ventana secundaria ----------------

    /** Crea la ventana secundaria solo la primera vez; después solo la muestra. */
    private void mostrarVentanaSecundaria() {
        if (ventanaSecundaria == null) {
            crearVentanaSecundaria();
        }
        ventanaSecundaria.setVisible(true);
        ventanaSecundaria.toFront();
    }

    private void crearVentanaSecundaria() {
        ventanaSecundaria = new JDialog(ventanaPrincipal, "Panel secundario", false);

        int anchoPantalla = ventanaPrincipal.getWidth();
        int altoPantalla = ventanaPrincipal.getHeight();

        int ancho = anchoPantalla * 7 / 24;
        int alto = altoPantalla / 2;
        int x = ventanaPrincipal.getX();                              // izquierda
        int y = ventanaPrincipal.getY() + altoPantalla - alto;        // abajo

        ventanaSecundaria.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);
        ventanaSecundaria.setResizable(true);
        ventanaSecundaria.setBounds(x, y, ancho, alto);

        // Los márgenes del content pane dejan el cuadro a la izquierda, con ancho fijo
        int anchoCuadro = (int) (anchoPantalla / 3 * 0.4);
        int margenV = (int) (alto * 0.15);
        int margenDer = Math.max(10, ancho - anchoCuadro - 30);

        JPanel contenido = (JPanel) ventanaSecundaria.getContentPane();
        contenido.setBorder(BorderFactory.createEmptyBorder(margenV, 10, margenV, margenDer));
        contenido.add(crearCuadroCanciones(), "Center");
    }

    /** Cuadro negro "General" con la lista de canciones. */
    private JScrollPane crearCuadroCanciones() {
        var negro = UIManager.getColor("textText");
        var blanco = UIManager.getColor("text");
        var gris = UIManager.getColor("controlShadow");

        var audios = Biblioteca.getInstancia().getAudios();

        DefaultListModel<String> modelo = new DefaultListModel<>();
        for (var a : audios) {
            modelo.addElement(a.getTitulo());      // <- ajusta al método real de Audio
        }

        JList<String> lista = new JList<>(modelo);
        lista.setBackground(negro);
        lista.setForeground(blanco);
        lista.setSelectionBackground(gris);
        lista.setSelectionForeground(blanco);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Al seleccionar una canción: se reproduce y se muestra su imagen sobre el fondo
     // Al hacer clic en una canción (incluso si ya estaba seleccionada): se reproduce desde el inicio
        lista.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                int i = lista.locationToIndex(e.getPoint());
                // locationToIndex devuelve el item más cercano, así que se comprueba que el clic cayó sobre él
                if (i >= 0 && lista.getCellBounds(i, i).contains(e.getPoint())) {
                    Biblioteca.getInstancia().cargarImagen(i);
                    mostrarImagen();
                    Biblioteca.getInstancia().reproducir(audios.get(i));
                }
            }
        });

        JScrollPane cuadro = new JScrollPane(lista);
        cuadro.getViewport().setBackground(negro);

        var borde = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(gris, 2), "General");
        borde.setTitleColor(blanco);
        borde.setTitleJustification(2);      // 2 = centrado
        cuadro.setBorder(borde);

        return cuadro;
    }
}