package com.sunkan.usuario;

import com.sunkan.common.ReglaNegocioException;
import com.sunkan.security.UsuarioSesion;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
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
 * Endpoints REST de usuarios bajo /api/usuarios.
 * Todo es exclusivo del super administrador, salvo la lista de empleados de un área.
 */
@RestController
@RequestMapping("/api/usuarios")
public class UsuarioController {

    private final UsuarioService servicio;

    public UsuarioController(UsuarioService servicio) {
        this.servicio = servicio;
    }

    /** Lista todos los usuarios. */
    @GetMapping
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public List<UsuarioDto.Respuesta> listar() {
        return servicio.listar();
    }

    /** Empleados activos de un área. El administrador de área solo ve la suya. */
    @GetMapping("/empleados")
    @PreAuthorize("hasAnyRole('SUPER_ADMIN','ADMIN_AREA')")
    public List<UsuarioDto.Respuesta> empleados(@AuthenticationPrincipal UsuarioSesion sesion,
                                                @RequestParam(required = false) Long areaId) {
        // El super administrador elige el área. El administrador de área siempre consulta la suya.
        Long area = sesion.rol() == Rol.SUPER_ADMIN ? areaId : sesion.areaId();
        if (area == null) {
            throw new ReglaNegocioException("Debes indicar un área");
        }
        return servicio.empleadosDeArea(area);
    }

    /** Crea una cuenta. Responde 201. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public UsuarioDto.Respuesta crear(@Valid @RequestBody UsuarioDto.Crear r) {
        return servicio.crear(r);
    }

    /** Edita una cuenta. Recibe el id de la sesión para impedir que alguien se desactive o cambie su propio rol. */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public UsuarioDto.Respuesta actualizar(@AuthenticationPrincipal UsuarioSesion sesion,
                                           @PathVariable Long id,
                                           @Valid @RequestBody UsuarioDto.Actualizar r) {
        return servicio.actualizar(sesion.id(), id, r);
    }

    /** Desactiva una cuenta (no la borra). Responde 204. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void desactivar(@AuthenticationPrincipal UsuarioSesion sesion, @PathVariable Long id) {
        servicio.desactivar(sesion.id(), id);
    }
}
