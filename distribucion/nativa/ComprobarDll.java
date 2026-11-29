import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/**
 * Comprueba que PostgreSQL para Windows no dependa de DLL que un Windows limpio no tiene.
 *
 * <p>Uso: {@code java ComprobarDll.java <carpeta del paquete>}. Recorre las importaciones de
 * initdb, pg_ctl, postgres y de los módulos que carga la base: cada DLL debe estar en
 * postgresql/bin o ser parte de Windows. Los runners de GitHub traen el redistribuible de
 * Visual C++, así que ejecutar los programas allí no detecta que falte.
 */
public final class ComprobarDll {
    /** DLL que vienen con cualquier Windows 10 u 11; vcruntime140 y msvcp140 no están. */
    private static final Set<String> DE_WINDOWS = Set.of("advapi32.dll", "bcrypt.dll", "bcryptprimitives.dll",
            "comctl32.dll", "comdlg32.dll", "crypt32.dll", "dbghelp.dll", "dnsapi.dll", "gdi32.dll",
            "iphlpapi.dll", "kernel32.dll", "msvcrt.dll", "netapi32.dll", "normaliz.dll", "ntdll.dll",
            "ole32.dll", "oleaut32.dll", "rpcrt4.dll", "secur32.dll", "shell32.dll", "shlwapi.dll",
            "ucrtbase.dll", "user32.dll", "userenv.dll", "version.dll", "wldap32.dll", "ws2_32.dll");

    public static void main(String[] args) throws IOException {
        Path raiz = Path.of(args[0], "postgresql");
        Map<String, Path> propias = new HashMap<>();
        try (var archivos = Files.list(raiz.resolve("bin"))) {
            archivos.forEach(a -> propias.put(minusculas(a.getFileName().toString()), a));
        }
        var pendientes = new ArrayDeque<Path>();
        for (String exe : List.of("initdb.exe", "pg_ctl.exe", "postgres.exe")) {
            pendientes.add(raiz.resolve("bin").resolve(exe));
        }
        for (String modulo : List.of("plpgsql.dll", "dict_snowball.dll")) {
            pendientes.add(raiz.resolve("lib").resolve(modulo));
        }
        Set<Path> vistos = new TreeSet<>();
        Set<String> faltan = new TreeSet<>();
        while (!pendientes.isEmpty()) {
            Path archivo = pendientes.remove();
            if (!vistos.add(archivo)) {
                continue;
            }
            for (String dll : importaciones(archivo)) {
                Path propia = propias.get(dll);
                if (propia != null) {
                    pendientes.add(propia);
                } else if (!dll.startsWith("api-ms-win-") && !DE_WINDOWS.contains(dll)) {
                    faltan.add(dll + " (la pide " + archivo.getFileName() + ")");
                }
            }
        }
        if (!faltan.isEmpty()) {
            System.err.println("[FALLA] DLL que no trae el paquete ni un Windows limpio: " + String.join(", ", faltan));
            System.exit(1);
        }
        System.out.println("[PASA]  " + vistos.size() + " binarios de PostgreSQL con todas sus DLL");
    }

    /** Nombres, en minúsculas, de las DLL de la tabla de importación (normal y diferida) de un PE de 64 bits. */
    private static List<String> importaciones(Path archivo) throws IOException {
        ByteBuffer pe = ByteBuffer.wrap(Files.readAllBytes(archivo)).order(ByteOrder.LITTLE_ENDIAN);
        int cabecera = pe.getInt(0x3c);
        int opcional = cabecera + 24;
        if (pe.getInt(cabecera) != 0x4550 || pe.getShort(opcional) != 0x20b) {
            throw new IOException("No es un ejecutable de 64 bits: " + archivo);
        }
        int secciones = opcional + (pe.getShort(cabecera + 20) & 0xffff);
        int cantidad = pe.getShort(cabecera + 6) & 0xffff;
        List<String> nombres = new ArrayList<>();
        // Directorio 1: importaciones (20 bytes, nombre en 12). 13: diferidas (32 bytes, nombre en 4).
        int[][] tablas = {{1, 20, 12}, {13, 32, 4}};
        for (int[] tabla : tablas) {
            int rva = pe.getInt(opcional + 112 + 8 * tabla[0]);
            if (rva == 0) {
                continue;
            }
            for (int entrada = posicion(pe, secciones, cantidad, rva); pe.getInt(entrada + tabla[2]) != 0;
                    entrada += tabla[1]) {
                int inicio = posicion(pe, secciones, cantidad, pe.getInt(entrada + tabla[2]));
                int fin = inicio;
                while (pe.get(fin) != 0) {
                    fin++;
                }
                nombres.add(minusculas(new String(pe.array(), inicio, fin - inicio, StandardCharsets.US_ASCII)));
            }
        }
        return nombres;
    }

    private static int posicion(ByteBuffer pe, int secciones, int cantidad, int rva) throws IOException {
        for (int i = 0; i < cantidad; i++) {
            int seccion = secciones + 40 * i;
            int inicio = pe.getInt(seccion + 12);
            if (rva >= inicio && rva < inicio + Math.max(pe.getInt(seccion + 8), pe.getInt(seccion + 16))) {
                return pe.getInt(seccion + 20) + rva - inicio;
            }
        }
        throw new IOException("Dirección fuera de las secciones: " + Integer.toHexString(rva));
    }

    private static String minusculas(String texto) {
        return texto.toLowerCase(Locale.ROOT);
    }
}
