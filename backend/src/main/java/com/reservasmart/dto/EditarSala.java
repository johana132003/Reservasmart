package com.reservasmart.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record EditarSala(
        @Pattern(regexp = CrearSala.NOMBRE_CON_TEXTO, message = "El nombre no puede estar vacío.") String nombre,
        @Positive(message = "La capacidad debe ser positiva.") Integer capacidad
) {
    // PATCH permite omitir un campo, pero no asignarle null.
    static class Cambios {
        @JsonSetter(nulls = Nulls.FAIL)
        public String nombre;
        @JsonSetter(nulls = Nulls.FAIL)
        public Integer capacidad;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    static EditarSala leer(Cambios cambios) {
        return new EditarSala(cambios.nombre, cambios.capacidad);
    }

    @JsonIgnore
    @AssertTrue(message = "Indique el nombre o la capacidad que desea editar.")
    public boolean isConCambios() {
        return nombre != null || capacidad != null;
    }
}
