package com.sunkan.area;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Endpoints REST de áreas bajo /api/areas.
 * Leer: cualquier usuario con sesión. Crear, editar y desactivar: solo SUPER_ADMIN.
 */
@RestController
@RequestMapping("/api/areas")
public class AreaController {

    private final AreaService servicio;

    // Spring inyecta el servicio por constructor.
    public AreaController(AreaService servicio) {
        this.servicio = servicio;
    }

    /** Lectura para cualquier usuario autenticado (lo usan los selectores de los tickets). */
    @GetMapping
    public List<AreaDto.Respuesta> listar() {
        return servicio.listar();
    }

    /** Crea un área nueva. Responde 201. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public AreaDto.Respuesta crear(@Valid @RequestBody AreaDto.Crear r) {
        return servicio.crear(r);
    }

    /** Actualiza nombre, descripción y estado activo de un área. */
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public AreaDto.Respuesta actualizar(@PathVariable Long id, @Valid @RequestBody AreaDto.Actualizar r) {
        return servicio.actualizar(id, r);
    }

    /** Desactiva el área (no la borra). Responde 204. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void desactivar(@PathVariable Long id) {
        servicio.desactivar(id);
    }
}
