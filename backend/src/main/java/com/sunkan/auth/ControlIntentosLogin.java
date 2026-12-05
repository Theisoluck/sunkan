package com.sunkan.auth;

import java.time.Duration;
import java.time.Instant;
import java.util.Comparator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Bloqueo temporal tras varios intentos fallidos de inicio de sesión.
 * La clave es correo más IP del cliente: quien falla desde otra IP no puede bloquear la cuenta de otra persona.
 * Aplica igual a correos existentes e inexistentes, así no revela qué cuentas existen.
 * El registro vive en memoria con un tope duro de entradas, y se reinicia si el backend se reinicia.
 */
@Component
public class ControlIntentosLogin {

    static final int MAXIMO_FALLOS = 5;
    static final Duration VENTANA = Duration.ofMinutes(15);
    static final int LIMITE_REGISTROS = 10_000;

    private record Registro(int fallos, Instant inicio, Instant bloqueadoHasta) {

        boolean bloqueadoEn(Instant momento) {
            return bloqueadoHasta != null && momento.isBefore(bloqueadoHasta);
        }
    }

    private final ConcurrentHashMap<String, Registro> registros = new ConcurrentHashMap<>();

    public boolean bloqueado(String correo, String ip) {
        Registro r = registros.get(clave(correo, ip));
        return r != null && r.bloqueadoEn(Instant.now());
    }

    /** Devuelve true si este fallo dejó bloqueada la combinación de correo e IP. */
    public boolean registrarFallo(String correo, String ip) {
        Instant ahora = Instant.now();
        Registro actualizado = registros.compute(clave(correo, ip), (k, r) -> {
            if (r == null || ahora.isAfter(r.inicio().plus(VENTANA))) {
                return new Registro(1, ahora, null);
            }
            int fallos = r.fallos() + 1;
            Instant hasta = fallos >= MAXIMO_FALLOS ? ahora.plus(VENTANA) : r.bloqueadoHasta();
            return new Registro(fallos, r.inicio(), hasta);
        });
        if (registros.size() > LIMITE_REGISTROS) {
            recortar(ahora);
        }
        return actualizado.bloqueadoEn(ahora);
    }

    public void reiniciar(String correo, String ip) {
        registros.remove(clave(correo, ip));
    }

    int tamano() {
        return registros.size();
    }

    private String clave(String correo, String ip) {
        return correo + "|" + ip;
    }

    /**
     * Primero borra lo vencido. Si aún se supera el tope, descarta las entradas más antiguas,
     * empezando por las que no están bloqueadas, hasta dejar el 90 % del tope.
     */
    private synchronized void recortar(Instant ahora) {
        registros.entrySet().removeIf(e ->
                !e.getValue().bloqueadoEn(ahora) && ahora.isAfter(e.getValue().inicio().plus(VENTANA)));
        int objetivo = LIMITE_REGISTROS * 9 / 10;
        if (registros.size() <= objetivo) {
            return;
        }
        registros.entrySet().stream()
                .sorted(Comparator.<Map.Entry<String, Registro>, Boolean>comparing(e -> e.getValue().bloqueadoEn(ahora))
                        .thenComparing(e -> e.getValue().inicio()))
                .limit(Math.max(0, registros.size() - objetivo))
                .map(Map.Entry::getKey)
                .toList()
                .forEach(registros::remove);
    }
}
