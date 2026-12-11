package centro;

import javax.swing.*;

/** Panel secundario: lista de canciones. */
public class Selector extends MiniGui {

    private Runnable alSeleccionar;   // aviso a Gui cuando se elige una canción

    public Selector(JFrame propietario, Runnable alSeleccionar) {
        super(propietario);
        this.alSeleccionar = alSeleccionar;
    }

    @Override
    protected JDialog crear() {
        JDialog dialogo = new JDialog(propietario, "Biblioteca", false);

        int anchoPantalla = propietario.getWidth();
        int altoPantalla = propietario.getHeight();

        int ancho = anchoPantalla * 7 / 24;
        int alto = altoPantalla / 2;
        int x = propietario.getX();                          // izquierda
        int y = propietario.getY() + altoPantalla - alto;    // abajo

        dialogo.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);
        dialogo.setResizable(true);
        dialogo.setBounds(x, y, ancho, alto);

        int anchoCuadro = (int) (anchoPantalla / 3 * 0.4);
        int margenV = (int) (alto * 0.15);
        int margenDer = Math.max(10, ancho - anchoCuadro - 30);

        JPanel contenido = (JPanel) dialogo.getContentPane();
        contenido.setBorder(BorderFactory.createEmptyBorder(margenV, 10, margenV, margenDer));
        contenido.add(crearCuadroCanciones(), "Center");

        return dialogo;
    }

    /** Cuadro negro "General" con la lista de canciones. */
    private JScrollPane crearCuadroCanciones() {
        var negro = UIManager.getColor("textText");
        var blanco = UIManager.getColor("text");
        var gris = UIManager.getColor("controlShadow");

        var audios = Biblioteca.getInstancia().getAudios();

        DefaultListModel<String> modelo = new DefaultListModel<>();
        for (var a : audios) {
        	System.out.println(a.getTipo());
        	if(a.getTipo().equals("podcast")) {
            modelo.addElement("- "+a.getTitulo());
        	}else {
        		modelo.addElement("+ "+a.getTitulo());
        	}
        }

        JList<String> lista = new JList<>(modelo);
        lista.setBackground(negro);
        lista.setForeground(blanco);
        lista.setSelectionBackground(gris);
        lista.setSelectionForeground(blanco);
        lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        // Clic en una canción (incluso si ya estaba seleccionada): se reproduce desde el inicio
        lista.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mousePressed(java.awt.event.MouseEvent e) {
                int i = lista.locationToIndex(e.getPoint());
                if (i >= 0 && lista.getCellBounds(i, i).contains(e.getPoint())) {
                    Biblioteca.getInstancia().cargarImagen(i);
                    Biblioteca.getInstancia().reproducir(audios.get(i));
                    alSeleccionar.run();      // Gui muestra la portada
                }
            }
        });

        JScrollPane cuadro = new JScrollPane(lista);
        cuadro.getViewport().setBackground(negro);

        var borde = BorderFactory.createTitledBorder(BorderFactory.createLineBorder(gris, 2), "General");
        borde.setTitleColor(blanco);
        borde.setTitleJustification(2);
        cuadro.setBorder(borde);

        return cuadro;
    }
}