package services;

import java.nio.file.*;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;

public final class ImagenSegura {
    private ImagenSegura() {}

    public static void exigir(String ruta) {
        if (!valida(ruta)) throw new IllegalArgumentException("Imagen inválida o fuera de los límites.");
    }

    public static boolean valida(String ruta) {
        try {
            Path p = Path.of(ruta);
            if (!p.isAbsolute() || ruta.startsWith("\\\\") || ruta.startsWith("//")
                    || !Files.isRegularFile(p, LinkOption.NOFOLLOW_LINKS) || Files.size(p) > 10485760L
                    || !p.normalize().equals(p.toRealPath())) return false;
            String nombre = p.getFileName().toString().toLowerCase(Locale.ROOT);
            try (var entrada = Files.newInputStream(p);
                 var datos = new MemoryCacheImageInputStream(entrada)) {
                var lectores = ImageIO.getImageReaders(datos);
                if (!lectores.hasNext()) return false;
                var lector = lectores.next();
                try {
                    lector.setInput(datos, true, true);
                    String tipo = lector.getFormatName();
                    if (!("PNG".equalsIgnoreCase(tipo) && nombre.endsWith(".png"))
                            && !("JPEG".equalsIgnoreCase(tipo) && (nombre.endsWith(".jpg")
                            || nombre.endsWith(".jpeg")))) return false;
                    int ancho = lector.getWidth(0), alto = lector.getHeight(0);
                    if (ancho <= 0 || alto <= 0 || ancho > 12000 || alto > 12000
                            || (long) ancho * alto > 25000000L) return false;
                    lector.read(0).flush();
                    return true;
                } finally { lector.dispose(); }
            }
        } catch (java.io.IOException | RuntimeException e) { return false; }
    }
}
