package com.reservasmart.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.Map;

public record ErrorDto(String codigo, String mensaje,
                       @JsonInclude(JsonInclude.Include.NON_EMPTY) Map<String, String> campos) {
    public ErrorDto(String codigo, String mensaje) {
        this(codigo, mensaje, Map.of());
    }
}
