package com.reservasmart.dto;

import java.time.LocalDate;
import java.util.List;

public record DisponibilidadDto(Long salaId, LocalDate fecha, boolean activa, List<FranjaDto> franjas) {
}
