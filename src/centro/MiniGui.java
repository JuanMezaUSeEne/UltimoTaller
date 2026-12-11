package centro;

import javax.swing.*;

/** Base de las ventanas auxiliares: se crean una sola vez y luego solo se muestran u ocultan. */
public abstract class MiniGui {

    protected final JFrame propietario;
    protected JDialog ventana;

    public MiniGui(JFrame propietario) {
        this.propietario = propietario;
    }

    /** Cada subclase construye su ventana. */
    protected abstract JDialog crear();

    public void mostrar() {
        if (ventana == null) {
            ventana = crear();
        }
        ventana.setVisible(true);
        ventana.toFront();
    }

    public void ocultar() {
        if (ventana != null) {
            ventana.setVisible(false);
        }
    }
}