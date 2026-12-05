package com.sunkan.usuario;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCase(String correo);

    boolean existsByCorreoIgnoreCaseAndIdNot(String correo, Long id);

    boolean existsByRol(Rol rol);

    List<Usuario> findAllByOrderByNombreAsc();

    List<Usuario> findByRolAndAreaIdAndActivoTrueOrderByNombreAsc(Rol rol, Long areaId);
}
