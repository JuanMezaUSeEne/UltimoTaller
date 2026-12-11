package centro;

import java.awt.image.BufferedImage;
import javax.swing.JLabel;

/** Estrategia para mostrar una imagen en una etiqueta. */
public interface TransicionImagen {

    /** Muestra la imagen en la etiqueta (con la transición que implemente). */
    void mostrar(JLabel etiqueta, BufferedImage imagen);

    /** Cancela una transición en curso. */
    void cancelar();
}