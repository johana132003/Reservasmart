package com.reservasmart.dto;

import com.reservasmart.entity.Sala;

public record SalaDto(Long id, String nombre, int capacidad, boolean activa) {
    public static SalaDto desde(Sala sala) {
        return new SalaDto(sala.getId(), sala.getNombre(), sala.getCapacidad(), sala.isActiva());
    }
}
