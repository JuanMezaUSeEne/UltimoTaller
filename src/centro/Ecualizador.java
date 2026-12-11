package centro;

import javax.swing.*;

/** Ventana auxiliar que contiene el panel eq. */
public class Ecualizador extends MiniGui {

    public Ecualizador(JFrame propietario) {
        super(propietario);
    }

    @Override
    protected JDialog crear() {
        JDialog dialogo = new JDialog(propietario, "Ecualizador", false);
        dialogo.setDefaultCloseOperation(JDialog.HIDE_ON_CLOSE);

        dialogo.setContentPane(new eq());   // el panel diseñado en NetBeans
        dialogo.pack();                     // toma el tamaño que pide el GroupLayout
        dialogo.setLocation(0, 0);

        return dialogo;
    }
}