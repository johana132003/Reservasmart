package com.reservasmart.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.time.LocalDate;

public record CrearReserva(
        @NotNull(message = "La sala es obligatoria.")
        @Positive(message = "El ID de sala debe ser positivo.") Long salaId,
        @NotNull(message = "La fecha es obligatoria.") LocalDate fecha,
        @NotBlank(message = "La hora de inicio es obligatoria.") String inicio
) {
    // LocalDate también admite arreglos en Jackson. El contrato exige texto ISO.
    @JsonCreator
    static CrearReserva leer(@JsonProperty("salaId") Long salaId,
                             @JsonProperty("fecha") String fecha,
                             @JsonProperty("inicio") String inicio) {
        return new CrearReserva(salaId, fecha == null ? null : LocalDate.parse(fecha), inicio);
    }
}
