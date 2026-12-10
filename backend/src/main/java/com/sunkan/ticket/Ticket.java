package com.sunkan.ticket;

import com.sunkan.area.Area;
import com.sunkan.usuario.Usuario;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Entidad JPA de la tabla ticket: una solicitud de trabajo dirigida a un área. */
@Entity
@Table(name = "ticket")
@Getter
@Setter
@NoArgsConstructor
public class Ticket {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(length = 2000)
    private String descripcion;

    // Los enum se guardan como texto (ABIERTO, EN_PROCESO, CERRADO) y no como número.
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Estado estado = Estado.ABIERTO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Prioridad prioridad;

    @ManyToOne(optional = false)
    @JoinColumn(name = "area_id")
    private Area area;

    @ManyToOne(optional = false)
    @JoinColumn(name = "creador_id")
    private Usuario creador;

    // Puede ser null: un ticket puede estar sin asignar.
    @ManyToOne
    @JoinColumn(name = "asignado_id")
    private Usuario asignado;

    @Column(name = "creado_en", nullable = false, updatable = false)
    private LocalDateTime creadoEn = LocalDateTime.now();

    @Column(name = "actualizado_en", nullable = false)
    private LocalDateTime actualizadoEn = LocalDateTime.now();

    // JPA llama a este método antes de cada UPDATE para registrar la fecha del último cambio.
    @PreUpdate
    void alActualizar() {
        actualizadoEn = LocalDateTime.now();
    }
}
