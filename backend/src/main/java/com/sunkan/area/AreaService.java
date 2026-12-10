package com.sunkan.area;

import com.sunkan.common.RecursoNoEncontradoException;
import com.sunkan.common.ReglaNegocioException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Lógica de negocio de áreas.
 * Cada método corre en una transacción: si algo falla, no se guarda nada.
 */
@Service
@Transactional
public class AreaService {

    private final AreaRepository areas;

    public AreaService(AreaRepository areas) {
        this.areas = areas;
    }

    /** Lista todas las áreas, activas e inactivas, ordenadas por nombre. */
    @Transactional(readOnly = true)
    public List<AreaDto.Respuesta> listar() {
        return areas.findAllByOrderByNombreAsc().stream().map(AreaDto.Respuesta::de).toList();
    }

    /** Crea un área si el nombre no está repetido. */
    public AreaDto.Respuesta crear(AreaDto.Crear r) {
        String nombre = r.nombre().trim();
        if (areas.existsByNombreIgnoreCase(nombre)) {
            throw new ReglaNegocioException("Ya existe un área con ese nombre");
        }
        Area a = new Area();
        a.setNombre(nombre);
        a.setDescripcion(normalizarDescripcion(r.descripcion()));
        return AreaDto.Respuesta.de(areas.save(a));
    }

    /**
     * Edita un área. No hace falta llamar a save: la entidad está dentro de la transacción
     * y JPA guarda los cambios al terminar el método.
     */
    public AreaDto.Respuesta actualizar(Long id, AreaDto.Actualizar r) {
        Area a = buscar(id);
        String nombre = r.nombre().trim();
        if (areas.existsByNombreIgnoreCaseAndIdNot(nombre, id)) {
            throw new ReglaNegocioException("Ya existe un área con ese nombre");
        }
        a.setNombre(nombre);
        a.setDescripcion(normalizarDescripcion(r.descripcion()));
        a.setActivo(r.activo());
        return AreaDto.Respuesta.de(a);
    }

    /** Baja lógica: los tickets y usuarios ligados al área conservan su referencia. */
    public void desactivar(Long id) {
        buscar(id).setActivo(false);
    }

    /** Busca el área o responde 404. */
    private Area buscar(Long id) {
        return areas.findById(id).orElseThrow(RecursoNoEncontradoException::new);
    }

    /** Convierte una descripción vacía en null y quita espacios sobrantes. */
    private String normalizarDescripcion(String descripcion) {
        return descripcion == null || descripcion.isBlank() ? null : descripcion.trim();
    }
}
