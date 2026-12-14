package com.reservasmart.repository;

import com.reservasmart.entity.EstadoReserva;
import com.reservasmart.entity.Reserva;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ReservaRepository extends JpaRepository<Reserva, Long> {

    @Query("select r.sala.id from Reserva r where r.id = :reservaId")
    Optional<Long> buscarSalaId(@Param("reservaId") Long reservaId);

    @Query("""
            select r from Reserva r
            where (:salaId is null or r.sala.id = :salaId)
              and (:fecha is null or r.fecha = :fecha)
              and (:estado is null or r.estado = :estado)
            order by r.fecha, r.horaInicio, r.id
            """)
    List<Reserva> filtrar(@Param("salaId") Long salaId, @Param("fecha") LocalDate fecha,
                          @Param("estado") EstadoReserva estado);

    @Query("""
            select r.horaInicio from Reserva r
            where r.sala.id = :salaId and r.fecha = :fecha
              and r.estado = com.reservasmart.entity.EstadoReserva.CONFIRMADA
            """)
    List<Integer> horasConfirmadas(@Param("salaId") Long salaId, @Param("fecha") LocalDate fecha);

    @Query("""
            select count(r) > 0 from Reserva r
            where r.sala.id = :salaId and r.fecha = :fecha and r.horaInicio = :hora
              and r.estado = com.reservasmart.entity.EstadoReserva.CONFIRMADA
            """)
    boolean existeConfirmada(@Param("salaId") Long salaId, @Param("fecha") LocalDate fecha,
                             @Param("hora") int hora);

    @Query("""
            select count(r) > 0 from Reserva r
            where r.sala.id = :salaId and r.estado = com.reservasmart.entity.EstadoReserva.CONFIRMADA
              and (r.fecha > :fecha or (r.fecha = :fecha and r.horaInicio >= :horaMinima))
            """)
    boolean hayConfirmadasDesde(@Param("salaId") Long salaId, @Param("fecha") LocalDate fecha,
                                @Param("horaMinima") int horaMinima);

    long countByFechaAndEstado(LocalDate fecha, EstadoReserva estado);

    @Query("""
            select r from Reserva r
            where r.estado = com.reservasmart.entity.EstadoReserva.CONFIRMADA
              and (r.fecha > :fecha or (r.fecha = :fecha and r.horaInicio >= :horaMinima))
            order by r.fecha, r.horaInicio, r.id
            """)
    List<Reserva> proximas(@Param("fecha") LocalDate fecha, @Param("horaMinima") int horaMinima,
                           Pageable limite);
}
