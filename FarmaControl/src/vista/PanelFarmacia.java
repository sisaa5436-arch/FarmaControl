package vista;

import controlador.Farmacia;
import static modelo.Entidades.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.function.Supplier;
import static vista.Formularios.*;

/** Navegación de sesión; cada pestaña conserva su tabla al actualizar los datos. */
public final class PanelFarmacia extends JPanel {
    private final Farmacia farmacia;
    private final JTabbedPane tabs = new JTabbedPane();
    private final java.util.List<Runnable> refrescos = new java.util.ArrayList<>();
    private final JLabel estado = new JLabel();
    private interface Accion {
        void ejecutar() throws Exception;
    }

    public PanelFarmacia(Farmacia farmacia, Runnable salir) {
        super(new BorderLayout(0, 12));
        this.farmacia = farmacia;
        setBorder(new EmptyBorder(16, 20, 12, 20));
        JPanel cab = new JPanel(new BorderLayout());
        JLabel marca = new JLabel("FarmaControl");
        marca.setFont(marca.getFont().deriveFont(Font.BOLD, 26f));
        marca.setForeground(new Color(18, 93, 86));
        cab.add(marca, BorderLayout.WEST);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        acciones.add(new JLabel(farmacia.admin()?"Administrador":"Vendedor"));
        if (farmacia.admin() && farmacia.productos().isEmpty() && farmacia.clientes().isEmpty() && farmacia.proveedores().isEmpty()) {
            JButton demo = new JButton("Cargar ejemplo");
            demo.addActionListener(e -> {
                if (JOptionPane.showConfirmDialog(this, "¿Agregar dos productos, lotes y contactos ficticios?",
                    "Datos de práctica", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
                try {
                    farmacia.cargarEjemplo();
                    refrescar();
                    demo.setVisible(false);
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(this, error(ex));
                }
            });
            acciones.add(demo);
        }
        JButton cerrar = new JButton("Cerrar sesión");
        cerrar.addActionListener(e -> salir.run());
        acciones.add(cerrar);
        cab.add(acciones, BorderLayout.EAST);
        add(cab, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        pestaña("Inventario", "Unidades disponibles para venta; los lotes vencidos quedan excluidos.",
            new String[]{"Código", "Producto", "Categoría", "Precio USD", "Stock vigente", "Mínimo", "Receta"},
            () -> farmacia.productos().stream().map(p -> new Object[]{p.codigo(), p.nombre(), p.categoria(), p.precio(),
            farmacia.stock(p.codigo()), p.minimo(), p.receta()?"Sí":"No"}).toList(),
            farmacia.admin()?boton("Nuevo producto", this::producto):null);
        pestaña("Lotes", "Inventario físico por producto y fecha de caducidad.",
            new String[]{"Producto", "Lote", "Caduca", "Unidades"},
            () -> farmacia.lotes().stream().map(l -> new Object[]{l.producto(), l.numero(), l.caduca(), l.cantidad()}).toList(),
            farmacia.admin()?boton("Registrar lote inicial", () -> recepcion(false)):null);
        pestaña("Clientes", "Clientes disponibles en el punto de venta.", new String[]{"Código", "Nombre"},
            () -> personas(farmacia.clientes()), boton("Nuevo cliente", () -> persona(false)));
        if (farmacia.admin()) {
            pestaña("Proveedores", "Proveedores disponibles para registrar compras.", new String[]{"Código", "Nombre"},
                () -> personas(farmacia.proveedores()), boton("Nuevo proveedor", () -> persona(true)));
            operaciones("Compras", "Compra", "Registrar compra", () -> recepcion(true));
        }
        operaciones("Ventas", "Venta", "Nueva venta", this::venta);
        pestaña("Alertas", "Caducidad: próximos 30 días, inclusive. Stock: disponible menor o igual al mínimo.",
            new String[]{"Alerta", "Producto", "Detalle"},
            () -> farmacia.alertas().stream().map(a -> new Object[]{a.tipo(), a.producto(), a.detalle()}).toList(), null);
        add(estado, BorderLayout.SOUTH);
        refrescar();
    }
    private List<Object[]> personas(List<Persona> personas) {
        return personas.stream().map(p -> new Object[]{p.codigo(), p.nombre()}).toList();
    }
    private void operaciones(String tab, String tipo, String accion, Accion funcion) {
        pestaña(tab, "Cada fila identifica el lote utilizado y el importe correspondiente.",
            new String[]{"N.º", "Fecha", tipo.equals("Venta")?"Cliente":"Proveedor", "Producto", "Lote", "Unidades", "Importe USD"},
            () -> farmacia.movimientos().stream().filter(m -> m.tipo().equals(tipo)).map(m -> new Object[]{m.referencia(),
            m.fecha(), m.persona(), m.producto(), m.lote(), m.unidades(), m.importe()}).toList(), boton(accion, funcion));
    }
    private JButton boton(String texto, Accion a) {
        JButton b = new JButton(texto);
        b.addActionListener(e -> {
            try {
                a.ejecutar();
                refrescar();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, error(ex), "Revisa la operación", JOptionPane.WARNING_MESSAGE);
            }
        });
        return b;
    }
    private void pestaña(String titulo, String descripcion, String[] columnas, Supplier<List<Object[]>> filas, JButton accion) {
        JPanel panel = new JPanel(new BorderLayout(0, 8));
        panel.setBorder(new EmptyBorder(10, 8, 8, 8));
        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.add(new JLabel(descripcion));
        if (accion != null) barra.add(accion, BorderLayout.EAST);
        panel.add(barra, BorderLayout.NORTH);
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int columna) {
                return false;
            }
        };
        JTable tabla = new JTable(modelo);
        tabla.setRowHeight(26);
        tabla.setFillsViewportHeight(true);
        tabla.setAutoCreateRowSorter(true);
        panel.add(new JScrollPane(tabla));
        tabs.addTab(titulo, panel);
        refrescos.add(() -> {
            modelo.setRowCount(0);
            for (Object[] fila:filas.get()) modelo.addRow(fila);
        });
    }
    private void refrescar() {
        refrescos.forEach(Runnable::run);
        estado.setText("Fecha: "+farmacia.hoy()+"     |     Alertas activas: "+farmacia.alertas().size());
    }
    private JTextField campo(String texto) {
        return new JTextField(texto, 22);
    }
    private <T> JComboBox<T> selector(List<T> lista, String falta) {
        if (lista.isEmpty()) throw new IllegalArgumentException(falta);
        JComboBox<T> combo = new JComboBox<>();
        lista.forEach(combo::addItem);
        return combo;
    }
    private void producto() throws Exception {
        JTextField codigo = campo(""), nombre = campo(""), precio = campo(""), minimo = campo("0");
        JComboBox<Categoria> categoria = new JComboBox<>(Categoria.values());
        JCheckBox receta = new JCheckBox("Requiere receta");
        if (aceptar(this, "Registrar producto", "Código", codigo, "Nombre", nombre, "Categoría", categoria,
            "Precio de venta (USD)", precio, "Stock mínimo", minimo, "Dispensación", receta))
        farmacia.producto(codigo.getText(), nombre.getText(), (Categoria)categoria.getSelectedItem(),
            precio.getText(), minimo.getText(), receta.isSelected());
    }
    private void persona(boolean proveedor) throws Exception {
        JTextField codigo = campo(""), nombre = campo("");
        if (aceptar(this, proveedor?"Registrar proveedor":"Registrar cliente", "Código", codigo, "Nombre", nombre))
        farmacia.persona(proveedor, codigo.getText(), nombre.getText());
    }
    private void recepcion(boolean compra) throws Exception {
        var productos = selector(farmacia.productos(), "Registra primero un producto en Inventario.");
        var prov = compra?selector(farmacia.proveedores(), "Registra primero un proveedor."):null;
        JTextField lote = campo(""), vence = campo(""), cantidad = campo(""), costo = campo("");
        Object[] comunes = {"Producto", productos, "Número de lote", lote, "Caducidad (AAAA-MM-DD)", vence, "Unidades", cantidad};
        Object[] datos = compra?new Object[]{"Proveedor", prov, "Producto", productos, "Número de lote", lote,
        "Caducidad (AAAA-MM-DD)", vence, "Unidades", cantidad, "Costo unitario (USD)", costo}:comunes;
        if (!aceptar(this, compra?"Registrar compra":"Registrar lote inicial", datos)) return;
        String prod = ((Producto)productos.getSelectedItem()).codigo();
        if (compra) farmacia.compra(prod, lote.getText(), vence.getText(), cantidad.getText(),
            ((Persona)prov.getSelectedItem()).codigo(), costo.getText());
        else farmacia.lote(prod, lote.getText(), vence.getText(), cantidad.getText());
    }
    private void venta() throws Exception {
        var productos = selector(farmacia.productos(), "El administrador debe registrar productos y lotes.");
        var clientes = selector(farmacia.clientes(), "Registra primero un cliente en Clientes.");
        JTextField cantidad = campo("1");
        JCheckBox receta = new JCheckBox("Receta presentada y revisada");
        JLabel detalle = new JLabel();
        Runnable actualizar = () -> {
            Producto p = (Producto)productos.getSelectedItem();
            detalle.setText("USD "+p.precio()+" / ud.   ·   "+farmacia.stock(p.codigo())+" disponibles");
            receta.setSelected(false);
            receta.setEnabled(p.receta());
        };
        productos.addActionListener(e -> actualizar.run());
        actualizar.run();
        if (!aceptar(this, "Nueva venta", "Cliente", clientes, "Producto", productos, "Precio y stock", detalle,
            "Unidades", cantidad, "Receta", receta)) return;
        var lineas = farmacia.venta(((Producto)productos.getSelectedItem()).codigo(), cantidad.getText(),
            ((Persona)clientes.getSelectedItem()).codigo(), receta.isSelected());
        BigDecimal total = BigDecimal.ZERO;
        StringBuilder ticket = new StringBuilder("Venta "+lineas.get(0).referencia()+"\n");
        for (Movimiento l:lineas) {
            ticket.append("Lote ").append(l.lote()).append(": ").append(l.unidades())
            .append(" ud.  ·  USD ").append(l.importe()).append("\n");
            total = total.add(l.importe());
        }
        JOptionPane.showMessageDialog(this, ticket+"Total: USD "+total, "Venta registrada", JOptionPane.INFORMATION_MESSAGE);
    }
}
