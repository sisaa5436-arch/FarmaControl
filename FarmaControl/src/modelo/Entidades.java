package modelo;

import java.time.LocalDate;
import java.math.BigDecimal;

/** Registros inmutables que puede consultar la vista. */
public final class Entidades {
    private Entidades() {}
    public enum Rol {
        ADMINISTRADOR, VENDEDOR
    }
    public enum Categoria {
        MEDICAMENTO, HIGIENE, PRIMEROS_AUXILIOS
    }
    public record Producto(String codigo, String nombre, Categoria categoria, BigDecimal precio,
        int minimo, boolean receta) {
        public String toString() {
            return codigo + " · " + nombre;
        }
    }
    public record Persona(String codigo, String nombre) {
        public String toString() {
            return codigo + " · " + nombre;
        }
    }
    public record Lote(String producto, String numero, LocalDate caduca, int cantidad) {}
    public record Movimiento(String tipo, LocalDate fecha, String referencia, String persona,
        String producto, String lote, int unidades, BigDecimal importe) {}
    public record Alerta(String tipo, String producto, String detalle) {}
}
