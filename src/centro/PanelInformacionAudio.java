package centro;

import java.awt.*;
import javax.swing.*;

import audios.Audio;
import audios.Cancion;
import audios.EpisodioPodcast;

public class PanelInformacionAudio extends JPanel {

    private JLabel lblTitulo;
    private JLabel lblTipo;
    private JLabel lblDato1;
    private JLabel lblDato2;

    public PanelInformacionAudio() {

        setLayout(new GridLayout(4, 1, 5, 5));

        setBackground(new Color(20, 20, 20, 210));
        setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.WHITE),
            "REPRODUCIENDO",
            0, 0,
            null,
            Color.WHITE
        ));

        lblTitulo = new JLabel();
        lblTipo = new JLabel();
        lblDato1 = new JLabel();
        lblDato2 = new JLabel();

        lblTitulo.setForeground(Color.WHITE);
        lblTipo.setForeground(Color.WHITE);
        lblDato1.setForeground(Color.WHITE);
        lblDato2.setForeground(Color.WHITE);

        add(lblTitulo);
        add(lblTipo);
        add(lblDato1);
        add(lblDato2);
    }

    public void mostrarAudio(Audio audio) {

        if (audio == null) {
            setVisible(false);
            return;
        }

        lblTitulo.setText("Título: " + audio.getTitulo());

        if (audio instanceof Cancion) {

            Cancion cancion = (Cancion) audio;

            lblTipo.setText("Tipo: Canción");
            lblDato1.setText("Artista: " + cancion.getArtista());
            lblDato2.setText("Género: " + cancion.getGenero());

        } else if (audio instanceof EpisodioPodcast) {

            EpisodioPodcast episodio = (EpisodioPodcast) audio;

            lblTipo.setText("Tipo: Podcast");
            lblDato1.setText("Podcast: " + episodio.getNombrePodcast());
            lblDato2.setText("Episodio: " + episodio.getNumeroEpisodio());
        }

        setVisible(true);
        revalidate();
        repaint();
    }
}