package com.reservasmart.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;

@Entity
@Table(name = "reserva")
public class Reserva {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sala_id", nullable = false, updatable = false)
    private Sala sala;

    @Column(nullable = false, updatable = false)
    private LocalDate fecha;

    @Column(name = "hora_inicio", nullable = false, updatable = false)
    private int horaInicio;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(nullable = false, length = 10)
    private EstadoReserva estado = EstadoReserva.CONFIRMADA;

    protected Reserva() {
    }

    public Reserva(Sala sala, LocalDate fecha, int horaInicio) {
        this.sala = sala;
        this.fecha = fecha;
        this.horaInicio = horaInicio;
    }

    public void cancelar() {
        estado = EstadoReserva.CANCELADA;
    }

    public Long getId() {
        return id;
    }

    public Sala getSala() {
        return sala;
    }

    public LocalDate getFecha() {
        return fecha;
    }

    public int getHoraInicio() {
        return horaInicio;
    }

    public EstadoReserva getEstado() {
        return estado;
    }
}
