package com.reservasmart.service;

import com.reservasmart.dto.DashboardDto;
import com.reservasmart.dto.ReservaDto;
import com.reservasmart.entity.EstadoReserva;
import com.reservasmart.repository.ReservaRepository;
import com.reservasmart.repository.SalaRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DashboardService {

    private final SalaRepository salas;
    private final ReservaRepository reservas;
    private final Clock reloj;

    public DashboardService(SalaRepository salas, ReservaRepository reservas, Clock reloj) {
        this.salas = salas;
        this.reservas = reservas;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public DashboardDto consultar() {
        LocalDateTime ahora = LocalDateTime.now(reloj);
        LocalDate hoy = ahora.toLocalDate();
        List<ReservaDto> proximas = reservas
                .proximas(hoy, Horario.horaMinimaHoy(ahora), PageRequest.of(0, 5))
                .stream().map(ReservaDto::desde).toList();
        return new DashboardDto(
                salas.countByActivaTrue(),
                reservas.countByFechaAndEstado(hoy, EstadoReserva.CONFIRMADA),
                reservas.countByFechaAndEstado(hoy, EstadoReserva.CANCELADA),
                proximas);
    }
}
