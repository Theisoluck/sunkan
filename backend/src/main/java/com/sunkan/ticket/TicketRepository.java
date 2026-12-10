package com.sunkan.ticket;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla ticket. Todas las listas van del más reciente al más antiguo. */
public interface TicketRepository extends JpaRepository<Ticket, Long> {

    // Todos los tickets (super administrador).
    List<Ticket> findAllByOrderByActualizadoEnDesc();

    // Tickets de un área (administrador de área).
    List<Ticket> findByAreaIdOrderByActualizadoEnDesc(Long areaId);

    // Tickets asignados a un usuario (empleado).
    List<Ticket> findByAsignadoIdOrderByActualizadoEnDesc(Long asignadoId);
}
