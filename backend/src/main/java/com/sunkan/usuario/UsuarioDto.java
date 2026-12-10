package com.sunkan.usuario;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** Objetos de entrada y salida de la API de usuarios. La contraseña nunca se devuelve. */
public final class UsuarioDto {

    private UsuarioDto() {
    }

    /** Datos para crear una cuenta. Contraseña de 8 a 72 caracteres (72 es el límite de BCrypt). */
    public record Crear(
            @NotBlank @Size(max = 120) String nombre,
            @NotBlank @Email @Size(max = 160) String correo,
            @NotBlank @Size(min = 8, max = 72) String password,
            @NotNull Rol rol,
            Long areaId) {
    }

    /** Reemplazo completo del usuario. La contraseña es opcional: si viene vacía, se conserva. */
    public record Actualizar(
            @NotBlank @Size(max = 120) String nombre,
            @NotBlank @Email @Size(max = 160) String correo,
            @Size(min = 8, max = 72) String password,
            @NotNull Rol rol,
            Long areaId,
            @NotNull Boolean activo) {
    }

    /** Usuario como lo recibe el frontend, sin contraseña ni hash. */
    public record Respuesta(
            Long id,
            String nombre,
            String correo,
            Rol rol,
            Long areaId,
            String areaNombre,
            boolean activo) {

        public static Respuesta de(Usuario u) {
            return new Respuesta(
                    u.getId(),
                    u.getNombre(),
                    u.getCorreo(),
                    u.getRol(),
                    u.getArea() == null ? null : u.getArea().getId(),
                    u.getArea() == null ? null : u.getArea().getNombre(),
                    u.isActivo());
        }
    }
}
