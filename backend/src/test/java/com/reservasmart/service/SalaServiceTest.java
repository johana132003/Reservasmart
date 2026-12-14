package com.reservasmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.reservasmart.dto.CrearSala;
import com.reservasmart.dto.EditarSala;
import com.reservasmart.dto.SalaDto;
import com.reservasmart.entity.Sala;
import com.reservasmart.repository.ReservaRepository;
import com.reservasmart.repository.SalaRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class SalaServiceTest {

    @Mock
    SalaRepository salaRepository;

    @Mock
    ReservaRepository reservaRepository;

    SalaService servicio;

    @BeforeEach
    void configurar() {
        Clock reloj = Clock.fixed(
                Instant.parse("2026-12-14T15:00:00Z"),
                ZoneId.of("America/Bogota"));
        servicio = new SalaService(salaRepository, reservaRepository, reloj);
    }

    @Test
    @DisplayName("RF-01/PT-SAL-01: crea una sala activa con datos válidos")
    void creaSalaActiva() {
        // Arrange
        CrearSala datos = new CrearSala("  Sala QA  ", 4);
        when(salaRepository.save(any(Sala.class))).thenAnswer(invocacion -> invocacion.getArgument(0));

        // Act
        SalaDto resultado = servicio.crear(datos);

        // Assert
        ArgumentCaptor<Sala> captor = ArgumentCaptor.forClass(Sala.class);
        verify(salaRepository).save(captor.capture());
        assertEquals("Sala QA", captor.getValue().getNombre());
        assertEquals(4, captor.getValue().getCapacidad());
        assertTrue(resultado.activa());
    }

    @Test
    @DisplayName("RF-01/PT-SAL-05: edita nombre y capacidad sin perder el estado")
    void editaSalaActiva() {
        // Arrange
        Sala sala = new Sala("Sala Vieja", 2);
        when(salaRepository.buscarParaActualizar(7L)).thenReturn(Optional.of(sala));

        // Act
        SalaDto resultado = servicio.editar(7L, new EditarSala("  Sala Nueva  ", 8));

        // Assert
        assertEquals("Sala Nueva", resultado.nombre());
        assertEquals(8, resultado.capacidad());
        assertTrue(resultado.activa());
    }

    @Test
    @DisplayName("RF-01/PT-SAL-07: impide desactivar con confirmadas futuras")
    void impideDesactivarConReservaFutura() {
        // Arrange
        Sala sala = new Sala("Sala QA", 4);
        when(salaRepository.buscarParaActualizar(7L)).thenReturn(Optional.of(sala));
        when(reservaRepository.hayConfirmadasDesde(
                7L, LocalDate.of(2026, 12, 14), 10)).thenReturn(true);

        // Act
        NegocioException error = assertThrows(NegocioException.class,
                () -> servicio.desactivar(7L));

        // Assert
        assertEquals("SALA_CON_RESERVAS", error.getCodigo());
        assertTrue(sala.isActiva());
    }

    @Test
    @DisplayName("RF-01/PT-SAL-08: permite desactivar sin confirmadas vigentes")
    void permiteDesactivarSinConfirmadasVigentes() {
        // Arrange
        Sala sala = new Sala("Sala QA", 4);
        when(salaRepository.buscarParaActualizar(7L)).thenReturn(Optional.of(sala));
        when(reservaRepository.hayConfirmadasDesde(
                7L, LocalDate.of(2026, 12, 14), 10)).thenReturn(false);

        // Act
        SalaDto resultado = servicio.desactivar(7L);

        // Assert
        assertFalse(resultado.activa());
        assertFalse(sala.isActiva());
    }

    @Test
    @DisplayName("RF-01/PT-SAL-09: una sala inexistente produce 404")
    void rechazaSalaInexistente() {
        // Arrange
        when(salaRepository.buscarParaActualizar(999L)).thenReturn(Optional.empty());

        // Act
        NegocioException error = assertThrows(NegocioException.class,
                () -> servicio.desactivar(999L));

        // Assert
        assertEquals("SALA_NO_ENCONTRADA", error.getCodigo());
    }
}
