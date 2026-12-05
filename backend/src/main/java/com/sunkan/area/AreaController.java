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

@RestController
@RequestMapping("/api/areas")
public class AreaController {

    private final AreaService servicio;

    public AreaController(AreaService servicio) {
        this.servicio = servicio;
    }

    /** Lectura para cualquier usuario autenticado (lo usan los selectores de los tickets). */
    @GetMapping
    public List<AreaDto.Respuesta> listar() {
        return servicio.listar();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public AreaDto.Respuesta crear(@Valid @RequestBody AreaDto.Crear r) {
        return servicio.crear(r);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public AreaDto.Respuesta actualizar(@PathVariable Long id, @Valid @RequestBody AreaDto.Actualizar r) {
        return servicio.actualizar(id, r);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    public void desactivar(@PathVariable Long id) {
        servicio.desactivar(id);
    }
}
