package modelo;

import static modelo.Entidades.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** Estado reconstruible desde el diario. Las reglas son independientes de Swing. */
public final class Inventario {
    private final Catalogo<Producto> productos = new Catalogo<>();
    private final Catalogo<Persona> clientes = new Catalogo<>(), proveedores = new Catalogo<>();
    private final Map<String, Lote> lotes = new LinkedHashMap<>();
    private final List<Movimiento> movimientos = new ArrayList<>();
    private int ventas, compras;

    public List<Producto> productos() {
        return productos.listar();
    }
    public List<Persona> clientes() {
        return clientes.listar();
    }
    public List<Persona> proveedores() {
        return proveedores.listar();
    }
    public List<Lote> lotes() {
        return List.copyOf(lotes.values());
    }
    public List<Movimiento> movimientos() {
        return List.copyOf(movimientos);
    }

    private static void exigir(boolean cumple, String mensaje) {
        if (!cumple) throw new IllegalArgumentException(mensaje);
    }
    private static String id(String valor) {
        String normal = valor.strip().toUpperCase(Locale.ROOT);
        exigir(normal.matches("[A-Z0-9][A-Z0-9_-]{0,23}"), "Código inválido: usa hasta 24 letras, números, guion o guion bajo.");
        return normal;
    }
    private static String nombre(String valor) {
        String s = valor.strip();
        exigir(!s.isBlank() && s.length() <= 90, "El nombre debe tener entre 1 y 90 caracteres.");
        return s;
    }
    private static BigDecimal dinero(String valor) {
        BigDecimal d = new BigDecimal(valor.strip().replace(',', '.'));
        exigir(d.signum() > 0 && d.scale() <= 2 && d.compareTo(new BigDecimal("999999.99")) <= 0,
            "El importe debe ser positivo, hasta 999999,99 y con máximo dos decimales.");
        return d.setScale(2);
    }
    private static boolean siNo(String valor) {
        exigir(valor.equals("true") || valor.equals("false"), "Indicador inválido.");
        return Boolean.parseBoolean(valor);
    }
    private static int unidades(String valor) {
        int n = Integer.parseInt(valor.strip());
        exigir(n > 0, "La cantidad debe ser mayor que cero.");
        return n;
    }
    public long stock(String producto, LocalDate fecha) {
        return lotes.values().stream().filter(l -> l.producto().equals(producto) && !l.caduca().isBefore(fecha))
        .mapToLong(Lote::cantidad).sum();
    }
    public List<Alerta> alertas(LocalDate hoy) {
        List<Alerta> lista = new ArrayList<>();
        for (Producto p : productos()) {
            long n = stock(p.codigo(), hoy);
            if (n <= p.minimo()) lista.add(new Alerta("Stock mínimo", p.codigo(), n + " disponibles / mínimo " + p.minimo()));
        }
        for (Lote l : lotes()) {
            if (l.cantidad() > 0 && !l.caduca().isAfter(hoy.plusDays(30)))
            lista.add(new Alerta(l.caduca().isBefore(hoy) ? "Vencido" : "Próximo a vencer", l.producto(),
                l.numero() + " · " + l.caduca() + " · " + l.cantidad() + " ud."));
        }
        return List.copyOf(lista);
    }

    /** Formato de diario versionado, una operación completa por línea. */
    public void aplicar(String linea) {
        String[] f = linea.split("\t", -1);
        int longitud = switch (f[0]) {
            case "PRODUCTO" -> 7;
            case "CLIENTE", "PROVEEDOR" -> 3;
            case "LOTE" -> 6;
            case "COMPRA" -> 8;
            case "VENTA" -> 6;
            default -> throw new IllegalArgumentException("Operación desconocida.");
        };
        exigir(f.length == longitud, "Registro incompleto en el diario.");
        switch (f[0]) {
            case "PRODUCTO" -> {
                String k = id(f[1]);
                int min = Integer.parseInt(f[5]);
                exigir(min >= 0, "El mínimo no puede ser negativo.");
                productos.agregar(k, new Producto(k, nombre(f[2]), Categoria.valueOf(f[3]), dinero(f[4]), min, siNo(f[6])));
            }
            case "CLIENTE", "PROVEEDOR" -> {
                Persona persona = new Persona(id(f[1]), nombre(f[2]));
                (f[0].equals("CLIENTE") ? clientes : proveedores).agregar(persona.codigo(), persona);
            }
            case "LOTE", "COMPRA" -> recibir(f);
            case "VENTA" -> vender(f);
            default -> throw new IllegalStateException();
        }
    }

    private void recibir(String[] f) {
        boolean compra = f[0].equals("COMPRA");
        LocalDate fecha = LocalDate.parse(f[1]), vence = LocalDate.parse(f[4]);
        String prod = productos.buscar(id(f[2])).codigo(), numero = id(f[3]), clave = prod + "/" + numero;
        int cantidad = unidades(f[5]);
        Lote previo = lotes.get(clave);
        exigir(previo == null || (compra && previo.caduca().equals(vence)), "Lote repetido o con otra caducidad.");
        if (compra) exigir(!vence.isBefore(fecha), "No se reciben compras de lotes vencidos.");
        int nuevo = Math.addExact(previo == null ? 0 : previo.cantidad(), cantidad);
        if (compra) {
            String proveedor = proveedores.buscar(id(f[6])).codigo();
            BigDecimal importe = dinero(f[7]).multiply(BigDecimal.valueOf(cantidad));
            movimientos.add(new Movimiento("Compra", fecha, "C-"+ ++compras, proveedor, prod, numero, cantidad, importe));
        }
        lotes.put(clave, new Lote(prod, numero, vence, nuevo));
    }

    private void vender(String[] f) {
        LocalDate fecha = LocalDate.parse(f[1]);
        Producto p = productos.buscar(id(f[2]));
        int cantidad = unidades(f[3]);
        String cliente = clientes.buscar(id(f[4])).codigo();
        boolean receta = siNo(f[5]);
        exigir(!p.receta() || receta, "Debe verificar la receta antes de vender este producto.");
        exigir(stock(p.codigo(), fecha) >= cantidad, "Stock vigente insuficiente. No se registró la venta.");
        List<Lote> orden = lotes.values().stream().filter(l -> l.producto().equals(p.codigo()) &&
            l.cantidad() > 0 && !l.caduca().isBefore(fecha)).sorted(Comparator.comparing(Lote::caduca)
            .thenComparing(Lote::numero)).toList();
        String ticket = "V-" + ++ventas;
        int faltan = cantidad;
        for (Lote l : orden) {
            int tomar = Math.min(faltan, l.cantidad());
            lotes.put(p.codigo()+"/"+l.numero(), new Lote(p.codigo(), l.numero(), l.caduca(), l.cantidad()-tomar));
            movimientos.add(new Movimiento("Venta", fecha, ticket, cliente, p.codigo(), l.numero(), tomar,
                p.precio().multiply(BigDecimal.valueOf(tomar))));
            faltan -= tomar;
            if (faltan == 0) break;
        }
    }
}
