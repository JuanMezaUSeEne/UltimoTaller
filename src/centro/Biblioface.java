package centro;

import java.awt.image.BufferedImage;
import java.util.ArrayList;

import audios.Audio;


public interface Biblioface {

    
    static Biblioteca obtener() {
        return Biblioteca.getInstancia();
    }

    
    void agregarAudio(String linea);
    ArrayList<Audio> getAudios();
    Audio getAudioActual();

    
    void reproducir(Audio audio);
    void detener();
    void alternarPausa();
    boolean estaReproduciendo();
    void saltarA(double proporcion);
    long getPosicionMicros();
    long getDuracionMicros();

    
    void cargarImagen(int i);
    BufferedImage getImagen();
}