package vista;

import controlador.Farmacia;
import javax.swing.*;
import java.awt.*;
import java.util.Arrays;

public final class Ventana extends JFrame {
    private final Farmacia farmacia;
    public Ventana(Farmacia farmacia) {
        super("FarmaControl · Gestión de farmacia");
        this.farmacia = farmacia;
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1020, 610);
        setMinimumSize(new Dimension(780, 480));
        setLocationRelativeTo(null);
        acceso();
    }
    private void acceso() {
        boolean inicio = !farmacia.instalado();
        JPanel fondo = new JPanel(new GridBagLayout());
        JPanel caja = new JPanel();
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));
        JLabel marca = new JLabel("FarmaControl");
        marca.setFont(marca.getFont().deriveFont(Font.BOLD, 31f));
        marca.setForeground(new Color(18, 93, 86));
        caja.add(marca);
        caja.add(new JLabel(inicio?"Primer inicio · define las claves de las dos cuentas":"Ingreso al sistema de farmacia"));
        JComboBox<String> usuario = new JComboBox<>(new String[]{"admin", "vendedor"});
        JPasswordField a = new JPasswordField(22), b = new JPasswordField(22);
        caja.add(inicio?Formularios.campos("Clave de admin", a, "Clave de vendedor", b):
            Formularios.campos("Usuario", usuario, "Contraseña", a));
        JLabel aviso = new JLabel(inicio?"Mínimo 8 caracteres; usa dos claves distintas.":" ");
        caja.add(aviso);
        JButton entrar = new JButton(inicio?"Guardar cuentas":"Ingresar");
        caja.add(entrar);
        entrar.addActionListener(e -> {
            char[] primera = a.getPassword(), segunda = b.getPassword();
            try {
                if (inicio) {
                    farmacia.instalar(primera, segunda);
                    acceso();
                } else {
                    farmacia.ingresar((String)usuario.getSelectedItem(), primera);
                    setContentPane(new PanelFarmacia(farmacia, () -> {
                        farmacia.salir();
                        acceso();
                    }));
                    getRootPane().setDefaultButton(null);
                    revalidate();
                    repaint();
                }
            } catch (Exception ex) {
                aviso.setText(Formularios.error(ex));
                a.setText("");
                b.setText("");
            } finally {
                Arrays.fill(primera, '\0');
                Arrays.fill(segunda, '\0');
            }
        });
        fondo.add(caja);
        setContentPane(fondo);
        getRootPane().setDefaultButton(entrar);
        revalidate();
        repaint();
    }
}
