package com.sunkan.usuario;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla usuario. Spring Data genera cada consulta a partir del nombre del método. */
public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    // Búsqueda para el inicio de sesión.
    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    // Evitan correos repetidos al crear y al editar.
    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);

    // Indica si ya existe un super administrador al arrancar.
    boolean existsByRol(Rol rol);

    // Todos los usuarios ordenados por nombre.
    List<Usuario> findAllByOrderByNombreAsc();

    // Empleados activos de un área, para asignar tickets.
    List<Usuario> findByRolAndAreaIdAndActivoTrueOrderByNombreAsc(Rol rol, Long areaId);
}
