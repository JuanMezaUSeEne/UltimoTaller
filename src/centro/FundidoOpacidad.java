package centro;

import java.awt.image.BufferedImage;
import java.awt.Graphics2D;
import javax.swing.*;

/** Muestra la imagen con un fundido de opacidad de 0 a opacidadFinal. */
public class FundidoOpacidad implements TransicionImagen {

    private static int INTERVALO_MS = 25;

    private float opacidadFinal;
    private int duracionMs;
    private Timer temporizador;      // cada instancia tiene el suyo

    public FundidoOpacidad(float opacidadFinal, int duracionMs) {
        this.opacidadFinal = opacidadFinal;
        this.duracionMs = duracionMs;
    }

    @Override
    public void mostrar(JLabel etiqueta, BufferedImage base) {
        cancelar();

        int pasos = Math.max(1, duracionMs / INTERVALO_MS);
        int[] paso = {0};

        etiqueta.setIcon(null);
        etiqueta.setVisible(true);

        temporizador = new Timer(INTERVALO_MS, e -> {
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
        temporizador.start();
    }

    @Override
    public void cancelar() {
        if (temporizador != null) {
            temporizador.stop();
        }
    }
}