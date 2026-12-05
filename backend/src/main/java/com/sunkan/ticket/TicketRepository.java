package com.sunkan.ticket;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRepository extends JpaRepository<Ticket, Long> {

    List<Ticket> findAllByOrderByActualizadoEnDesc();

    List<Ticket> findByAreaIdOrderByActualizadoEnDesc(Long areaId);

    List<Ticket> findByCreadorIdOrAsignadoIdOrderByActualizadoEnDesc(Long creadorId, Long asignadoId);
}
