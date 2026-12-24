package ar.com.sistemaincidentes.api.security;

import java.util.HashMap;
import java.util.function.LongSupplier;

final class Ventana {
    private final LongSupplier reloj;
    private final HashMap<String, Contador> entradas = new HashMap<>();
    private long limpieza;
    private static class Contador { long fin; int usados; }

    Ventana(LongSupplier reloj) { this.reloj = reloj; }

    synchronized int esperar(String clave, int maximo) {
        long ahora = reloj.getAsLong();
        if (ahora >= limpieza) {
            entradas.values().removeIf(c -> c.fin <= ahora);
            limpieza = ahora + 30000;
        }
        var c = entradas.get(clave);
        if (c == null || c.fin <= ahora) {
            if (c == null && entradas.size() >= 20000) return 60;
            c = new Contador();
            c.fin = ahora + 60000;
            entradas.put(clave, c);
        }
        return ++c.usados > maximo ? (int)((c.fin - ahora + 999) / 1000) : 0;
    }
}
