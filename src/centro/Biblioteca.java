package centro;


import java.util.ArrayList;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

import audios.Audio;
import audios.Playlist;
import audios.AudioFactory;

public class Biblioteca {

    private static Biblioteca instancia;

    private ArrayList<Audio> audios;
    private ArrayList<Playlist> playlists;
    private BufferedImage imagenActual;

    private Biblioteca() {
        audios = new ArrayList<>();
        playlists = new ArrayList<>();
    }

    public static Biblioteca getInstancia() {

        if (instancia == null) {
            instancia = new Biblioteca();
        }

        return instancia;
    }

    public void agregarAudio(String linea) {

        Audio audio = AudioFactory.crearAudio(linea);
        
        
        if (audio != null) {
            audios.add(audio);
        }
    }
    public java.util.ArrayList<Audio> getAudios() {
        return audios;   // la lista donde guardas lo que recibe agregarAudio(...)
    }
    private Clip clipActual;

    /** Detiene la canción actual (si hay) y reproduce la indicada. */
    public void reproducir(Audio audio) {
        try {
            detener();
            AudioInputStream ais = AudioSystem.getAudioInputStream(new java.io.File(audio.getRutaSonido()));
            clipActual = AudioSystem.getClip();
            clipActual.open(ais);
            clipActual.start();
        } catch (Exception ex) {
            System.out.println("No se pudo reproducir: " + audio.getRutaSonido());
            ex.printStackTrace();
        }
    }

    public void detener() {
        if (clipActual != null) {
            clipActual.stop();
            clipActual.close();
            clipActual = null;
        }
    }

    
    public long getPosicionMicros() {
        return clipActual == null ? 0 : clipActual.getMicrosecondPosition();
    }

    public long getDuracionMicros() {
        return clipActual == null ? 0 : clipActual.getMicrosecondLength();
    }
    
    public void cargarImagen(int i) {
    	String ruta = audios.get(i).getRutaPortada();
        try {
            imagenActual = ImageIO.read(new java.io.File(ruta));
        } catch (Exception ex) {
        	try {
            imagenActual = ImageIO.read(new java.io.File("materiales\\imagenes\\sinPortada.png"));
        	}catch (Exception e) {}
        }
    }

    
    public BufferedImage getImagen() {
        return imagenActual;
    }
    /** Salta a la posición indicada (0.0 a 1.0) de la canción actual. */
    public void saltarA(double proporcion) {
        if (clipActual != null) {
            double p = Math.max(0, Math.min(1, proporcion));
            clipActual.setMicrosecondPosition((long) (p * clipActual.getMicrosecondLength()));
        }
    }
}