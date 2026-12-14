package com.reservasmart.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class HorarioTest {

    @Test
    @DisplayName("RF-02/PT-DIS-04: acepta 08:00 en punto")
    void aceptaInicioEnPrimerLimite() {
        LocalDate hoy = LocalDate.of(2026, 12, 14);
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 14, 8, 0, 0);

        int hora = Horario.validarInicio(hoy, "08:00", ahora);

        assertEquals(8, hora);
    }

    @Test
    @DisplayName("RF-02/PT-DIS-05: rechaza 08:00 un segundo después")
    void rechazaInicioPasadoPorUnSegundo() {
        LocalDate hoy = LocalDate.of(2026, 12, 14);
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 14, 8, 0, 1);

        NegocioException error = assertThrows(NegocioException.class,
                () -> Horario.validarInicio(hoy, "08:00", ahora));

        assertEquals("FRANJA_PASADA", error.getCodigo());
    }

    @Test
    @DisplayName("RF-02/PT-DIS-06: rechaza formatos y horas fuera de los límites")
    void rechazaFormatosYHorariosFueraDeRango() {
        LocalDate hoy = LocalDate.of(2026, 12, 14);
        LocalDateTime ahora = hoy.atStartOfDay();

        for (String inicio : new String[]{"07:00", "08:30", "17:30", "18:00", "8:00", "08:00:00"}) {
            NegocioException error = assertThrows(NegocioException.class,
                    () -> Horario.validarInicio(hoy, inicio, ahora));
            assertEquals("INICIO_INVALIDO", error.getCodigo());
        }
    }

    @Test
    @DisplayName("RF-02/PT-DIS-01/PT-DIS-02: el mínimo hoy avanza después de la hora exacta")
    void calculaPrimerInicioValidoSinRedondear() {
        assertEquals(10, Horario.horaMinimaHoy(LocalDateTime.of(2026, 12, 14, 10, 0, 0)));
        assertEquals(11, Horario.horaMinimaHoy(LocalDateTime.of(2026, 12, 14, 10, 0, 1)));
    }

    @Test
    @DisplayName("RF-02/PT-DIS-03: después de 17:00:01 no hay mínimo válido")
    void devuelveValorFueraDelDiaDespuesDelUltimoInicio() {
        assertEquals(18, Horario.horaMinimaHoy(LocalDateTime.of(2026, 12, 14, 17, 0, 1)));
    }

    @Test
    @DisplayName("RF-03/PT-RES-02: acepta el último inicio 17:00")
    void aceptaUltimoInicio() {
        LocalDate futuro = LocalDate.of(2026, 12, 15);
        LocalDateTime ahora = LocalDateTime.of(2026, 12, 14, 17, 0, 1);

        assertEquals(17, Horario.validarInicio(futuro, "17:00", ahora));
    }
}
