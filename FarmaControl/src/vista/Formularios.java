package vista;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.format.DateTimeParseException;

final class Formularios {
    private Formularios() {}

    static JPanel campos(Object... pares) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBorder(new EmptyBorder(16, 14, 16, 14));
        for (int i = 0; i < pares.length; i += 2) {
            GridBagConstraints g = new GridBagConstraints();
            g.gridy = i / 2;
            g.gridx = 0;
            g.insets = new Insets(7, 6, 7, 16);
            g.anchor = GridBagConstraints.LINE_START;
            JLabel etiqueta = new JLabel(pares[i].toString());
            JComponent campo = (JComponent) pares[i + 1];
            etiqueta.setLabelFor(campo);
            p.add(etiqueta, g);
            g.gridx = 1;
            g.weightx = 1;
            g.fill = GridBagConstraints.HORIZONTAL;
            p.add(campo, g);
        }
        return p;
    }

    static boolean aceptar(Component padre, String titulo, Object... pares) {
        return JOptionPane.showConfirmDialog(padre, campos(pares), titulo, JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE) == JOptionPane.OK_OPTION;
    }

    static String error(Exception e) {
        if (e instanceof DateTimeParseException) {
            return "Fecha inválida: usa el formato AAAA-MM-DD (por ejemplo, 2027-06-15) y una fecha real del calendario.";
        }
        if (e instanceof NumberFormatException) {
            return "Valor numérico inválido: en unidades o stock mínimo escribe un número entero (sin decimales ni letras); "
                + "en precio o costo escribe un número válido (usa punto o coma para decimales, por ejemplo 12.50).";
        }
        if (e instanceof ArithmeticException) {
            return "El valor o la cantidad supera el límite permitido.";
        }
        String detalle = e.getLocalizedMessage();
        if (detalle == null || detalle.isBlank()) {
            return "No se pudo completar la operación. Revisa los datos ingresados.";
        }
        if (detalle.contains("importe")) {
            return detalle + " Revisa que el precio o costo sea mayor que 0 y tenga como máximo 2 decimales.";
        }
        if (detalle.contains("cantidad")) {
            return detalle + " Debe ser un número entero mayor que 0.";
        }
        
        if (detalle.contains("mínimo")) {
            return "El stock mínimo debe ser un número entero de 0 o más (sin decimales ni letras).";
        }
        if (detalle.contains("vencidos")) {
            return "No se puede registrar una compra con fecha de caducidad anterior a la fecha actual.";
        }
        if (detalle.contains("Stock vigente insuficiente")) {
            return "No hay suficientes unidades disponibles en lotes vigentes para completar la venta.";
        }
        return detalle;
    }
}
