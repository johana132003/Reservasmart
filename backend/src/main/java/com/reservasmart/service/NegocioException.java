package com.reservasmart.service;

import org.springframework.http.HttpStatus;

public class NegocioException extends RuntimeException {

    private final HttpStatus estado;
    private final String codigo;

    public NegocioException(HttpStatus estado, String codigo, String mensaje) {
        super(mensaje);
        this.estado = estado;
        this.codigo = codigo;
    }

    public static NegocioException franjaOcupada() {
        return new NegocioException(HttpStatus.CONFLICT, "FRANJA_OCUPADA",
                "La sala ya tiene una reserva confirmada en esa franja.");
    }

    public HttpStatus getEstado() {
        return estado;
    }

    public String getCodigo() {
        return codigo;
    }
}
