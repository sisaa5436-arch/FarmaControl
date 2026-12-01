package datos;

import static modelo.Entidades.Rol.*;
import modelo.Entidades.Rol;
import java.io.IOException;
import java.nio.file.Files;
import java.security.*;
import java.util.*;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Acceso {
    private final Archivos archivos;
    private static final String NOMBRE = "cuentas.tsv";
    public Acceso(Archivos archivos) {
        this.archivos = archivos;
    }
    public boolean instalado() {
        return Files.exists(archivos.archivo(NOMBRE));
    }

    private static byte[] derivar(char[] clave, byte[] sal) {
        PBEKeySpec spec = new PBEKeySpec(clave, sal, 210000, 256);
        try {
            return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("No se pudo verificar la clave.", e);
        } finally {
            spec.clearPassword();
        }
    }
    private static String cuenta(String nombre, char[] clave) {
        if (clave.length < 8) throw new IllegalArgumentException("Cada clave debe tener al menos 8 caracteres.");
        byte[] sal = new byte[16];
        new SecureRandom().nextBytes(sal);
        Base64.Encoder b = Base64.getEncoder();
        return nombre + "\t" + b.encodeToString(sal) + "\t" + b.encodeToString(derivar(clave, sal));
    }
    public void instalar(char[] admin, char[] vendedor) throws IOException {
        if (instalado() || Files.exists(archivos.archivo("operaciones.tsv")))
        throw new IllegalStateException("Ya existen datos. Comprueba el archivo de cuentas.");
        if (Arrays.equals(admin, vendedor)) throw new IllegalArgumentException("Usa claves diferentes para los dos roles.");
        archivos.escribir(NOMBRE, List.of(cuenta("admin", admin), cuenta("vendedor", vendedor)));
    }
    public Rol autenticar(String nombre, char[] clave) throws IOException {
        for (String linea : archivos.leer(NOMBRE)) {
            String[] f = linea.split("\t", -1);
            if (f.length != 3) throw new IOException("Archivo de cuentas inválido.");
            if (f[0].equals(nombre) && MessageDigest.isEqual(Base64.getDecoder().decode(f[2]),
                derivar(clave, Base64.getDecoder().decode(f[1]))))
            return switch (nombre) {
                case "admin" -> ADMINISTRADOR;
                case "vendedor" -> VENDEDOR;
                default -> throw new IOException("Cuenta no reconocida.");
            };
        }
        throw new IllegalArgumentException("Usuario o clave incorrectos.");
    }
}
