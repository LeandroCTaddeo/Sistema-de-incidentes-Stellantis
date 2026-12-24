package ar.com.sistemaincidentes.api.security;

import java.util.concurrent.atomic.AtomicLong;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ControlesApiTest {
    @Test void separaYRecuperaVentanas() {
        var tiempo = new AtomicLong();
        var ventana = new Ventana(tiempo::get);
        assertEquals(0, ventana.esperar("a",1));
        assertEquals(60, ventana.esperar("a",1));
        assertEquals(0, ventana.esperar("b",1));
        tiempo.set(59999);
        assertEquals(1, ventana.esperar("a",1));
        tiempo.incrementAndGet();
        assertEquals(0, ventana.esperar("a",1));
    }
    @Test void deniegaRolAnteriorODesconocido() {
        assertTrue(ControlesApi.rolValido("ADMIN",true,false));
        assertTrue(ControlesApi.rolValido("EMPLEADO",false,true));
        assertFalse(ControlesApi.rolValido("EMPLEADO",true,true));
        assertFalse(ControlesApi.rolValido("ADMIN",false,true));
        assertFalse(ControlesApi.rolValido("otro",false,true));
    }
    @Test void validaTransporteJdbc() {
        String base = "jdbc:postgresql://ejemplo.invalid/ensayo";
        assertThrows(IllegalArgumentException.class, () -> ConexionSegura.validar(base));
        assertThrows(IllegalArgumentException.class, () -> ConexionSegura.validar(base+"?sslmode=require"));
        assertThrows(IllegalArgumentException.class, () -> ConexionSegura.validar(base+"?sslmode=verify-full&sslmode=disable"));
        assertDoesNotThrow(() -> ConexionSegura.validar(base+"?sslmode=verify-full"));
        assertDoesNotThrow(() -> ConexionSegura.validar("jdbc:postgresql://127.0.0.1/ensayo"));
    }
}
