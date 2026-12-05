package com.sunkan.area;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class AreaDto {

    private AreaDto() {
    }

    public record Crear(
            @NotBlank @Size(max = 80) String nombre,
            @Size(max = 255) String descripcion) {
    }

    public record Actualizar(
            @NotBlank @Size(max = 80) String nombre,
            @Size(max = 255) String descripcion,
            @NotNull Boolean activo) {
    }

    public record Respuesta(Long id, String nombre, String descripcion, boolean activo) {

        public static Respuesta de(Area a) {
            return new Respuesta(a.getId(), a.getNombre(), a.getDescripcion(), a.isActivo());
        }
    }
}
