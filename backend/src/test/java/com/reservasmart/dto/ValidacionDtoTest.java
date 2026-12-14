package com.reservasmart.dto;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ValidacionDtoTest {

    ValidatorFactory fabrica;
    Validator validador;

    @BeforeEach
    void configurar() {
        fabrica = Validation.buildDefaultValidatorFactory();
        validador = fabrica.getValidator();
    }

    @AfterEach
    void cerrar() {
        fabrica.close();
    }

    @Test
    @DisplayName("RF-01/PT-SAL-03/PT-SAL-04: rechaza nombre vacío y capacidad inválida")
    void rechazaNombreYCapacidadInvalidos() {
        Set<ConstraintViolation<CrearSala>> nombre = validador.validate(
                new CrearSala("   ", 4));
        Set<ConstraintViolation<CrearSala>> capacidadCero = validador.validate(
                new CrearSala("Sala", 0));
        Set<ConstraintViolation<CrearSala>> capacidadNegativa = validador.validate(
                new CrearSala("Sala", -1));
        Set<ConstraintViolation<CrearSala>> nulos = validador.validate(
                new CrearSala(null, null));

        assertFalse(nombre.isEmpty());
        assertFalse(capacidadCero.isEmpty());
        assertFalse(capacidadNegativa.isEmpty());
        assertFalse(nulos.isEmpty());
    }

    @Test
    @DisplayName("RF-01/PT-SAL-02/PT-SAL-05: acepta capacidad mínima y máxima")
    void aceptaCapacidadesLimite() {
        assertTrue(validador.validate(new CrearSala("Sala Mínima", 1)).isEmpty());
        assertTrue(validador.validate(
                new CrearSala("Sala Máxima", Integer.MAX_VALUE)).isEmpty());
    }

    @Test
    @DisplayName("RF-01/PT-SAL-06: rechaza edición sin cambios")
    void rechazaEdicionSinCambios() {
        Set<ConstraintViolation<EditarSala>> vacia = validador.validate(
                new EditarSala(null, null));
        Set<ConstraintViolation<EditarSala>> nombresVacios = validador.validate(
                new EditarSala(" ", null));

        assertFalse(vacia.isEmpty());
        assertFalse(nombresVacios.isEmpty());
    }

    @Test
    @DisplayName("RF-03/PT-RES-05: rechaza reserva con datos obligatorios nulos")
    void rechazaReservaConDatosNulos() {
        Set<ConstraintViolation<CrearReserva>> errores = validador.validate(
                new CrearReserva(null, null, null));

        assertFalse(errores.isEmpty());
    }

    @Test
    @DisplayName("RF-03/PT-RES-01/PT-RES-02: acepta reserva válida")
    void aceptaReservaValida() {
        Set<ConstraintViolation<CrearReserva>> errores = validador.validate(
                new CrearReserva(1L, LocalDate.of(2026, 12, 15), "17:00"));

        assertTrue(errores.isEmpty());
    }
}
