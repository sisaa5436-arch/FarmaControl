package ec.ups.farma.modelo;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Índice reutilizable que impide repetir identificadores. */
public final class Catalogo<T> {
    private final Map<String, T> items = new LinkedHashMap<>();

    public void agregar(String id, T valor) {
        if (items.putIfAbsent(id, valor) != null)
            throw new IllegalArgumentException("Código ya registrado: " + id);
    }

    public T buscar(String id) {
        T valor = items.get(id);
        if (valor == null) throw new IllegalArgumentException("Código no registrado: " + id);
        return valor;
    }

    public List<T> listar() { return List.copyOf(items.values()); }
}
