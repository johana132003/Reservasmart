package com.reservasmart.dto;

import com.reservasmart.entity.EstadoReserva;
import com.reservasmart.entity.Reserva;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservaDto(
        Long id, Long salaId, LocalDate fecha, String inicio, String fin, EstadoReserva estado
) {
    public static ReservaDto desde(Reserva reserva) {
        LocalTime inicio = LocalTime.of(reserva.getHoraInicio(), 0);
        return new ReservaDto(reserva.getId(), reserva.getSala().getId(), reserva.getFecha(),
                inicio.toString(), inicio.plusHours(1).toString(), reserva.getEstado());
    }
}
