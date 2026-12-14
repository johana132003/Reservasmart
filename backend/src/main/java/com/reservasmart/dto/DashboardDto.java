package com.reservasmart.dto;

import java.util.List;

public record DashboardDto(
        long salasActivas, long confirmadasHoy, long canceladasHoy, List<ReservaDto> proximas
) {
}
