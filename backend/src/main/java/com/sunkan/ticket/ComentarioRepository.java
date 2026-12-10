package com.sunkan.ticket;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

/** Acceso a la tabla comentario. */
public interface ComentarioRepository extends JpaRepository<Comentario, Long> {

    // Comentarios de un ticket, del más antiguo al más reciente.
    List<Comentario> findByTicketIdOrderByCreadoEnAsc(Long ticketId);
}
