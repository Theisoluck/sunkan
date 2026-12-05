package com.sunkan.ticket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

public final class TicketDto {

    private TicketDto() {
    }

    public record Crear(
            @NotBlank @Size(max = 150) String titulo,
            @Size(max = 2000) String descripcion,
            @NotNull Prioridad prioridad,
            Long areaId,
            Long asignadoId) {
    }

    /** Todos los campos son opcionales. Un empleado solo puede enviar el estado. */
    public record Actualizar(
            @Size(max = 150) String titulo,
            @Size(max = 2000) String descripcion,
            Prioridad prioridad,
            Estado estado,
            Long asignadoId,
            boolean desasignar) {
    }

    public record Comentar(@NotBlank @Size(max = 1000) String texto) {
    }

    public record Respuesta(
            Long id,
            String titulo,
            String descripcion,
            Estado estado,
            Prioridad prioridad,
            Long areaId,
            String areaNombre,
            Long creadorId,
            String creadorNombre,
            Long asignadoId,
            String asignadoNombre,
            LocalDateTime creadoEn,
            LocalDateTime actualizadoEn,
            List<ComentarioRespuesta> comentarios) {
    }

    public record ComentarioRespuesta(
            Long id,
            Long autorId,
            String autorNombre,
            String texto,
            LocalDateTime creadoEn) {
    }
}
