package com.sunkan.ticket;

import com.sunkan.area.Area;
import com.sunkan.area.AreaRepository;
import com.sunkan.common.PermisoDenegadoException;
import com.sunkan.common.RecursoNoEncontradoException;
import com.sunkan.common.ReglaNegocioException;
import com.sunkan.security.UsuarioSesion;
import com.sunkan.usuario.Rol;
import com.sunkan.usuario.Usuario;
import com.sunkan.usuario.UsuarioRepository;
import java.util.List;
import java.util.Objects;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Reglas de acceso a tickets:
 * SUPER_ADMIN ve y gestiona todo. ADMIN_AREA gestiona los tickets de su área.
 * EMPLEADO ve los tickets que creó o que tiene asignados, y solo cambia el estado de los suyos asignados.
 * Un ticket que el usuario no puede ver responde como inexistente (404).
 */
@Service
@Transactional
public class TicketService {

    private final TicketRepository tickets;
    private final ComentarioRepository comentarios;
    private final UsuarioRepository usuarios;
    private final AreaRepository areas;

    public TicketService(TicketRepository tickets,
                         ComentarioRepository comentarios,
                         UsuarioRepository usuarios,
                         AreaRepository areas) {
        this.tickets = tickets;
        this.comentarios = comentarios;
        this.usuarios = usuarios;
        this.areas = areas;
    }

    @Transactional(readOnly = true)
    public List<TicketDto.Respuesta> listar(UsuarioSesion s, Estado estado) {
        List<Ticket> lista = switch (s.rol()) {
            case SUPER_ADMIN -> tickets.findAllByOrderByActualizadoEnDesc();
            case ADMIN_AREA -> s.areaId() == null
                    ? List.of()
                    : tickets.findByAreaIdOrderByActualizadoEnDesc(s.areaId());
            case EMPLEADO -> tickets.findByAsignadoIdOrderByActualizadoEnDesc(s.id());
        };
        return lista.stream()
                .filter(t -> estado == null || t.getEstado() == estado)
                .map(t -> aRespuesta(t, List.of()))
                .toList();
    }

    @Transactional(readOnly = true)
    public TicketDto.Respuesta detalle(UsuarioSesion s, Long id) {
        Ticket t = visible(id, s);
        return aRespuesta(t, comentariosDe(id));
    }

    public TicketDto.Respuesta crear(UsuarioSesion s, TicketDto.Crear r) {
        if (s.rol() == Rol.EMPLEADO) {
            throw new PermisoDenegadoException("Los empleados no crean tickets: tu administrador de área lo crea y te lo asigna");
        }
        Area area;
        if (s.rol() == Rol.SUPER_ADMIN) {
            if (r.areaId() == null) {
                throw new ReglaNegocioException("Debes indicar el área del ticket");
            }
            area = areaActiva(r.areaId());
        } else {
            if (s.areaId() == null) {
                throw new PermisoDenegadoException("Tu cuenta no tiene un área asignada");
            }
            if (r.areaId() != null && !r.areaId().equals(s.areaId())) {
                throw new PermisoDenegadoException("Solo puedes crear tickets en tu área");
            }
            area = areaActiva(s.areaId());
        }

        Usuario asignado = null;
        if (r.asignadoId() != null) {
            if (s.rol() == Rol.EMPLEADO) {
                throw new PermisoDenegadoException("No puedes asignar tickets");
            }
            asignado = empleadoDeArea(r.asignadoId(), area.getId());
        }

        Ticket t = new Ticket();
        t.setTitulo(tituloLimpio(r.titulo()));
        t.setDescripcion(normalizarTexto(r.descripcion()));
        t.setPrioridad(r.prioridad());
        t.setEstado(Estado.ABIERTO);
        t.setArea(area);
        t.setCreador(usuarioActual(s));
        t.setAsignado(asignado);
        return aRespuesta(tickets.save(t), List.of());
    }

    public TicketDto.Respuesta actualizar(UsuarioSesion s, Long id, TicketDto.Actualizar r) {
        Ticket t = visible(id, s);
        if (s.rol() == Rol.EMPLEADO) {
            if (!esAsignadoA(t, s)) {
                throw new PermisoDenegadoException("Solo puedes actualizar tickets asignados a ti");
            }
            boolean otrosCambios = r.titulo() != null || r.descripcion() != null || r.prioridad() != null
                    || r.asignadoId() != null || r.desasignar();
            if (otrosCambios) {
                throw new PermisoDenegadoException("Solo puedes cambiar el estado del ticket");
            }
            if (t.getEstado() == Estado.CERRADO || r.estado() == Estado.CERRADO) {
                throw new PermisoDenegadoException("Solo el administrador de área puede cerrar o reabrir el ticket");
            }
            if (r.estado() != null) {
                t.setEstado(r.estado());
            }
        } else {
            if (!puedeGestionar(t, s)) {
                throw new PermisoDenegadoException("No puedes modificar tickets de otra área");
            }
            if (r.titulo() != null) {
                t.setTitulo(tituloLimpio(r.titulo()));
            }
            if (r.descripcion() != null) {
                t.setDescripcion(normalizarTexto(r.descripcion()));
            }
            if (r.prioridad() != null) {
                t.setPrioridad(r.prioridad());
            }
            if (r.estado() != null) {
                t.setEstado(r.estado());
            }
            if (r.desasignar()) {
                t.setAsignado(null);
            } else if (r.asignadoId() != null) {
                t.setAsignado(empleadoDeArea(r.asignadoId(), t.getArea().getId()));
            }
        }
        return aRespuesta(t, comentariosDe(id));
    }

    public void eliminar(UsuarioSesion s, Long id) {
        Ticket t = visible(id, s);
        if (!puedeGestionar(t, s)) {
            throw new PermisoDenegadoException("No puedes eliminar tickets de otra área");
        }
        tickets.delete(t);
    }

    public TicketDto.ComentarioRespuesta comentar(UsuarioSesion s, Long id, TicketDto.Comentar r) {
        Ticket t = visible(id, s);
        Comentario c = new Comentario();
        c.setTicket(t);
        c.setAutor(usuarioActual(s));
        c.setTexto(r.texto().trim());
        return aComentario(comentarios.save(c));
    }

    private Ticket visible(Long id, UsuarioSesion s) {
        Ticket t = tickets.findById(id).orElseThrow(RecursoNoEncontradoException::new);
        if (!puedeVer(t, s)) {
            throw new RecursoNoEncontradoException();
        }
        return t;
    }

    private boolean puedeVer(Ticket t, UsuarioSesion s) {
        return switch (s.rol()) {
            case SUPER_ADMIN -> true;
            case ADMIN_AREA -> Objects.equals(t.getArea().getId(), s.areaId());
            case EMPLEADO -> esAsignadoA(t, s);
        };
    }

    private boolean puedeGestionar(Ticket t, UsuarioSesion s) {
        return s.rol() == Rol.SUPER_ADMIN
                || (s.rol() == Rol.ADMIN_AREA && Objects.equals(t.getArea().getId(), s.areaId()));
    }

    private boolean esAsignadoA(Ticket t, UsuarioSesion s) {
        return t.getAsignado() != null && s.id().equals(t.getAsignado().getId());
    }

    private Area areaActiva(Long areaId) {
        return areas.findById(areaId)
                .filter(Area::isActivo)
                .orElseThrow(() -> new ReglaNegocioException("El área no existe o está inactiva"));
    }

    private Usuario empleadoDeArea(Long usuarioId, Long areaId) {
        return usuarios.findById(usuarioId)
                .filter(u -> u.getRol() == Rol.EMPLEADO && u.isActivo()
                        && u.getArea() != null && areaId.equals(u.getArea().getId()))
                .orElseThrow(() -> new ReglaNegocioException("El empleado no existe o no pertenece al área"));
    }

    private Usuario usuarioActual(UsuarioSesion s) {
        return usuarios.findById(s.id())
                .orElseThrow(() -> new PermisoDenegadoException("Tu sesión ya no es válida"));
    }

    private List<TicketDto.ComentarioRespuesta> comentariosDe(Long ticketId) {
        return comentarios.findByTicketIdOrderByCreadoEnAsc(ticketId).stream().map(this::aComentario).toList();
    }

    private String tituloLimpio(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new ReglaNegocioException("El título no puede estar vacío");
        }
        return titulo.trim();
    }

    private String normalizarTexto(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    private TicketDto.Respuesta aRespuesta(Ticket t, List<TicketDto.ComentarioRespuesta> cs) {
        Usuario asignado = t.getAsignado();
        return new TicketDto.Respuesta(
                t.getId(),
                t.getTitulo(),
                t.getDescripcion(),
                t.getEstado(),
                t.getPrioridad(),
                t.getArea().getId(),
                t.getArea().getNombre(),
                t.getCreador().getId(),
                t.getCreador().getNombre(),
                asignado == null ? null : asignado.getId(),
                asignado == null ? null : asignado.getNombre(),
                t.getCreadoEn(),
                t.getActualizadoEn(),
                cs);
    }

    private TicketDto.ComentarioRespuesta aComentario(Comentario c) {
        return new TicketDto.ComentarioRespuesta(
                c.getId(),
                c.getAutor().getId(),
                c.getAutor().getNombre(),
                c.getTexto(),
                c.getCreadoEn());
    }
}
