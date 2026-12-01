package vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

final class Formularios {
    private Formularios() {}
    static JPanel campos(Object...pares) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(12, 8, 12, 8));
        for (int i = 0; i<pares.length; i += 2) {
            GridBagConstraints g = new GridBagConstraints();
            g.gridy = i/2;
            g.gridx = 0;
            g.insets = new Insets(4, 4, 4, 12);
            g.anchor = GridBagConstraints.LINE_START;
            JLabel etiqueta = new JLabel(pares[i].toString());
            JComponent campo = (JComponent)pares[i+1];
            etiqueta.setLabelFor(campo);
            p.add(etiqueta, g);
            g.gridx = 1;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            p.add(campo, g);
        }
        return p;
    }
    static boolean aceptar(Component padre, String titulo, Object...pares) {
        return JOptionPane.showConfirmDialog(padre, campos(pares), titulo, JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }
    static String error(Exception e) {
        if (e instanceof NumberFormatException) return "Escribe un número válido en los campos de cantidad, precio o mínimo.";
        if (e instanceof java.time.format.DateTimeParseException) return "Usa una fecha válida en formato AAAA-MM-DD.";
        if (e instanceof ArithmeticException) return "La cantidad supera el límite admitido.";
        return e.getLocalizedMessage() == null?"No se pudo completar la operación.":e.getLocalizedMessage();
    }
}
