package com.sunkan.area;

import com.sunkan.common.RecursoNoEncontradoException;
import com.sunkan.common.ReglaNegocioException;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AreaService {

    private final AreaRepository areas;

    public AreaService(AreaRepository areas) {
        this.areas = areas;
    }

    @Transactional(readOnly = true)
    public List<AreaDto.Respuesta> listar() {
        return areas.findAllByOrderByNombreAsc().stream().map(AreaDto.Respuesta::de).toList();
    }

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

    private Area buscar(Long id) {
        return areas.findById(id).orElseThrow(RecursoNoEncontradoException::new);
    }

    private String normalizarDescripcion(String descripcion) {
        return descripcion == null || descripcion.isBlank() ? null : descripcion.trim();
    }
}
