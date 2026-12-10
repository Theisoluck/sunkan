package com.sunkan.area;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/**
 * Objetos de entrada y salida de la API de áreas.
 * Las anotaciones de validación revisan los datos antes de que lleguen al servicio.
 */
public final class AreaDto {

    private AreaDto() {
    }

    /** Datos para crear un área. */
    public record Crear(
            @NotBlank @Size(max = 80) String nombre,
            @Size(max = 255) String descripcion) {
    }

    /** Datos para editar un área, incluido si está activa. */
    public record Actualizar(
            @NotBlank @Size(max = 80) String nombre,
            @Size(max = 255) String descripcion,
            @NotNull Boolean activo) {
    }

    /** Lo que la API devuelve de un área. */
    public record Respuesta(Long id, String nombre, String descripcion, boolean activo) {

        /** Convierte la entidad en respuesta. */
        public static Respuesta de(Area a) {
            return new Respuesta(a.getId(), a.getNombre(), a.getDescripcion(), a.isActivo());
        }
    }
}
