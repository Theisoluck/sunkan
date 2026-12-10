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
 * SUPER_ADMIN ve y gestiona todos los tickets, pero no los crea.
 * ADMIN_AREA crea y gestiona los tickets de su área.
 * EMPLEADO solo ve los tickets que tiene asignados y solo cambia su estado, sin cerrarlos ni reabrirlos.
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

    /** Lista según el rol (todo, los del área o los asignados) y después aplica el filtro de estado. */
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

    /** Detalle con comentarios, solo si el usuario puede ver el ticket. */
    @Transactional(readOnly = true)
    public TicketDto.Respuesta detalle(UsuarioSesion s, Long id) {
        Ticket t = visible(id, s);
        return aRespuesta(t, comentariosDe(id));
    }

    /**
     * Crea un ticket ABIERTO en el área del administrador.
     * Si trae a quién asignarlo, debe ser un empleado activo de esa área.
     */
    public TicketDto.Respuesta crear(UsuarioSesion s, TicketDto.Crear r) {
        if (s.rol() != Rol.ADMIN_AREA) {
            throw new PermisoDenegadoException("Solo el administrador de área crea tickets en su área");
        }
        if (s.areaId() == null) {
            throw new PermisoDenegadoException("Tu cuenta no tiene un área asignada");
        }
        if (r.areaId() != null && !r.areaId().equals(s.areaId())) {
            throw new PermisoDenegadoException("Solo puedes crear tickets en tu área");
        }
        Area area = areaActiva(s.areaId());

        Usuario asignado = null;
        if (r.asignadoId() != null) {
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

    /**
     * Aplica solo los campos que vienen en la petición.
     * Empleado: solo cambia el estado de su ticket asignado y no puede cerrarlo ni reabrirlo.
     * Administradores: cambian cualquier campo de los tickets que gestionan.
     */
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

    /** Borra el ticket. Solo el super administrador o el administrador de su área. */
    public void eliminar(UsuarioSesion s, Long id) {
        Ticket t = visible(id, s);
        if (!puedeGestionar(t, s)) {
            throw new PermisoDenegadoException("No puedes eliminar tickets de otra área");
        }
        tickets.delete(t);
    }

    /** Agrega un comentario de cualquier usuario que pueda ver el ticket. */
    public TicketDto.ComentarioRespuesta comentar(UsuarioSesion s, Long id, TicketDto.Comentar r) {
        Ticket t = visible(id, s);
        Comentario c = new Comentario();
        c.setTicket(t);
        c.setAutor(usuarioActual(s));
        c.setTexto(r.texto().trim());
        return aComentario(comentarios.save(c));
    }

    /** Busca el ticket y comprueba que el usuario lo puede ver. Si no, responde 404 como si no existiera. */
    private Ticket visible(Long id, UsuarioSesion s) {
        Ticket t = tickets.findById(id).orElseThrow(RecursoNoEncontradoException::new);
        if (!puedeVer(t, s)) {
            throw new RecursoNoEncontradoException();
        }
        return t;
    }

    /** Regla de lectura por rol. */
    private boolean puedeVer(Ticket t, UsuarioSesion s) {
        return switch (s.rol()) {
            case SUPER_ADMIN -> true;
            case ADMIN_AREA -> Objects.equals(t.getArea().getId(), s.areaId());
            case EMPLEADO -> esAsignadoA(t, s);
        };
    }

    /** Regla de edición: super administrador o administrador del área del ticket. */
    private boolean puedeGestionar(Ticket t, UsuarioSesion s) {
        return s.rol() == Rol.SUPER_ADMIN
                || (s.rol() == Rol.ADMIN_AREA && Objects.equals(t.getArea().getId(), s.areaId()));
    }

    /** true si el ticket está asignado al usuario de la sesión. */
    private boolean esAsignadoA(Ticket t, UsuarioSesion s) {
        return t.getAsignado() != null && s.id().equals(t.getAsignado().getId());
    }

    /** Devuelve el área si existe y está activa. */
    private Area areaActiva(Long areaId) {
        return areas.findById(areaId)
                .filter(Area::isActivo)
                .orElseThrow(() -> new ReglaNegocioException("El área no existe o está inactiva"));
    }

    /** Valida que el usuario sea un empleado activo del área indicada. */
    private Usuario empleadoDeArea(Long usuarioId, Long areaId) {
        return usuarios.findById(usuarioId)
                .filter(u -> u.getRol() == Rol.EMPLEADO && u.isActivo()
                        && u.getArea() != null && areaId.equals(u.getArea().getId()))
                .orElseThrow(() -> new ReglaNegocioException("El empleado no existe o no pertenece al área"));
    }

    /** Carga desde la base al usuario de la sesión. */
    private Usuario usuarioActual(UsuarioSesion s) {
        return usuarios.findById(s.id())
                .orElseThrow(() -> new PermisoDenegadoException("Tu sesión ya no es válida"));
    }

    /** Comentarios del ticket en orden cronológico. */
    private List<TicketDto.ComentarioRespuesta> comentariosDe(Long ticketId) {
        return comentarios.findByTicketIdOrderByCreadoEnAsc(ticketId).stream().map(this::aComentario).toList();
    }

    /** Rechaza títulos vacíos y quita espacios sobrantes. */
    private String tituloLimpio(String titulo) {
        if (titulo == null || titulo.isBlank()) {
            throw new ReglaNegocioException("El título no puede estar vacío");
        }
        return titulo.trim();
    }

    /** Convierte un texto vacío en null y quita espacios sobrantes. */
    private String normalizarTexto(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }

    /** Convierte la entidad Ticket en el objeto que se envía al frontend. */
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

    /** Convierte la entidad Comentario en el objeto que se envía al frontend. */
    private TicketDto.ComentarioRespuesta aComentario(Comentario c) {
        return new TicketDto.ComentarioRespuesta(
                c.getId(),
                c.getAutor().getId(),
                c.getAutor().getNombre(),
                c.getTexto(),
                c.getCreadoEn());
    }
}
