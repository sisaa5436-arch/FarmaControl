package vista;

import controlador.Farmacia;
import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.AffineTransform;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.beans.Beans;
import java.util.Arrays;

public final class Ventana extends JFrame {
    private static final Color VERDE = new Color(18, 93, 86);
    private static final Color VERDE_FARMACIA = new Color(22, 163, 116);
    private static final Color AZUL = new Color(29, 108, 196);
    private static final Color AZUL_MARINO = new Color(11, 40, 82);
    private static final Color BORDE = new Color(205, 214, 226);

    private final Farmacia farmacia;
    public Ventana(Farmacia farmacia) {
        super("FarmaControl · Gestión de farmacia");
        this.farmacia = farmacia;
        setIconImage(Toolkit.getDefaultToolkit().getImage(Ventana.class.getResource("/vista/img/logo.png")));
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1240, 780);
        setMinimumSize(new Dimension(1020, 640));
        setLocationRelativeTo(null);
        acceso();
    }
    private void acceso() {
        boolean diseno = Beans.isDesignTime();
        boolean inicio = !diseno && !farmacia.instalado();

        JPanel fondo = new JPanel();
        setContentPane(fondo);
        fondo.setLayout(new GridLayout(1, 2, 0, 0));

        PanelIlustracion izquierda = new PanelIlustracion();
        izquierda.setBorder(new EmptyBorder(40, 48, 48, 48));
        izquierda.setLayout(new BorderLayout(0, 0));
        fondo.add(izquierda);

        JPanel marcaIzquierda = new JPanel();
        marcaIzquierda.setOpaque(false);
        marcaIzquierda.setLayout(new FlowLayout(FlowLayout.LEFT, 0, 0));
        izquierda.add(marcaIzquierda, BorderLayout.NORTH);

        Logo logo = new Logo();
        logo.setBackground(Color.WHITE);
        logo.setForeground(new Color(18, 93, 86));
        marcaIzquierda.add(logo);

        JLabel marca = new JLabel("FarmaControl");
        marca.setBorder(new EmptyBorder(0, 12, 0, 0));
        marca.setFont(new Font("Segoe UI", Font.BOLD, 22));
        marca.setForeground(Color.WHITE);
        marcaIzquierda.add(marca);

        JPanel lema = new JPanel();
        lema.setOpaque(false);
        lema.setLayout(new BoxLayout(lema, BoxLayout.Y_AXIS));
        izquierda.add(lema, BorderLayout.SOUTH);

        lema.add(Box.createVerticalStrut(8));

        PanelSuave derecha = new PanelSuave();
        derecha.setLayout(new GridBagLayout());
        fondo.add(derecha);

        Columna caja = new Columna();
        caja.setLayout(new BoxLayout(caja, BoxLayout.Y_AXIS));
        GridBagConstraints gbc_caja = new GridBagConstraints();
        gbc_caja.gridx = 0;
        gbc_caja.gridy = 0;
        derecha.add(caja, gbc_caja);

        BarraAcento acento = new BarraAcento();
        acento.setAlignmentX(Component.LEFT_ALIGNMENT);
        acento.setPreferredSize(new Dimension(48, 5));
        acento.setMaximumSize(new Dimension(48, 5));
        caja.add(acento);

        caja.add(Box.createVerticalStrut(18));

        JLabel titulo = new JLabel(inicio?"Configuración":"Iniciar sesión");
        titulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        titulo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        titulo.setForeground(new Color(17, 37, 64));
        caja.add(titulo);

        JLabel subtitulo = new JLabel(inicio?"Bienvenido":"Ingreso al sistema de farmacia");
        subtitulo.setAlignmentX(Component.LEFT_ALIGNMENT);
        subtitulo.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitulo.setForeground(new Color(110, 122, 135));
        caja.add(subtitulo);

        caja.add(Box.createVerticalStrut(30));

        JPanel filaUsuario = new JPanel();
        filaUsuario.setOpaque(false);
        filaUsuario.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaUsuario.setBorder(new EmptyBorder(0, 0, 14, 0));
        filaUsuario.setLayout(new BorderLayout(0, 6));
        caja.add(filaUsuario);

        JLabel lblUsuario = new JLabel("Usuario");
        lblUsuario.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblUsuario.setForeground(new Color(17, 37, 64));
        filaUsuario.add(lblUsuario, BorderLayout.NORTH);

        JComboBox<String> usuario = new JComboBox<>();
        usuario.setModel(new DefaultComboBoxModel<>(new String[]{"admin", "vendedor"}));
        usuario.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        usuario.setPreferredSize(new Dimension(200, 40));
        lblUsuario.setLabelFor(usuario);
        filaUsuario.add(usuario, BorderLayout.CENTER);

        JPanel filaClave = new JPanel();
        filaClave.setOpaque(false);
        filaClave.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaClave.setBorder(new EmptyBorder(0, 0, 14, 0));
        filaClave.setLayout(new BorderLayout(0, 6));
        caja.add(filaClave);

        JLabel lblClave = new JLabel(inicio?"Clave de admin":"Contraseña");
        lblClave.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblClave.setForeground(new Color(17, 37, 64));
        filaClave.add(lblClave, BorderLayout.NORTH);

        CampoClave a = new CampoClave();
        lblClave.setLabelFor(a);
        filaClave.add(a, BorderLayout.CENTER);

        JPanel filaVendedor = new JPanel();
        filaVendedor.setOpaque(false);
        filaVendedor.setAlignmentX(Component.LEFT_ALIGNMENT);
        filaVendedor.setBorder(new EmptyBorder(0, 0, 14, 0));
        filaVendedor.setLayout(new BorderLayout(0, 6));
        caja.add(filaVendedor);

        JLabel lblVendedor = new JLabel("Clave de vendedor");
        lblVendedor.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblVendedor.setForeground(new Color(17, 37, 64));
        filaVendedor.add(lblVendedor, BorderLayout.NORTH);

        CampoClave b = new CampoClave();
        lblVendedor.setLabelFor(b);
        filaVendedor.add(b, BorderLayout.CENTER);

        filaUsuario.setVisible(diseno || !inicio);
        filaVendedor.setVisible(diseno || inicio);

        JLabel aviso = new JLabel(inicio?"Mínimo 8 caracteres; usa dos claves distintas.":" ");
        aviso.setAlignmentX(Component.LEFT_ALIGNMENT);
        aviso.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        aviso.setForeground(new Color(110, 122, 135));
        caja.add(aviso);

        caja.add(Box.createVerticalStrut(18));

        BotonRedondo entrar = new BotonRedondo();
        entrar.setText(inicio?"Guardar cuentas":"Ingresar");
        caja.add(entrar);

        caja.add(Box.createVerticalStrut(22));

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
                aviso.setForeground(new Color(192, 57, 43));
                a.setText("");
                b.setText("");
            } finally {
                Arrays.fill(primera, '\0');
                Arrays.fill(segunda, '\0');
            }
        });
        getRootPane().setDefaultButton(entrar);
        revalidate();
        repaint();
    }

    public static class PanelIlustracion extends JPanel {
        private Timer reloj;
        private double tiempo, ratonX, ratonY, destinoX, destinoY;
        public PanelIlustracion() {
            setOpaque(true);
            MouseAdapter raton = new MouseAdapter() {
                @Override public void mouseMoved(MouseEvent e) {
                    destinoX = e.getX()*2.0/Math.max(1, getWidth())-1;
                    destinoY = e.getY()*2.0/Math.max(1, getHeight())-1;
                }
                @Override public void mouseExited(MouseEvent e) {
                    destinoX = 0;
                    destinoY = 0;
                }
            };
            addMouseListener(raton);
            addMouseMotionListener(raton);
        }
        @Override public void addNotify() {
            super.addNotify();
            if (Beans.isDesignTime() || reloj != null) return;
            reloj = new Timer(33, e -> {
                tiempo += 0.033;
                ratonX += (destinoX-ratonX)*0.08;
                ratonY += (destinoY-ratonY)*0.08;
                repaint();
            });
            reloj.start();
        }
        @Override public void removeNotify() {
            if (reloj != null) {
                reloj.stop();
                reloj = null;
            }
            super.removeNotify();
        }
        private Graphics2D desplazar(Graphics2D g, double profundidad, double flota, double fase) {
            Graphics2D capa = (Graphics2D)g.create();
            capa.translate(-ratonX*profundidad, -ratonY*profundidad+Math.sin(tiempo*1.3+fase)*flota);
            return capa;
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setPaint(new GradientPaint(0, 0, AZUL_MARINO, w, h, new Color(8, 72, 62)));
            g2.fillRect(0, 0, w, h);
            mancha(g2, w*0.95, h*0.05, w*0.85, new Color(40, 120, 215, 170));
            mancha(g2, w*0.15, 0, w*0.5, new Color(30, 90, 170, 110));
            mancha(g2, w*0.05, h*0.6, w*0.7, new Color(22, 163, 116, 120));
            mancha(g2, w*0.9, h, w*0.7, new Color(12, 120, 90, 150));
            g2.setColor(new Color(255, 255, 255, 12));
            for (int x = 12; x<w; x += 24)
                for (int y = 12; y<h; y += 24)
                    g2.fillOval(x, y, 2, 2);

            double libre = h-90-60;
            double s = Math.min(1.6, Math.min((w-60)/380.0, libre/320.0));
            if (s<=0) {
                g2.dispose();
                return;
            }
            g2.translate(w/2.0, 90+libre/2);
            g2.scale(s, s);

            Graphics2D luz = desplazar(g2, 3, 0, 0);
            mancha(luz, 0, 0, 230, new Color(255, 255, 255, 45));
            luz.dispose();

            Graphics2D anillos = desplazar(g2, 6, 2, 0.5);
            anillos.setStroke(new BasicStroke(1.5f));
            anillos.setColor(new Color(255, 255, 255, 70));
            anillos.draw(new Ellipse2D.Double(-150, -150, 300, 300));
            anillos.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 1f, new float[]{4, 8}, 0));
            anillos.setColor(new Color(255, 255, 255, 55));
            anillos.draw(new Ellipse2D.Double(-118, -118, 236, 236));
            anillos.dispose();

            Graphics2D centro = desplazar(g2, 10, 6, 0);
            Ellipse2D disco = new Ellipse2D.Double(-88, -88, 176, 176);
            sombra(centro, disco, 8);
            centro.setPaint(new GradientPaint(-88, -88, VERDE_FARMACIA, 88, 88, AZUL));
            centro.fill(disco);
            centro.setPaint(new GradientPaint(0, -88, new Color(255, 255, 255, 70), 0, 10, new Color(255, 255, 255, 0)));
            centro.fill(new Ellipse2D.Double(-70, -82, 140, 90));
            centro.setColor(new Color(5, 30, 60, 60));
            cruz(centro, 0, 5, 104);
            centro.setColor(Color.WHITE);
            cruz(centro, 0, 0, 104);
            centro.dispose();

            Graphics2D satCapsula = desplazar(g2, 18, 8, 1.2);
            Ellipse2D capsulaFondo = new Ellipse2D.Double(-176, -26, 52, 52);
            sombra(satCapsula, capsulaFondo, 4);
            satCapsula.setColor(Color.WHITE);
            satCapsula.fill(capsulaFondo);
            capsula(satCapsula, -150, 0, -40, 34, 14);
            satCapsula.dispose();

            Graphics2D satCorazon = desplazar(g2, 16, 8, 2.4);
            Ellipse2D corazonFondo = new Ellipse2D.Double(80, -132, 52, 52);
            sombra(satCorazon, corazonFondo, 4);
            satCorazon.setColor(Color.WHITE);
            satCorazon.fill(corazonFondo);
            satCorazon.setColor(new Color(230, 80, 100));
            Path2D corazon = new Path2D.Double();
            corazon.moveTo(106, -95);
            corazon.curveTo(86, -108, 96, -122, 106, -112);
            corazon.curveTo(116, -122, 126, -108, 106, -95);
            satCorazon.fill(corazon);
            satCorazon.dispose();

            Graphics2D satMarca = desplazar(g2, 20, 8, 3.6);
            Ellipse2D marcaFondo = new Ellipse2D.Double(80, 80, 52, 52);
            sombra(satMarca, marcaFondo, 4);
            satMarca.setColor(Color.WHITE);
            satMarca.fill(marcaFondo);
            satMarca.setColor(VERDE_FARMACIA);
            satMarca.setStroke(new BasicStroke(4f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D marca = new Path2D.Double();
            marca.moveTo(96, 106);
            marca.lineTo(103, 114);
            marca.lineTo(117, 98);
            satMarca.draw(marca);
            satMarca.dispose();

            double[][] cruces = {{-170, -120, 14}, {175, 10, 12}, {-120, 150, 10}};
            for (int i = 0; i<cruces.length; i++) {
                Graphics2D brillo = desplazar(g2, 26, 5, i*1.7);
                brillo.setColor(new Color(255, 255, 255, 80));
                cruz(brillo, cruces[i][0], cruces[i][1], cruces[i][2]);
                brillo.dispose();
            }
            g2.dispose();
        }
        private static void sombra(Graphics2D g, Shape forma, int capas) {
            for (int i = 0; i<capas; i++) {
                g.setColor(new Color(5, 20, 45, 14));
                g.fill(AffineTransform.getTranslateInstance(0, 6+i).createTransformedShape(forma));
            }
        }
        private static void capsula(Graphics2D g, double x, double y, double grados, double largo, double ancho) {
            Graphics2D c = (Graphics2D)g.create();
            c.translate(x, y);
            c.rotate(Math.toRadians(grados));
            RoundRectangle2D forma = new RoundRectangle2D.Double(-largo/2, -ancho/2, largo, ancho, ancho, ancho);
            c.setColor(AZUL);
            c.fill(forma);
            c.clip(new Rectangle2D.Double(-largo/2, -ancho/2, largo/2, ancho));
            c.setColor(VERDE_FARMACIA);
            c.fill(forma);
            c.dispose();
        }
        private static void cruz(Graphics2D g, double x, double y, double t) {
            g.fill(new RoundRectangle2D.Double(x-t*0.18, y-t/2, t*0.36, t, t*0.2, t*0.2));
            g.fill(new RoundRectangle2D.Double(x-t/2, y-t*0.18, t, t*0.36, t*0.2, t*0.2));
        }
    }

    private static void mancha(Graphics2D g, double x, double y, double radio, Color color) {
        Color medio = new Color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha()/2);
        Color nada = new Color(color.getRed(), color.getGreen(), color.getBlue(), 0);
        g.setPaint(new RadialGradientPaint(new Point2D.Double(x, y), (float)radio,
            new float[]{0f, 0.45f, 1f}, new Color[]{color, medio, nada}));
        g.fill(new Ellipse2D.Double(x-radio, y-radio, radio*2, radio*2));
    }

    public static class PanelSuave extends JPanel {
        public PanelSuave() {
            setOpaque(true);
            setBackground(new Color(250, 252, 255));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(getBackground());
            g2.fillRect(0, 0, w, h);
            mancha(g2, w, 0, w*0.75, new Color(120, 170, 240, 70));
            mancha(g2, 0, h, w*0.65, new Color(110, 210, 170, 70));
            mancha(g2, w*0.95, h*0.92, w*0.35, new Color(150, 190, 245, 45));
            g2.dispose();
        }
    }

    public static class BarraAcento extends JPanel {
        public BarraAcento() {
            setOpaque(false);
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setPaint(new GradientPaint(0, 0, VERDE_FARMACIA, getWidth(), 0, AZUL));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), getHeight(), getHeight());
            g2.dispose();
        }
    }

    public static class Columna extends JPanel {
        public Columna() {
            setOpaque(false);
        }
        @Override public Dimension getPreferredSize() {
            return new Dimension(360, super.getPreferredSize().height);
        }
    }

    public static class Logo extends JComponent {
        public Logo() {
            setBackground(VERDE);
            setForeground(Color.WHITE);
            setPreferredSize(new Dimension(44, 44));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, 44, 44, 14, 14);
            g2.setColor(getForeground());
            g2.fillRoundRect(18, 9, 8, 26, 4, 4);
            g2.fillRoundRect(9, 18, 26, 8, 4, 4);
            g2.dispose();
        }
    }

    public static class BotonRedondo extends JButton {
        public BotonRedondo() {
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 15));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setAlignmentX(Component.LEFT_ALIGNMENT);
            setPreferredSize(new Dimension(200, 44));
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D)g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color inicio = VERDE_FARMACIA, fin = AZUL;
            if (getModel().isPressed()) {
                inicio = new Color(14, 112, 82);
                fin = new Color(20, 78, 150);
            } else if (getModel().isRollover()) {
                inicio = new Color(36, 182, 132);
                fin = new Color(56, 134, 224);
            }
            g2.setPaint(new GradientPaint(0, 0, inicio, getWidth(), 0, fin));
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class CampoClave extends JPasswordField {
        private static final Border NORMAL = BorderFactory.createCompoundBorder(
            new LineBorder(BORDE, 1, true), new EmptyBorder(8, 10, 8, 10));
        private static final Border ACTIVO = BorderFactory.createCompoundBorder(
            new LineBorder(AZUL, 2, true), new EmptyBorder(7, 9, 7, 9));
        public CampoClave() {
            setFont(new Font("Segoe UI", Font.PLAIN, 14));
            setBorder(NORMAL);
            setPreferredSize(new Dimension(200, 40));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) {
                    setBorder(ACTIVO);
                }
                @Override public void focusLost(FocusEvent e) {
                    setBorder(NORMAL);
                }
            });
        }
    }
}
