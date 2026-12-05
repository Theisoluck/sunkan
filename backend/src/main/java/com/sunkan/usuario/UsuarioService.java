package com.sunkan.usuario;

import com.sunkan.area.Area;
import com.sunkan.area.AreaRepository;
import com.sunkan.common.RecursoNoEncontradoException;
import com.sunkan.common.ReglaNegocioException;
import java.util.List;
import java.util.Locale;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioService {

    private final UsuarioRepository usuarios;
    private final AreaRepository areas;
    private final PasswordEncoder encoder;

    public UsuarioService(UsuarioRepository usuarios, AreaRepository areas, PasswordEncoder encoder) {
        this.usuarios = usuarios;
        this.areas = areas;
        this.encoder = encoder;
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto.Respuesta> listar() {
        return usuarios.findAllByOrderByNombreAsc().stream().map(UsuarioDto.Respuesta::de).toList();
    }

    @Transactional(readOnly = true)
    public List<UsuarioDto.Respuesta> empleadosDeArea(Long areaId) {
        if (areaId == null) {
            throw new ReglaNegocioException("Debes indicar un área");
        }
        return usuarios.findByRolAndAreaIdAndActivoTrueOrderByNombreAsc(Rol.EMPLEADO, areaId)
                .stream()
                .map(UsuarioDto.Respuesta::de)
                .toList();
    }

    public UsuarioDto.Respuesta crear(UsuarioDto.Crear r) {
        String correo = normalizarCorreo(r.correo());
        if (usuarios.existsByCorreoIgnoreCase(correo)) {
            throw new ReglaNegocioException("Ya existe una cuenta con ese correo");
        }
        Usuario u = new Usuario();
        u.setNombre(r.nombre().trim());
        u.setCorreo(correo);
        u.setPasswordHash(encoder.encode(r.password()));
        u.setActivo(true);
        aplicarRolYArea(u, r.rol(), r.areaId());
        return UsuarioDto.Respuesta.de(usuarios.save(u));
    }

    public UsuarioDto.Respuesta actualizar(Long sesionId, Long id, UsuarioDto.Actualizar r) {
        Usuario u = buscar(id);
        String correo = normalizarCorreo(r.correo());
        if (usuarios.existsByCorreoIgnoreCaseAndIdNot(correo, id)) {
            throw new ReglaNegocioException("Ya existe una cuenta con ese correo");
        }
        if (id.equals(sesionId)) {
            if (!r.activo()) {
                throw new ReglaNegocioException("No puedes desactivar tu propia cuenta");
            }
            if (r.rol() != u.getRol()) {
                throw new ReglaNegocioException("No puedes cambiar tu propio rol");
            }
        }
        u.setNombre(r.nombre().trim());
        u.setCorreo(correo);
        if (r.password() != null && !r.password().isBlank()) {
            u.setPasswordHash(encoder.encode(r.password()));
        }
        u.setActivo(r.activo());
        aplicarRolYArea(u, r.rol(), r.areaId());
        return UsuarioDto.Respuesta.de(u);
    }

    /** Baja lógica: conserva el historial de tickets y comentarios del usuario. */
    public void desactivar(Long sesionId, Long id) {
        if (id.equals(sesionId)) {
            throw new ReglaNegocioException("No puedes desactivar tu propia cuenta");
        }
        buscar(id).setActivo(false);
    }

    private Usuario buscar(Long id) {
        return usuarios.findById(id).orElseThrow(RecursoNoEncontradoException::new);
    }

    private void aplicarRolYArea(Usuario u, Rol rol, Long areaId) {
        if (rol == Rol.SUPER_ADMIN) {
            u.setArea(null);
        } else {
            if (areaId == null) {
                throw new ReglaNegocioException("Los administradores de área y los empleados requieren un área");
            }
            Area area = areas.findById(areaId)
                    .filter(Area::isActivo)
                    .orElseThrow(() -> new ReglaNegocioException("El área no existe o está inactiva"));
            u.setArea(area);
        }
        u.setRol(rol);
    }

    private String normalizarCorreo(String correo) {
        return correo.trim().toLowerCase(Locale.ROOT);
    }
}
