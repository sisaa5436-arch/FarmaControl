import controlador.Farmacia;
import modelo.Entidades.*;
import vista.PanelFarmacia;
import java.nio.file.*;
import java.time.*;
import java.util.*;
import javax.swing.*;
import java.awt.Component;
import java.awt.Container;

public class Pruebas {
    static final Clock RELOJ = Clock.fixed(Instant.parse("2030-05-10T12:00:00Z"), ZoneOffset.UTC);
    static final char[] A = "AdminPrueba1".toCharArray(), V = "VentaPrueba2".toCharArray();
    static int aprobadas;
    interface Paso {
        void run() throws Exception;
    }
    static void caso(String nombre, Paso paso) throws Exception {
        paso.run();
        aprobadas++;
        System.out.println("OK | "+nombre);
    }
    static void igual(Object a, Object b) {
        if (!Objects.equals(a, b)) throw new AssertionError("Esperado: "+b+"; obtenido: "+a);
    }
    static void rechaza(Paso p) throws Exception {
        try {
            p.run();
        } catch (IllegalArgumentException|IllegalStateException|java.time.format.DateTimeParseException e) {
            return;
        }
        throw new AssertionError("Debió rechazar la operación.");
    }
    static Component buscar(Component c, String nombre) {
        if (nombre.equals(c.getName())) return c;
        if (c instanceof Container k) for (Component h:k.getComponents()) {
            var t = buscar(h, nombre);
            if (t != null)return t;
        }
        return null;
    }
    static void panel(Farmacia f, boolean admin) throws Exception {
        SwingUtilities.invokeAndWait(() -> {
            var panel = new PanelFarmacia(f, () -> {});
            var menu = (JPanel)buscar(panel, "navegacion");
            var contenido = (JPanel)buscar(panel, "contenido");
            var botones = Arrays.stream(menu.getComponents()).filter(c -> c instanceof JToggleButton)
                .map(c -> (JToggleButton)c).toList();
            igual(botones.size(), admin?7:5);
            igual(contenido.getComponentCount(), admin?7:5);
            igual(buscar(menu, "menu.Compras") != null, admin);
            igual(buscar(menu, "menu.Proveedores") != null, admin);
            igual(buscar(menu, "menu.Ventas") != null, true);
            igual(buscar(contenido, "pantalla.Inventario").isVisible(), true);
            for (var boton : botones) {
                boton.doClick(0);
                igual(boton.isSelected(), true);
                igual(botones.stream().filter(AbstractButton::isSelected).count(), 1L);
                igual(Arrays.stream(contenido.getComponents()).filter(Component::isVisible).count(), 1L);
                igual(buscar(contenido, "pantalla." + boton.getText()).isVisible(), true);
                igual(buscar(contenido, "tabla." + boton.getText()) instanceof JTable, true);
            }
        });
    }
    public static void main(String[] args) throws Exception {
        Path dir = Files.createTempDirectory("farma-pruebas-");
        try (var f = new Farmacia(dir, RELOJ)) {
            caso("CP01 Acceso inicial y credenciales", () -> {
                rechaza(f::productos);
                f.instalar(A, V);
                rechaza(() -> f.ingresar("admin", V));
                igual(f.ingresar("admin", A), Rol.ADMINISTRADOR);
            });
            caso("CP02 Alta de productos y unicidad", () -> {
                f.cargarEjemplo();
                igual(f.productos().size(), 2);
                rechaza(() -> f.producto("g01", "Otra", Categoria.HIGIENE, "1", "0", false));
                rechaza(() -> f.producto("X", "X", Categoria.HIGIENE, "-1", "0", false));
                igual(f.productos().size(), 2);
            });
            caso("CP03 Lote inicial y fecha inválida", () -> {
                f.producto("Z", "Sin existencias", Categoria.HIGIENE, "3.00", "0", false);
                rechaza(() -> f.lote("Z", "B", "2030-02-30", "3"));
                igual(f.stock("Z"), 0L);
                igual(f.stock("G01"), 7L);
            });
            caso("CP04 FEFO con dos lotes e importe exacto", () -> {
                var m = f.venta("G01", "5", "C01", false);
                igual(m.size(), 2);
                igual(m.get(0).lote(), "CERCANO");
                igual(m.get(0).unidades(), 2);
                igual(m.get(1).lote(), "TARDIO");
                igual(m.get(1).unidades(), 3);
                igual(m.get(0).importe().add(m.get(1).importe()).toPlainString(), "12.50");
                igual(f.stock("G01"), 2L);
            });
            caso("CP05 Lote vencido y falta de stock sin cambios", () -> {
                f.lote("Z", "VIEJO", "2030-05-09", "20");
                int n = f.movimientos().size();
                rechaza(() -> f.venta("Z", "1", "C01", false));
                rechaza(() -> f.venta("G01", "3", "C01", false));
                igual(f.movimientos().size(), n);
                igual(f.stock("G01"), 2L);
            });
            caso("CP06 Stock mínimo y ventana de 30 días", () -> {
                f.lote("Z", "D30", "2030-06-09", "1");
                f.lote("Z", "D31", "2030-06-10", "1");
                var a = f.alertas();
                igual(a.stream().anyMatch(x -> x.tipo().equals("Stock mínimo") && x.producto().equals("G01")), true);
                igual(a.stream().anyMatch(x -> x.detalle().startsWith("D30") && x.tipo().equals("Próximo a vencer")), true);
                igual(a.stream().anyMatch(x -> x.detalle().startsWith("D31")), false);
                igual(a.stream().anyMatch(x -> x.detalle().startsWith("VIEJO") && x.tipo().equals("Vencido")), true);
            });
            caso("CP07 Venta con receta", () -> {
                rechaza(() -> f.venta("R01", "1", "C01", false));
                igual(f.stock("R01"), 1L);
                igual(f.venta("R01", "1", "C01", true).size(), 1);
                igual(f.stock("R01"), 0L);
            });
            caso("CP08 Compra y proveedor", () -> {
                f.persona(true, "P2", "Distribuidora de prueba");
                f.compra("G01", "TARDIO", "2030-07-09", "4", "P2", "0.75");
                igual(f.stock("G01"), 6L);
                var m = f.movimientos();
                igual(m.get(m.size()-1).importe().toPlainString(), "3.00");
                rechaza(() -> f.compra("G01", "TARDIO", "2030-07-10", "1", "P2", "1"));
                rechaza(() -> f.compra("G01", "XX", "2030-05-09", "1", "P2", "1"));
                igual(f.stock("G01"), 6L);
            });
            caso("CP09 Permisos y navegación por rol", () -> {
                panel(f, true);
                f.salir();
                rechaza(f::alertas);
                igual(f.ingresar("vendedor", V), Rol.VENDEDOR);
                panel(f, false);
                rechaza(() -> f.lote("G01", "A", "2031-03-10", "1"));
                rechaza(f::proveedores);
                rechaza(() -> f.producto("B", "Nuevo", Categoria.HIGIENE, "1", "0", false));
                rechaza(() -> f.compra("G01", "YY", "2031-06-09", "1", "P2", "1"));
                igual(f.movimientos().stream().anyMatch(m -> m.tipo().equals("Compra")), false);
            });
            caso("CP10 Cliente y venta el día de caducidad", () -> {
                f.persona(false, "C2", "Comprador");
                f.ingresar("admin", A);
                f.lote("Z", "HOY", "2030-05-10", "1");
                f.ingresar("vendedor", V);
                igual(f.venta("Z", "1", "C2", false).get(0).lote(), "HOY");
            });
            caso("CP11 Rechazar cantidad cero y cliente inexistente", () -> {
                rechaza(() -> f.venta("G01", "0", "C01", false));
                rechaza(() -> f.venta("G01", "1", "NO", false));
                igual(f.stock("G01"), 6L);
            });
        }
        try (var f = new Farmacia(dir, RELOJ)) {
            caso("CP12 Reabrir y recuperar datos sin duplicar ventas", () -> {
                f.ingresar("admin", A);
                igual(f.stock("G01"), 6L);
                igual(f.movimientos().size(), 5);
                igual(f.clientes().size(), 2);
                igual(f.proveedores().size(), 2);
            });
            caso("CP13 Rechazar nombres vacíos o con espacios sin guardar cambios", () -> {
                var productos = f.productos();
                var clientes = f.clientes();
                var proveedores = f.proveedores();
                var diario = Files.readAllLines(dir.resolve("operaciones.tsv"));
                for (String nombre : List.of("", "   ")) {
                    rechaza(() -> f.producto("N13", nombre, Categoria.HIGIENE, "2.50", "0", false));
                    rechaza(() -> f.persona(false, "C13", nombre));
                    rechaza(() -> f.persona(true, "P13", nombre));
                }
                igual(f.productos(), productos);
                igual(f.clientes(), clientes);
                igual(f.proveedores(), proveedores);
                igual(Files.readAllLines(dir.resolve("operaciones.tsv")), diario);
            });
            caso("CP14 Rechazar precios con más de dos decimales sin guardar cambios", () -> {
                var productos = f.productos();
                var lotes = f.lotes();
                var movimientos = f.movimientos();
                var diario = Files.readAllLines(dir.resolve("operaciones.tsv"));
                for (String precio : List.of("1.234", "1,234", "1.000")) {
                    rechaza(() -> f.producto("D14", "Producto de prueba", Categoria.HIGIENE, precio, "0", false));
                }
                rechaza(() -> f.compra("G01", "D14", "2030-07-09", "1", "P2", "0.755"));
                igual(f.productos(), productos);
                igual(f.lotes(), lotes);
                igual(f.movimientos(), movimientos);
                igual(f.stock("G01"), 6L);
                igual(Files.readAllLines(dir.resolve("operaciones.tsv")), diario);
            });
            caso("CP15 Rechazar cantidades negativas sin modificar el inventario", () -> {
                var lotes = f.lotes();
                var movimientos = f.movimientos();
                var diario = Files.readAllLines(dir.resolve("operaciones.tsv"));
                rechaza(() -> f.venta("G01", "-1", "C01", false));
                rechaza(() -> f.lote("G01", "N15", "2030-07-09", "-1"));
                rechaza(() -> f.compra("G01", "N15", "2030-07-09", "-1", "P2", "0.75"));
                igual(f.lotes(), lotes);
                igual(f.movimientos(), movimientos);
                igual(f.stock("G01"), 6L);
                igual(Files.readAllLines(dir.resolve("operaciones.tsv")), diario);
            });
        }
        System.out.println("Resultado: "+aprobadas+"/15 casos aprobados.");
    }
}
