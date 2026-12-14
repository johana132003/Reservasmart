package com.reservasmart.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record CrearSala(
        @NotNull(message = "El nombre es obligatorio.")
        @Pattern(regexp = CrearSala.NOMBRE_CON_TEXTO, message = "El nombre no puede estar vacío.") String nombre,
        @NotNull(message = "La capacidad es obligatoria.")
        @Positive(message = "La capacidad debe ser positiva.") Integer capacidad
) {
    static final String NOMBRE_CON_TEXTO = "(?sU).*\\S.*";
}
