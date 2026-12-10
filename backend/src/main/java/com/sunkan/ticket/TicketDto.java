package com.sunkan.ticket;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;
import java.util.List;

/** Objetos de entrada y salida de la API de tickets. */
public final class TicketDto {

    private TicketDto() {
    }

    /** Datos para crear un ticket. areaId es opcional: siempre se usa el área del administrador. */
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

    /** Texto de un comentario nuevo. */
    public record Comentar(@NotBlank @Size(max = 1000) String texto) {
    }

    /** Ticket como lo recibe el frontend. Los comentarios van vacíos en el listado y llenos en el detalle. */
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

    /** Comentario como lo recibe el frontend. */
    public record ComentarioRespuesta(
            Long id,
            Long autorId,
            String autorNombre,
            String texto,
            LocalDateTime creadoEn) {
    }
}
