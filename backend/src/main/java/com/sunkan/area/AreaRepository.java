package com.sunkan.area;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla area. Spring Data genera cada consulta a partir del nombre del método. */
public interface AreaRepository extends JpaRepository<Area, Long> {

    // Todas las áreas ordenadas por nombre.
    List<Area> findAllByOrderByNombreAsc();

    // Evita nombres repetidos al crear.
    boolean existsByNombreIgnoreCase(String nombre);

    // Evita nombres repetidos al editar, sin contar el área que se edita.
    boolean existsByNombreIgnoreCaseAndIdNot(String nombre, Long id);
}
