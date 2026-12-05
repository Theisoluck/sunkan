package com.sunkan.auth;

import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

/**
 * Bloqueo temporal por correo tras varios intentos fallidos de inicio de sesión.
 * Aplica igual a correos existentes e inexistentes, así no revela qué cuentas existen.
 * El registro vive en memoria: se reinicia si el backend se reinicia.
 */
@Component
public class ControlIntentosLogin {

    static final int MAXIMO_FALLOS = 5;
    static final Duration VENTANA = Duration.ofMinutes(15);
    private static final int LIMITE_REGISTROS = 10_000;

    private record Registro(int fallos, Instant inicio, Instant bloqueadoHasta) {
    }

    private final ConcurrentHashMap<String, Registro> registros = new ConcurrentHashMap<>();

    public boolean bloqueado(String correo) {
        Registro r = registros.get(correo);
        return r != null && r.bloqueadoHasta() != null && Instant.now().isBefore(r.bloqueadoHasta());
    }

    /** Devuelve true si este fallo dejó la cuenta bloqueada. */
    public boolean registrarFallo(String correo) {
        Instant ahora = Instant.now();
        Registro actualizado = registros.compute(correo, (clave, r) -> {
            if (r == null || ahora.isAfter(r.inicio().plus(VENTANA))) {
                return new Registro(1, ahora, null);
            }
            int fallos = r.fallos() + 1;
            Instant hasta = fallos >= MAXIMO_FALLOS ? ahora.plus(VENTANA) : r.bloqueadoHasta();
            return new Registro(fallos, r.inicio(), hasta);
        });
        if (registros.size() > LIMITE_REGISTROS) {
            limpiarVencidos(ahora);
        }
        return actualizado.bloqueadoHasta() != null;
    }

    public void reiniciar(String correo) {
        registros.remove(correo);
    }

    private void limpiarVencidos(Instant ahora) {
        registros.entrySet().removeIf(e -> {
            Registro r = e.getValue();
            boolean sinBloqueo = r.bloqueadoHasta() == null || ahora.isAfter(r.bloqueadoHasta());
            return sinBloqueo && ahora.isAfter(r.inicio().plus(VENTANA));
        });
    }
}
