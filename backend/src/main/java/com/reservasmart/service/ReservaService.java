package com.reservasmart.service;

import com.reservasmart.dto.CrearReserva;
import com.reservasmart.dto.DisponibilidadDto;
import com.reservasmart.dto.FranjaDto;
import com.reservasmart.dto.ReservaDto;
import com.reservasmart.entity.EstadoReserva;
import com.reservasmart.entity.Reserva;
import com.reservasmart.entity.Sala;
import com.reservasmart.repository.ReservaRepository;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReservaService {

    private final ReservaRepository reservas;
    private final SalaService salas;
    private final Clock reloj;

    public ReservaService(ReservaRepository reservas, SalaService salas, Clock reloj) {
        this.reservas = reservas;
        this.salas = salas;
        this.reloj = reloj;
    }

    @Transactional(readOnly = true)
    public DisponibilidadDto disponibilidad(Long salaId, LocalDate fecha, String inicio) {
        Sala sala = salas.buscar(salaId);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        if (fecha.isBefore(ahora.toLocalDate())) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "FECHA_PASADA",
                    "La fecha de disponibilidad debe ser hoy o un día posterior.");
        }

        int primera = Horario.PRIMER_INICIO;
        int ultima = Horario.ULTIMO_INICIO;
        if (inicio != null) {
            primera = Horario.validarInicio(fecha, inicio, ahora);
            ultima = primera;
        } else if (fecha.equals(ahora.toLocalDate())) {
            primera = Math.max(primera, Horario.horaMinimaHoy(ahora));
        }

        List<Integer> ocupadas = reservas.horasConfirmadas(salaId, fecha);
        List<FranjaDto> franjas = new ArrayList<>();
        for (int hora = primera; hora <= ultima; hora++) {
            LocalTime desde = LocalTime.of(hora, 0);
            boolean libre = sala.isActiva() && !ocupadas.contains(hora);
            franjas.add(new FranjaDto(desde.toString(), desde.plusHours(1).toString(), libre));
        }
        return new DisponibilidadDto(salaId, fecha, sala.isActiva(), franjas);
    }

    @Transactional
    public ReservaDto registrar(CrearReserva datos) {
        Sala sala = salas.bloquear(datos.salaId());
        int hora = Horario.validarInicio(datos.fecha(), datos.inicio(), LocalDateTime.now(reloj));
        if (!sala.isActiva()) {
            throw new NegocioException(HttpStatus.CONFLICT, "SALA_INACTIVA",
                    "No se puede reservar una sala inactiva.");
        }
        if (reservas.existeConfirmada(sala.getId(), datos.fecha(), hora)) {
            throw NegocioException.franjaOcupada();
        }
        Reserva nueva = new Reserva(sala, datos.fecha(), hora);
        return ReservaDto.desde(reservas.saveAndFlush(nueva));
    }

    @Transactional(readOnly = true)
    public List<ReservaDto> listar(Long salaId, LocalDate fecha, EstadoReserva estado) {
        return reservas.filtrar(salaId, fecha, estado).stream().map(ReservaDto::desde).toList();
    }

    @Transactional(readOnly = true)
    public ReservaDto obtener(Long id) {
        return ReservaDto.desde(buscar(id));
    }

    @Transactional
    public ReservaDto cancelar(Long id) {
        // Leer el estado de la reserva solo después de obtener el bloqueo de su sala.
        Long salaId = reservas.buscarSalaId(id).orElseThrow(ReservaService::reservaNoEncontrada);
        salas.bloquear(salaId);
        Reserva reserva = buscar(id);
        if (reserva.getEstado() == EstadoReserva.CANCELADA) {
            return ReservaDto.desde(reserva);
        }
        LocalDateTime inicio = reserva.getFecha().atTime(reserva.getHoraInicio(), 0);
        if (!LocalDateTime.now(reloj).isBefore(inicio)) {
            throw new NegocioException(HttpStatus.CONFLICT, "RESERVA_INICIADA",
                    "Solo se puede cancelar una reserva antes de su inicio.");
        }
        reserva.cancelar();
        return ReservaDto.desde(reserva);
    }

    private Reserva buscar(Long id) {
        return reservas.findById(id).orElseThrow(ReservaService::reservaNoEncontrada);
    }

    private static NegocioException reservaNoEncontrada() {
        return new NegocioException(HttpStatus.NOT_FOUND, "RESERVA_NO_ENCONTRADA",
                "La reserva solicitada no existe.");
    }
}
