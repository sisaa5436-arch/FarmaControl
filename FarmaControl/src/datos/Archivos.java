package datos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.nio.channels.*;
import java.util.List;

/** Una instancia por directorio. El archivo anterior se mantiene si falla la sustitución. */
public final class Archivos implements AutoCloseable {
    private final Path base;
    private final FileChannel canal;
    public Archivos(Path base) throws IOException {
        this.base = Files.createDirectories(base);
        canal = FileChannel.open(base.resolve("sesion.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
        try {
            if (canal.tryLock() == null) throw new IOException("Otra instancia está usando estos datos.");
        } catch (IOException | RuntimeException e) {
            canal.close();
            throw e;
        }
    }
    public Path archivo(String nombre) {
        return base.resolve(nombre);
    }
    public List<String> leer(String nombre) throws IOException {
        return Files.readAllLines(archivo(nombre), StandardCharsets.UTF_8);
    }
    public void escribir(String nombre, List<String> filas) throws IOException {
        Path tmp = Files.createTempFile(base, "guardar-", ".tmp");
        try {
            Files.write(tmp, filas, StandardCharsets.UTF_8);
            Files.move(tmp, archivo(nombre), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(tmp);
        }
    }
    @Override public void close() throws IOException {
        canal.close();
    }
}
