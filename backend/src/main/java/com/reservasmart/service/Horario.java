package com.reservasmart.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.springframework.http.HttpStatus;

final class Horario {

    static final int PRIMER_INICIO = 8;
    static final int ULTIMO_INICIO = 17;

    private Horario() {
    }

    // El valor 24 excluye el resto del día sin volver a las 00:00 de hoy.
    static int horaMinimaHoy(LocalDateTime ahora) {
        boolean enPunto = ahora.equals(ahora.truncatedTo(ChronoUnit.HOURS));
        return enPunto ? ahora.getHour() : ahora.getHour() + 1;
    }

    static int validarInicio(LocalDate fecha, String inicio, LocalDateTime ahora) {
        if (inicio == null || !inicio.matches("[0-9]{2}:00")) {
            throw inicioInvalido();
        }
        int hora = Integer.parseInt(inicio.substring(0, 2));
        if (hora < PRIMER_INICIO || hora > ULTIMO_INICIO) {
            throw inicioInvalido();
        }
        if (fecha.atTime(hora, 0).isBefore(ahora)) {
            throw new NegocioException(HttpStatus.BAD_REQUEST, "FRANJA_PASADA",
                    "El inicio de la franja ya pasó.");
        }
        return hora;
    }

    private static NegocioException inicioInvalido() {
        return new NegocioException(HttpStatus.BAD_REQUEST, "INICIO_INVALIDO",
                "Indique una hora en punto entre las 08:00 y las 17:00 en formato HH:mm.");
    }
}
