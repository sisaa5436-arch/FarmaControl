package controlador;

import datos.*;
import modelo.*;
import static modelo.Entidades.*;
import java.io.IOException;
import java.nio.file.*;
import java.time.*;
import java.util.*;

/** Valida sesión y publica cada operación solo después de guardarla por completo. */
public final class Farmacia implements AutoCloseable {
    private final Archivos archivos;
    private final Acceso acceso;
    private final Clock reloj;
    private Rol rol;
    private Inventario estado;
    private List<String> diario;
    private static final String DATOS = "operaciones.tsv", CABECERA = "FARMACONTROL/1";

    public Farmacia(Path base, Clock reloj) throws IOException {
        this.reloj = reloj;
        archivos = new Archivos(base);
        acceso = new Acceso(archivos);
        try {
            diario = Files.exists(archivos.archivo(DATOS)) ? archivos.leer(DATOS) : List.of(CABECERA);
            estado = reconstruir(diario);
        } catch (RuntimeException | IOException e) {
            archivos.close();
            throw new IOException("No se pudo cargar el inventario: " + e.getMessage(), e);
        }
    }
    private Inventario reconstruir(List<String> filas) {
        if (filas.isEmpty() || !filas.get(0).equals(CABECERA)) throw new IllegalArgumentException("Cabecera inválida.");
        Inventario nuevo = new Inventario();
        for (int i = 1; i<filas.size(); i++) nuevo.aplicar(filas.get(i));
        return nuevo;
    }
    public boolean instalado() {
        return acceso.instalado();
    }
    public void instalar(char[] a, char[] v) throws IOException {
        acceso.instalar(a, v);
    }
    public Rol ingresar(String usuario, char[] clave) throws IOException {
        rol = null;
        return rol = acceso.autenticar(usuario, clave);
    }
    public void salir() {
        rol = null;
    }
    public boolean admin() {
        return rol == Rol.ADMINISTRADOR;
    }
    private void permiso(boolean soloAdmin) {
        if (rol == null || (soloAdmin && !admin())) throw new IllegalStateException("Sin permiso para esta operación.");
    }
    public LocalDate hoy() {
        return LocalDate.now(reloj);
    }
    public List<Producto> productos() {
        permiso(false);
        return estado.productos();
    }
    public List<Persona> clientes() {
        permiso(false);
        return estado.clientes();
    }
    public List<Persona> proveedores() {
        permiso(true);
        return estado.proveedores();
    }
    public List<Lote> lotes() {
        permiso(false);
        return estado.lotes();
    }
    public List<Movimiento> movimientos() {
        permiso(false);
        return estado.movimientos().stream().filter(m -> admin() || m.tipo().equals("Venta")).toList();
    }
    public List<Alerta> alertas() {
        permiso(false);
        return estado.alertas(hoy());
    }
    public long stock(String prod) {
        permiso(false);
        return estado.stock(prod, hoy());
    }

    private void registrar(boolean soloAdmin, String...campos) throws IOException {
        permiso(soloAdmin);
        for (String c : campos) if (c == null || c.chars().anyMatch(Character::isISOControl))
        throw new IllegalArgumentException("No se admiten campos nulos, saltos ni tabuladores.");
        List<String> nuevo = new ArrayList<>(diario);
        nuevo.add(String.join("\t", campos));
        guardarDiario(nuevo);
    }
    private void guardarDiario(List<String> nuevo) throws IOException {
        Inventario candidato = reconstruir(nuevo);
        archivos.escribir(DATOS, nuevo);
        diario = nuevo;
        estado = candidato;
    }
    /** Datos ficticios y fechas relativas, solo al comenzar con un inventario vacío. */
    public void cargarEjemplo() throws IOException {
        permiso(true);
        if (diario.size() != 1) throw new IllegalStateException("El ejemplo solo se carga con la farmacia vacía.");
        LocalDate d = hoy();
        List<String> nuevo = new ArrayList<>(diario);
        nuevo.addAll(List.of(
            String.join("\t", "PRODUCTO", "G01", "Gasas de práctica", "PRIMEROS_AUXILIOS", "2.50", "3", "false"),
            String.join("\t", "PRODUCTO", "R01", "Producto simulado R", "MEDICAMENTO", "1.00", "1", "true"),
            String.join("\t", "CLIENTE", "C01", "Cliente de muestra"),
            String.join("\t", "PROVEEDOR", "P01", "Proveedor de muestra"),
            String.join("\t", "LOTE", d.toString(), "G01", "TARDIO", d.plusDays(60).toString(), "5"),
            String.join("\t", "LOTE", d.toString(), "G01", "CERCANO", d.plusDays(7).toString(), "2"),
            String.join("\t", "LOTE", d.toString(), "G01", "VENCIDO", d.minusDays(1).toString(), "4"),
            String.join("\t", "LOTE", d.toString(), "R01", "RX1", d.plusDays(40).toString(), "1")
        ));
        guardarDiario(nuevo);
    }
    public void producto(String id, String nombre, Categoria cat, String precio, String minimo, boolean rx) throws IOException {
        registrar(true, "PRODUCTO", id, nombre, cat.name(), precio, minimo.trim(), String.valueOf(rx));
    }
    public void persona(boolean proveedor, String codigo, String nombre) throws IOException {
        registrar(proveedor, proveedor?"PROVEEDOR":"CLIENTE", codigo, nombre);
    }
    public void lote(String prod, String numero, String vence, String cantidad) throws IOException {
        registrar(true, "LOTE", hoy().toString(), prod, numero, vence.trim(), cantidad);
    }
    public void compra(String prod, String lote, String vence, String cantidad, String proveedor, String costo) throws IOException {
        registrar(true, "COMPRA", hoy().toString(), prod, lote, vence.trim(), cantidad, proveedor, costo);
    }
    public List<Movimiento> venta(String prod, String cantidad, String cliente, boolean receta) throws IOException {
        permiso(false);
        int inicio = estado.movimientos().size();
        registrar(false, "VENTA", hoy().toString(), prod, cantidad, cliente, String.valueOf(receta));
        List<Movimiento> todos = estado.movimientos();
        return List.copyOf(todos.subList(inicio, todos.size()));
    }
    public void close() throws IOException {
        archivos.close();
    }
}
