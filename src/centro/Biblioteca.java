package centro;


import java.util.ArrayList;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;

import audios.Audio;
import audios.Playlist;
import audios.PodcaStrat;
import audios.Reproduccion;
import audios.SiguienteTrack;
import audios.AudioFactory;

public class Biblioteca implements Biblioface {

    private static Biblioteca instancia;

    private ArrayList<Audio> audios;
    private ArrayList<Playlist> playlists;
    private BufferedImage imagenActual;
    private static Clip clipActual;
    private static boolean pausado = false;
    private Audio audioActual;
    private Reproduccion OrdReproduccion;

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

    public Audio getAudioActual() {
        return audioActual;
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
    

    /** Detiene la canción actual (si hay) y reproduce la indicada. */
    public void reproducir(Audio audio) {
        audioActual = audio;
        if(audioActual.getTipo().equals("podcast")) {
        	OrdReproduccion = new PodcaStrat();
        }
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
        if(clipActual.getMicrosecondPosition() >= clipActual.getMicrosecondLength()) {
        	
        	reproducir(audios.get(SiguienteTrack.señalar(audios, audioActual)));
        }
    }

    public void detener() {
        if (clipActual != null) {
            clipActual.stop();
            clipActual.close();
            clipActual = null;
        }
    }

    public  void alternarPausa() {
        if (clipActual == null) return;
        if (pausado) {
            if (clipActual.getMicrosecondPosition() >= clipActual.getMicrosecondLength()) {
                clipActual.setFramePosition(0);   // si ya había terminado, vuelve a empezar
            }
            clipActual.start();
            pausado = false;
        } else if (clipActual.isRunning()) {
            clipActual.stop();                    // stop() conserva la posición
            pausado = true;
        }
    }

    public boolean estaReproduciendo() {
        return clipActual != null && !pausado && clipActual.isRunning();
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