package vista;

import controlador.Farmacia;
import static modelo.Entidades.*;
import static vista.Formularios.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.geom.Path2D;
import java.math.BigDecimal;
import java.util.List;
import java.util.ArrayList;
import java.util.function.Supplier;

public final class PanelFarmacia extends JPanel {
    private static final Color NAVY = new Color(17, 37, 64);
    private static final Color GRIS = new Color(102, 120, 141);
    private static final Color VERDE = new Color(22, 163, 116);
    private static final Color AZUL = new Color(29, 108, 196);
    private static final Color BORDE = new Color(214, 225, 236);
    private static final Font TEXTO = new Font("Segoe UI", Font.PLAIN, 13);
    private final Farmacia farmacia;
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = transparente(tarjetas);
    private final JPanel menu = transparente(null);
    private final ButtonGroup grupo = new ButtonGroup();
    private final List<Runnable> refrescos = new ArrayList<>();
    private final JLabel estado = etiqueta("", 12, false, GRIS);
    private final JLabel alertasPie = etiqueta("", 12, false, GRIS);
    private final JLabel productosTotal = etiqueta("0", 27, true, NAVY);
    private final JLabel unidadesTotal = etiqueta("0", 27, true, NAVY);
    private final JLabel alertasTotal = etiqueta("0", 27, true, NAVY);

    private interface Accion {
        void ejecutar() throws Exception;
    }

    public PanelFarmacia(Farmacia farmacia, Runnable salir) {
        super(new BorderLayout());
        this.farmacia = farmacia;
        setOpaque(false);
        setPreferredSize(new Dimension(1200, 720));
        add(cabecera(salir), BorderLayout.NORTH);
        JPanel cuerpo = transparente(new BorderLayout());
        cuerpo.add(lateral(), BorderLayout.WEST);
        JPanel derecha = transparente(new BorderLayout(0, 14));
        derecha.setBorder(new EmptyBorder(22, 24, 14, 24));
        contenido.setName("contenido");
        derecha.add(contenido, BorderLayout.CENTER);
        JPanel pie = transparente(new BorderLayout());
        pie.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, BORDE), new EmptyBorder(11, 2, 0, 2)));
        pie.add(estado, BorderLayout.WEST);
        pie.add(alertasPie, BorderLayout.EAST);
        derecha.add(pie, BorderLayout.SOUTH);
        cuerpo.add(derecha, BorderLayout.CENTER);
        add(cuerpo, BorderLayout.CENTER);

        pantalla("Inventario", "Gestión de productos y existencias.",
            "Los lotes vencidos se excluyen del stock disponible.",
            new String[]{"Código", "Producto", "Categoría", "Precio USD", "Stock vigente", "Mínimo", "Receta"},
            () -> farmacia.productos().stream().map(p -> new Object[]{p.codigo(), p.nombre(), p.categoria(),
                p.precio(), farmacia.stock(p.codigo()), p.minimo(), p.receta()?"Sí":"No"}).toList(),
            farmacia.admin()?boton("Nuevo producto", this::producto):null);
        pantalla("Lotes", "Control de existencias y fechas de caducidad.",
            "Inventario físico por producto y fecha de caducidad.",
            new String[]{"Producto", "Lote", "Caduca", "Unidades"},
            () -> farmacia.lotes().stream().map(l -> new Object[]{l.producto(), l.numero(), l.caduca(), l.cantidad()}).toList(),
            farmacia.admin()?boton("Registrar lote inicial", () -> recepcion(false)):null);
        pantalla("Clientes", "Contactos para el punto de venta.", "Clientes disponibles en el punto de venta.",
            new String[]{"Código", "Nombre"}, () -> personas(farmacia.clientes()),
            boton("Nuevo cliente", () -> persona(false)));
        if (farmacia.admin()) {
            pantalla("Proveedores", "Gestión de proveedores de la farmacia.",
                "Proveedores disponibles para registrar compras.", new String[]{"Código", "Nombre"},
                () -> personas(farmacia.proveedores()), boton("Nuevo proveedor", () -> persona(true)));
            operaciones("Compras", "Compra", "Registrar compra", () -> recepcion(true));
        }
        operaciones("Ventas", "Venta", "Nueva venta", this::venta);
        pantalla("Alertas", "Seguimiento de stock y caducidad.",
            "Caducidad: próximos 30 días, inclusive. Stock: disponible menor o igual al mínimo.",
            new String[]{"Alerta", "Producto", "Detalle"},
            () -> farmacia.alertas().stream().map(a -> new Object[]{a.tipo(), a.producto(), a.detalle()}).toList(), null);
        refrescar();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D p = (Graphics2D) g.create();
        p.setPaint(new GradientPaint(0, 0, new Color(247, 250, 255), getWidth(), getHeight(), new Color(233, 248, 242)));
        p.fillRect(0, 0, getWidth(), getHeight());
        p.dispose();
    }

    private JPanel cabecera(Runnable salir) {
        JPanel cab = new JPanel(new BorderLayout(20, 0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D p = (Graphics2D) g.create();
                p.setPaint(new LinearGradientPaint(0, 0, Math.max(1, getWidth()), 0,
                    new float[]{0f, 0.55f, 1f}, new Color[]{new Color(13, 62, 90), new Color(8, 137, 131), AZUL}));
                p.fillRect(0, 0, getWidth(), getHeight());
                p.dispose();
            }
        };
        cab.setBorder(new EmptyBorder(15, 24, 15, 24));
        JPanel marca = transparente(new FlowLayout(FlowLayout.LEFT, 12, 0));
        Ventana.Logo logo = new Ventana.Logo();
        logo.setBackground(Color.WHITE);
        logo.setForeground(new Color(18, 93, 86));
        marca.add(logo);
        JPanel textos = transparente(new GridLayout(2, 1, 0, 1));
        textos.add(etiqueta("FarmaControl", 24, true, Color.WHITE));
        textos.add(etiqueta("Gestión de farmacia", 12, false, new Color(218, 243, 246)));
        marca.add(textos);
        cab.add(marca, BorderLayout.WEST);
        JPanel acciones = transparente(new FlowLayout(FlowLayout.RIGHT, 12, 5));
        acciones.add(etiqueta(farmacia.admin()?"Administrador":"Vendedor", 13, true, Color.WHITE));
        if (farmacia.admin() && farmacia.productos().isEmpty() && farmacia.clientes().isEmpty() && farmacia.proveedores().isEmpty()) {
            Boton demo = new Boton("Cargar ejemplo", false);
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
        Boton cerrar = new Boton("Cerrar sesión", false);
        cerrar.setIcon(new Icono("Salir", NAVY, 18));
        cerrar.addActionListener(e -> salir.run());
        acciones.add(cerrar);
        cab.add(acciones, BorderLayout.EAST);
        return cab;
    }

    private JComponent lateral() {
        JPanel lateral = new JPanel(new BorderLayout(0, 18));
        lateral.setBackground(new Color(246, 252, 251));
        lateral.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 0, 1, BORDE), new EmptyBorder(24, 12, 16, 12)));
        lateral.setPreferredSize(new Dimension(190, 0));
        JLabel titulo = etiqueta("MENÚ PRINCIPAL", 10, true, GRIS);
        titulo.setBorder(new EmptyBorder(0, 12, 0, 0));
        lateral.add(titulo, BorderLayout.NORTH);
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setName("navegacion");
        JScrollPane scroll = new JScrollPane(menu);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        lateral.add(scroll, BorderLayout.CENTER);
        JLabel pie = etiqueta("Gestión de farmacia", 11, false, GRIS);
        pie.setBorder(new EmptyBorder(8, 12, 0, 0));
        lateral.add(pie, BorderLayout.SOUTH);
        return lateral;
    }

    private static JPanel transparente(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    private static JLabel etiqueta(String texto, int tamano, boolean negrita, Color color) {
        JLabel l = new JLabel(texto);
        l.setFont(new Font("Segoe UI", negrita?Font.BOLD:Font.PLAIN, tamano));
        l.setForeground(color);
        return l;
    }

    private List<Object[]> personas(List<Persona> personas) {
        return personas.stream().map(p -> new Object[]{p.codigo(), p.nombre()}).toList();
    }

    private void operaciones(String titulo, String tipo, String texto, Accion accion) {
        pantalla(titulo, tipo.equals("Venta")?"Registro y consulta de ventas.":"Recepción y consulta de compras.",
            "Cada fila identifica el lote utilizado y el importe correspondiente.",
            new String[]{"N.º", "Fecha", tipo.equals("Venta")?"Cliente":"Proveedor", "Producto", "Lote", "Unidades", "Importe USD"},
            () -> farmacia.movimientos().stream().filter(m -> m.tipo().equals(tipo)).map(m -> new Object[]{m.referencia(),
                m.fecha(), m.persona(), m.producto(), m.lote(), m.unidades(), m.importe()}).toList(), boton(texto, accion));
    }

    private JButton boton(String texto, Accion accion) {
        Boton b = new Boton(texto, true);
        b.setIcon(new Icono("Más", Color.WHITE, 18));
        b.addActionListener(e -> {
            try {
                accion.ejecutar();
                refrescar();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, error(ex), "Revisa la operación", JOptionPane.WARNING_MESSAGE);
            }
        });
        return b;
    }

    private void pantalla(String titulo, String subtitulo, String descripcion, String[] columnas,
            Supplier<List<Object[]>> filas, JButton accion) {
        JPanel pantalla = transparente(new BorderLayout(0, 18));
        pantalla.setName("pantalla." + titulo);
        JPanel superior = transparente(new BorderLayout(0, 18));
        JPanel fila = transparente(new BorderLayout(12, 0));
        JPanel titulos = transparente(new BorderLayout(0, 6));
        JPanel acento = new Ventana.BarraAcento();
        acento.setPreferredSize(new Dimension(52, 5));
        JPanel barra = transparente(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barra.add(acento);
        titulos.add(barra, BorderLayout.NORTH);
        titulos.add(etiqueta(titulo, 28, true, NAVY), BorderLayout.CENTER);
        titulos.add(etiqueta(subtitulo, 13, false, GRIS), BorderLayout.SOUTH);
        fila.add(titulos, BorderLayout.CENTER);
        if (accion != null) {
            JPanel derecha = transparente(new GridBagLayout());
            derecha.add(accion);
            fila.add(derecha, BorderLayout.EAST);
        }
        superior.add(fila, BorderLayout.NORTH);
        if (titulo.equals("Inventario")) superior.add(resumen(), BorderLayout.CENTER);
        pantalla.add(superior, BorderLayout.NORTH);

        Tarjeta tablaMarco = new Tarjeta();
        tablaMarco.setLayout(new BorderLayout(0, 14));
        tablaMarco.setBorder(new EmptyBorder(14, 14, 14, 14));
        JLabel aviso = etiqueta("<html>" + descripcion + "</html>", 12, false, new Color(32, 78, 101));
        aviso.setIcon(new Icono("Info", AZUL, 18));
        aviso.setIconTextGap(9);
        aviso.setBorder(new EmptyBorder(10, 12, 10, 12));
        aviso.setOpaque(true);
        aviso.setBackground(new Color(234, 247, 248));
        tablaMarco.add(aviso, BorderLayout.NORTH);
        DefaultTableModel modelo = new DefaultTableModel(columnas, 0) {
            @Override public boolean isCellEditable(int fila, int columna) { return false; }
            @Override public Class<?> getColumnClass(int columna) {
                for (int i = 0; i < getRowCount(); i++) {
                    Object v = getValueAt(i, columna);
                    if (v != null) return v.getClass();
                }
                return Object.class;
            }
        };
        JTable tabla = new JTable(modelo);
        tabla.setName("tabla." + titulo);
        tabla.setFont(TEXTO);
        tabla.setForeground(NAVY);
        tabla.setRowHeight(44);
        tabla.setFillsViewportHeight(true);
        tabla.setShowVerticalLines(false);
        tabla.setGridColor(new Color(232, 238, 245));
        tabla.setSelectionBackground(new Color(217, 239, 245));
        tabla.setSelectionForeground(NAVY);
        tabla.setAutoCreateRowSorter(true);
        tabla.setIntercellSpacing(new Dimension(0, 1));
        tabla.setDefaultRenderer(Object.class, new Celda());
        tabla.setDefaultRenderer(Number.class, new Celda());
        tabla.getTableHeader().setFont(TEXTO.deriveFont(Font.BOLD));
        tabla.getTableHeader().setPreferredSize(new Dimension(0, 37));
        tabla.getTableHeader().setReorderingAllowed(false);
        tabla.getTableHeader().setDefaultRenderer(new CabeceraTabla());
        for (int i = 0; i < columnas.length; i++) {
            String c = columnas[i];
            int ancho = c.equals("Producto") || c.equals("Nombre")?190:c.equals("Detalle")?390:
                c.equals("Categoría")?160:c.equals("Código") || c.equals("Receta") || c.equals("Mínimo")?76:120;
            tabla.getColumnModel().getColumn(i).setPreferredWidth(ancho);
            tabla.getColumnModel().getColumn(i).setMinWidth(Math.min(ancho, 95));
        }
        JScrollPane scroll = new JScrollPane(tabla);
        scroll.setColumnHeaderView(tabla.getTableHeader());
        scroll.setBorder(BorderFactory.createLineBorder(BORDE));
        scroll.getViewport().setBackground(Color.WHITE);
        tablaMarco.add(scroll, BorderLayout.CENTER);
        pantalla.add(tablaMarco, BorderLayout.CENTER);
        contenido.add(pantalla, titulo);

        MenuBoton enlace = new MenuBoton(titulo);
        enlace.setName("menu." + titulo);
        enlace.addActionListener(e -> tarjetas.show(contenido, titulo));
        grupo.add(enlace);
        menu.add(enlace);
        menu.add(Box.createVerticalStrut(6));
        if (grupo.getButtonCount() == 1) enlace.setSelected(true);
        refrescos.add(() -> {
            modelo.setRowCount(0);
            for (Object[] datos : filas.get()) modelo.addRow(datos);
        });
    }

    private JPanel resumen() {
        JPanel fila = transparente(new GridLayout(1, 3, 14, 0));
        fila.add(indicador("Productos registrados", productosTotal, "Inventario", VERDE));
        fila.add(indicador("Unidades vigentes", unidadesTotal, "Lotes", AZUL));
        fila.add(indicador("Alertas activas", alertasTotal, "Alertas", new Color(207, 70, 82)));
        return fila;
    }

    private JPanel indicador(String titulo, JLabel valor, String icono, Color color) {
        Tarjeta p = new Tarjeta();
        p.setLayout(new BorderLayout(14, 0));
        p.setBorder(new EmptyBorder(16, 16, 16, 16));
        JLabel dibujo = new JLabel(new Icono(icono, color, 32));
        dibujo.setPreferredSize(new Dimension(38, 42));
        p.add(dibujo, BorderLayout.WEST);
        JPanel textos = transparente(new BorderLayout(0, 3));
        textos.add(etiqueta(titulo, 12, false, NAVY), BorderLayout.NORTH);
        textos.add(valor, BorderLayout.CENTER);
        p.add(textos, BorderLayout.CENTER);
        return p;
    }

    private void refrescar() {
        refrescos.forEach(Runnable::run);
        productosTotal.setText(String.valueOf(farmacia.productos().size()));
        unidadesTotal.setText(String.valueOf(farmacia.productos().stream().mapToLong(p -> farmacia.stock(p.codigo())).sum()));
        int alertas = farmacia.alertas().size();
        alertasTotal.setText(String.valueOf(alertas));
        estado.setText("Fecha: " + farmacia.hoy());
        alertasPie.setText("Alertas activas: " + alertas);
    }

    private static class Tarjeta extends JPanel {
        Tarjeta() { setOpaque(false); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setColor(Color.WHITE);
            p.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
            p.setColor(BORDE);
            p.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 20, 20);
            p.dispose();
        }
    }

    private static class Boton extends JButton {
        private final boolean principal;
        Boton(String texto, boolean principal) {
            super(texto);
            this.principal = principal;
            setFont(TEXTO.deriveFont(Font.BOLD));
            setForeground(principal?Color.WHITE:NAVY);
            setOpaque(false);
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setBorder(new EmptyBorder(principal?12:8, 16, principal?12:8, 16));
            setIconTextGap(8);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            if (principal) {
                p.setPaint(new GradientPaint(0, 0, getModel().isPressed()?VERDE.darker():VERDE,
                    getWidth(), 0, getModel().isRollover()?AZUL.brighter():AZUL));
            } else p.setColor(getModel().isRollover()?new Color(227, 241, 248):Color.WHITE);
            p.fillRoundRect(0, 0, getWidth(), getHeight(), 13, 13);
            if (hasFocus()) {
                p.setColor(principal?Color.WHITE:AZUL);
                p.drawRoundRect(3, 3, getWidth()-7, getHeight()-7, 10, 10);
            }
            p.dispose();
            super.paintComponent(g);
        }
    }

    private static class MenuBoton extends JToggleButton {
        MenuBoton(String titulo) {
            super(titulo);
            setFont(TEXTO.deriveFont(15f));
            setForeground(NAVY);
            setIcon(new Icono(titulo, new Color(67, 88, 115), 22));
            setIconTextGap(12);
            setHorizontalAlignment(SwingConstants.LEFT);
            setBorder(new EmptyBorder(0, 14, 0, 8));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setPreferredSize(new Dimension(165, 46));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D p = (Graphics2D) g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color color = isSelected()?new Color(10, 116, 98):new Color(67, 88, 115);
            if (isSelected() || getModel().isRollover()) {
                p.setPaint(new GradientPaint(0, 0, new Color(219, 244, 233), getWidth(), 0, new Color(222, 241, 246)));
                p.fillRoundRect(0, 0, getWidth(), getHeight(), 13, 13);
            }
            if (isSelected()) {
                p.setColor(VERDE);
                p.fillRoundRect(0, 5, 4, getHeight()-10, 4, 4);
            }
            if (hasFocus()) {
                p.setColor(AZUL);
                p.drawRoundRect(2, 2, getWidth()-5, getHeight()-5, 10, 10);
            }
            p.dispose();
            setForeground(isSelected()?color:NAVY);
            setFont(TEXTO.deriveFont(isSelected()?Font.BOLD:Font.PLAIN, 15f));
            ((Icono)getIcon()).color = color;
            super.paintComponent(g);
        }
    }

    private static class CabeceraTabla extends DefaultTableCellRenderer {
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean s, boolean f, int r, int c) {
            super.getTableCellRendererComponent(t, v, s, f, r, c);
            setBackground(new Color(224, 237, 251));
            setForeground(NAVY);
            setFont(TEXTO.deriveFont(Font.BOLD));
            setBorder(new EmptyBorder(8, 12, 8, 12));
            String nombre = t.getColumnName(c);
            RowSorter<?> orden = t.getRowSorter();
            if (orden != null && !orden.getSortKeys().isEmpty()) {
                RowSorter.SortKey clave = orden.getSortKeys().get(0);
                if (clave.getColumn() == t.convertColumnIndexToModel(c))
                    setText(nombre + (clave.getSortOrder() == SortOrder.ASCENDING?" ↑":" ↓"));
            }
            setToolTipText(nombre);
            return this;
        }
    }

    private static class Celda extends DefaultTableCellRenderer {
        private Color insignia;
        Celda() { setOpaque(false); }
        @Override public Component getTableCellRendererComponent(JTable t, Object v, boolean seleccionada,
                boolean foco, int fila, int columna) {
            super.getTableCellRendererComponent(t, v, seleccionada, foco, fila, columna);
            insignia = null;
            setBorder(new EmptyBorder(8, 12, 8, 12));
            setFont(TEXTO);
            setForeground(NAVY);
            setBackground(seleccionada?t.getSelectionBackground():fila%2==0?Color.WHITE:new Color(247, 250, 254));
            String nombre = t.getColumnName(columna);
            setHorizontalAlignment(v instanceof Number?SwingConstants.RIGHT:SwingConstants.LEFT);
            if (v instanceof BigDecimal d) setText("$" + d.toPlainString());
            if (v instanceof Categoria c) setText(switch (c) {
                case MEDICAMENTO -> "Medicamento";
                case HIGIENE -> "Higiene";
                case PRIMEROS_AUXILIOS -> "Primeros auxilios";
            });
            if (nombre.equals("Stock vigente") && v instanceof Number n) {
                setFont(TEXTO.deriveFont(Font.BOLD));
                setForeground(n.longValue()==0?new Color(190, 48, 65):new Color(9, 125, 90));
                insignia = n.longValue()==0?new Color(255, 231, 234):new Color(222, 248, 233);
                if (n.longValue()==0) setText("0 · Sin stock");
                setHorizontalAlignment(SwingConstants.CENTER);
            }
            if (nombre.equals("Receta")) {
                setHorizontalAlignment(SwingConstants.CENTER);
                insignia = "Sí".equals(v)?new Color(222, 248, 233):new Color(233, 238, 245);
                if ("Sí".equals(v)) setForeground(new Color(9, 125, 90));
            }
            setToolTipText(getText());
            return this;
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D p = (Graphics2D)g.create();
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setColor(getBackground());
            p.fillRect(0, 0, getWidth(), getHeight());
            if (insignia != null) {
                int ancho = Math.min(getWidth()-6, getFontMetrics(getFont()).stringWidth(getText())+20);
                p.setColor(insignia);
                p.fillRoundRect((getWidth()-ancho)/2, (getHeight()-26)/2, ancho, 26, 12, 12);
            }
            p.dispose();
            super.paintComponent(g);
        }
    }

    private static class Icono implements Icon {
        private final String tipo;
        private Color color;
        private final int tamano;
        Icono(String tipo, Color color, int tamano) { this.tipo=tipo; this.color=color; this.tamano=tamano; }
        public int getIconWidth() { return tamano; }
        public int getIconHeight() { return tamano; }
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D p = (Graphics2D)g.create();
            p.translate(x, y);
            p.scale(tamano/24.0, tamano/24.0);
            p.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            p.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            p.setColor(color);
            switch (tipo) {
                case "Inventario" -> {
                    linea(p, 12,2, 3,7, 12,12, 21,7, 12,2);
                    linea(p, 3,7, 3,17, 12,22, 21,17, 21,7);
                    linea(p, 12,12, 12,22);
                }
                case "Lotes" -> {
                    linea(p, 12,3, 2,8, 12,13, 22,8, 12,3);
                    linea(p, 2,12, 12,17, 22,12);
                    linea(p, 2,16, 12,21, 22,16);
                }
                case "Clientes" -> {
                    p.drawOval(9,3,6,6); p.drawArc(5,12,14,16,0,180);
                    p.drawArc(2,4,5,6,60,230); p.drawArc(17,4,5,6,-110,230);
                    linea(p, 3,20, 3,17, 5,13); linea(p, 21,20, 21,17, 19,13);
                }
                case "Proveedores" -> {
                    p.drawRoundRect(2,5,12,12,2,2); linea(p,14,9,19,9,22,13,22,17,14,17);
                    p.drawOval(5,15,5,5); p.drawOval(16,15,5,5);
                }
                case "Compras" -> {
                    linea(p, 2,3, 5,3, 8,16, 19,16, 22,7, 6,7);
                    p.drawOval(8,19,2,2); p.drawOval(18,19,2,2);
                }
                case "Ventas" -> {
                    linea(p, 3,13, 13,3, 21,3, 21,11, 11,21, 3,13); p.drawOval(16,6,2,2);
                }
                case "Alertas" -> {
                    p.drawArc(6,4,12,14,0,180); linea(p,6,11,6,16,3,19,21,19,18,16,18,11);
                    p.drawArc(10,19,4,4,180,180); linea(p,12,2,12,4);
                }
                case "Más" -> { linea(p,12,4,12,20); linea(p,4,12,20,12); }
                case "Salir" -> {
                    linea(p,10,3,3,3,3,21,10,21); linea(p,8,12,21,12,17,8); linea(p,21,12,17,16);
                }
                default -> {
                    p.drawOval(3,3,18,18); linea(p,12,11,12,17); p.fillOval(11,6,2,2);
                }
            }
            p.dispose();
        }
        private static void linea(Graphics2D p, double... puntos) {
            Path2D trazo = new Path2D.Double();
            trazo.moveTo(puntos[0], puntos[1]);
            for (int i=2; i<puntos.length; i+=2) trazo.lineTo(puntos[i], puntos[i+1]);
            p.draw(trazo);
        }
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
