package com.sunkan.ticket;

import com.sunkan.security.UsuarioSesion;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints REST de tickets bajo /api/tickets.
 * El controlador solo recibe la petición. Los permisos por rol y área se revisan en TicketService.
 */
@RestController
@RequestMapping("/api/tickets")
public class TicketController {

    private final TicketService servicio;

    public TicketController(TicketService servicio) {
        this.servicio = servicio;
    }

    /** Lista los tickets que el usuario puede ver. Filtro opcional: ?estado=ABIERTO. */
    @GetMapping
    public List<TicketDto.Respuesta> listar(@AuthenticationPrincipal UsuarioSesion sesion,
                                            @RequestParam(required = false) Estado estado) {
        return servicio.listar(sesion, estado);
    }

    /** Crea un ticket. Solo el administrador de área. Responde 201. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TicketDto.Respuesta crear(@AuthenticationPrincipal UsuarioSesion sesion,
                                     @Valid @RequestBody TicketDto.Crear r) {
        return servicio.crear(sesion, r);
    }

    /** Detalle de un ticket con sus comentarios. */
    @GetMapping("/{id}")
    public TicketDto.Respuesta detalle(@AuthenticationPrincipal UsuarioSesion sesion, @PathVariable Long id) {
        return servicio.detalle(sesion, id);
    }

    /** Cambia estado, prioridad, asignación o textos, según el rol. */
    @PutMapping("/{id}")
    public TicketDto.Respuesta actualizar(@AuthenticationPrincipal UsuarioSesion sesion,
                                          @PathVariable Long id,
                                          @Valid @RequestBody TicketDto.Actualizar r) {
        return servicio.actualizar(sesion, id, r);
    }

    /** Elimina el ticket. Solo quien gestiona su área. Responde 204. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void eliminar(@AuthenticationPrincipal UsuarioSesion sesion, @PathVariable Long id) {
        servicio.eliminar(sesion, id);
    }

    /** Agrega un comentario a un ticket que el usuario puede ver. */
    @PostMapping("/{id}/comentarios")
    @ResponseStatus(HttpStatus.CREATED)
    public TicketDto.ComentarioRespuesta comentar(@AuthenticationPrincipal UsuarioSesion sesion,
                                                  @PathVariable Long id,
                                                  @Valid @RequestBody TicketDto.Comentar r) {
        return servicio.comentar(sesion, id, r);
    }
}
