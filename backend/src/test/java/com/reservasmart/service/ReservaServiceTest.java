package com.reservasmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.reservasmart.dto.CrearReserva;
import com.reservasmart.dto.DisponibilidadDto;
import com.reservasmart.dto.ReservaDto;
import com.reservasmart.entity.EstadoReserva;
import com.reservasmart.entity.Reserva;
import com.reservasmart.entity.Sala;
import com.reservasmart.repository.ReservaRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReservaServiceTest {

    @Mock
    ReservaRepository reservaRepository;

    @Mock
    SalaService salaService;

    ReservaService servicio;

    Sala salaActiva;
    Sala salaInactiva;

    @BeforeEach
    void configurar() {
        Clock reloj = Clock.fixed(
                Instant.parse("2026-12-14T15:00:00Z"),
                ZoneId.of("America/Bogota"));
        servicio = new ReservaService(reservaRepository, salaService, reloj);
        salaActiva = new Sala("Sala Activa", 4);
        salaInactiva = new Sala("Sala Inactiva", 4);
        salaInactiva.desactivar();
    }

    @Test
    @DisplayName("RF-02/PT-DIS-01: lista franjas desde el primer inicio válido")
    void listaFranjasDisponiblesSinHora() {
        // Arrange
        when(salaService.buscar(1L)).thenReturn(salaActiva);
        when(reservaRepository.horasConfirmadas(1L, LocalDate.of(2026, 12, 14)))
                .thenReturn(List.of(11));

        // Act
        DisponibilidadDto resultado = servicio.disponibilidad(
                1L, LocalDate.of(2026, 12, 14), null);

        // Assert
        assertEquals(8, resultado.franjas().size());
        assertFalse(resultado.franjas().get(1).disponible());
    }

    @Test
    @DisplayName("RF-02/PT-DIS-07: rechaza una fecha anterior")
    void rechazaFechaAnterior() {
        // Arrange
        when(salaService.buscar(1L)).thenReturn(salaActiva);

        // Act
        NegocioException error = assertThrows(NegocioException.class,
                () -> servicio.disponibilidad(1L, LocalDate.of(2026, 12, 13), null));

        // Assert
        assertEquals("FECHA_PASADA", error.getCodigo());
    }

    @Test
    @DisplayName("RF-02/PT-DIS-08: una sala inactiva no ofrece franjas libres")
    void marcaTodasLasFranjasInactivasComoNoDisponibles() {
        // Arrange
        when(salaService.buscar(2L)).thenReturn(salaInactiva);
        when(reservaRepository.horasConfirmadas(2L, LocalDate.of(2026, 12, 15)))
                .thenReturn(List.of());

        // Act
        DisponibilidadDto resultado = servicio.disponibilidad(
                2L, LocalDate.of(2026, 12, 15), "09:00");

        // Assert
        assertFalse(resultado.activa());
        assertEquals(1, resultado.franjas().size());
        assertFalse(resultado.franjas().getFirst().disponible());
    }

    @Test
    @DisplayName("RF-03/PT-RES-01: registra una reserva confirmada con franja libre")
    void registraReservaConfirmada() {
        // Arrange
        Sala sala = org.mockito.Mockito.mock(Sala.class);
        when(sala.getId()).thenReturn(1L);
        when(sala.isActiva()).thenReturn(true);
        when(salaService.bloquear(1L)).thenReturn(sala);
        when(reservaRepository.existeConfirmada(1L, LocalDate.of(2026, 12, 15), 8))
                .thenReturn(false);
        when(reservaRepository.saveAndFlush(any(Reserva.class)))
                .thenAnswer(invocacion -> invocacion.getArgument(0));

        // Act
        ReservaDto resultado = servicio.registrar(new CrearReserva(
                1L, LocalDate.of(2026, 12, 15), "08:00"));

        // Assert
        assertEquals(EstadoReserva.CONFIRMADA, resultado.estado());
        assertEquals("08:00", resultado.inicio());
        assertEquals("09:00", resultado.fin());
        verify(reservaRepository).saveAndFlush(any(Reserva.class));
    }

    @Test
    @DisplayName("RF-03/PT-RES-03: rechaza reservar en una sala inactiva")
    void rechazaSalaInactiva() {
        // Arrange
        when(salaService.bloquear(2L)).thenReturn(salaInactiva);

        // Act
        NegocioException error = assertThrows(NegocioException.class,
                () -> servicio.registrar(new CrearReserva(
                        2L, LocalDate.of(2026, 12, 15), "09:00")));

        // Assert
        assertEquals("SALA_INACTIVA", error.getCodigo());
        verify(reservaRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("RF-04/PT-RES-04: rechaza una franja ya confirmada")
    void rechazaFranjaOcupada() {
        // Arrange
        Sala sala = org.mockito.Mockito.mock(Sala.class);
        when(sala.getId()).thenReturn(1L);
        when(sala.isActiva()).thenReturn(true);
        when(salaService.bloquear(1L)).thenReturn(sala);
        when(reservaRepository.existeConfirmada(1L, LocalDate.of(2026, 12, 15), 10))
                .thenReturn(true);

        // Act
        NegocioException error = assertThrows(NegocioException.class,
                () -> servicio.registrar(new CrearReserva(
                        1L, LocalDate.of(2026, 12, 15), "10:00")));

        // Assert
        assertEquals("FRANJA_OCUPADA", error.getCodigo());
        verify(reservaRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("RF-03/PT-RES-05: rechaza una fecha o hora pasada")
    void rechazaFechaHoraPasada() {
        // Arrange
        Sala sala = org.mockito.Mockito.mock(Sala.class);
        when(salaService.bloquear(1L)).thenReturn(sala);

        // Act
        NegocioException error = assertThrows(NegocioException.class,
                () -> servicio.registrar(new CrearReserva(
                        1L, LocalDate.of(2026, 12, 14), "08:00")));

        // Assert
        assertEquals("FRANJA_PASADA", error.getCodigo());
        verify(reservaRepository, never()).saveAndFlush(any());
    }

    @Test
    @DisplayName("RF-06/PT-CAN-01: cancela una reserva antes de su inicio")
    void cancelaReservaAntesDelInicio() {
        // Arrange
        Reserva reserva = new Reserva(salaActiva,
                LocalDate.of(2026, 12, 15), 10);
        when(reservaRepository.buscarSalaId(20L)).thenReturn(Optional.of(1L));
        when(salaService.bloquear(1L)).thenReturn(salaActiva);
        when(reservaRepository.findById(20L)).thenReturn(Optional.of(reserva));

        // Act
        ReservaDto resultado = servicio.cancelar(20L);

        // Assert
        assertEquals(EstadoReserva.CANCELADA, resultado.estado());
        assertEquals(EstadoReserva.CANCELADA, reserva.getEstado());
    }

    @Test
    @DisplayName("RF-06/PT-CAN-02: la repetición de cancelación es idempotente")
    void cancelacionRepetidaNoModificaOtraReserva() {
        // Arrange
        Reserva reserva = new Reserva(salaActiva,
                LocalDate.of(2026, 12, 15), 10);
        reserva.cancelar();
        when(reservaRepository.buscarSalaId(20L)).thenReturn(Optional.of(1L));
        when(salaService.bloquear(1L)).thenReturn(salaActiva);
        when(reservaRepository.findById(20L)).thenReturn(Optional.of(reserva));

        // Act
        ReservaDto resultado = servicio.cancelar(20L);

        // Assert
        assertEquals(EstadoReserva.CANCELADA, resultado.estado());
    }

    @Test
    @DisplayName("RF-06/PT-CAN-04/PT-CAN-05: no cancela desde el inicio")
    void rechazaCancelarDesdeElInicio() {
        // Arrange
        Reserva reserva = new Reserva(salaActiva,
                LocalDate.of(2026, 12, 14), 10);
        when(reservaRepository.buscarSalaId(20L)).thenReturn(Optional.of(1L));
        when(salaService.bloquear(1L)).thenReturn(salaActiva);
        when(reservaRepository.findById(20L)).thenReturn(Optional.of(reserva));

        // Act
        NegocioException error = assertThrows(NegocioException.class,
                () -> servicio.cancelar(20L));

        // Assert
        assertEquals("RESERVA_INICIADA", error.getCodigo());
        assertEquals(EstadoReserva.CONFIRMADA, reserva.getEstado());
    }

    @Test
    @DisplayName("RF-06/PT-CAN-06: reserva inexistente produce 404")
    void rechazaReservaInexistente() {
        // Arrange
        when(reservaRepository.buscarSalaId(999L)).thenReturn(Optional.empty());

        // Act
        NegocioException error = assertThrows(NegocioException.class,
                () -> servicio.cancelar(999L));

        // Assert
        assertEquals("RESERVA_NO_ENCONTRADA", error.getCodigo());
        verify(salaService, never()).bloquear(anyLong());
    }
}
