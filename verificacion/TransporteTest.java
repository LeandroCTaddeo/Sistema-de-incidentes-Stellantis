package api;

public final class TransporteTest {
    public static void main(String[] args) {
        ApiAutenticacion.validarTransporte("https://api.example.org", "Bearer prueba");
        ApiAutenticacion.validarTransporte("http://127.0.0.1:8080", "local");
        rechaza("http://localhost", "Bearer prueba");
        rechaza("http://api.example.org", "local");
        rechaza("https://usuario@api.example.org", "local");
        rechaza("https://api.example.org?dato=1", "local");
        rechaza("https:/sin-servidor", "local");
    }

    private static void rechaza(String url, String clave) {
        try {
            ApiAutenticacion.validarTransporte(url, clave);
            throw new AssertionError(url);
        } catch (IncidenteApiException esperado) {
            // Configuración rechazada antes de cualquier llamada de red.
        }
    }
}
