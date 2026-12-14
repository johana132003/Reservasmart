package com.reservasmart.controller;

import com.reservasmart.dto.CrearReserva;
import com.reservasmart.dto.ReservaDto;
import com.reservasmart.entity.EstadoReserva;
import com.reservasmart.service.ReservaService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@Tag(name = "Reservas")
@RestController
@RequestMapping("/api/reservas")
public class ReservaController {

    private final ReservaService reservas;

    public ReservaController(ReservaService reservas) {
        this.reservas = reservas;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaDto registrar(@Valid @RequestBody CrearReserva datos) {
        return reservas.registrar(datos);
    }

    @GetMapping
    public List<ReservaDto> listar(
            @RequestParam(required = false) @Positive(message = "El ID de sala debe ser positivo.") Long salaId,
            @RequestParam(required = false) @DateTimeFormat(pattern = "uuuu-MM-dd") LocalDate fecha,
            @RequestParam(required = false) EstadoReserva estado) {
        return reservas.listar(salaId, fecha, estado);
    }

    @GetMapping("/{id}")
    public ReservaDto obtener(@PathVariable @Positive(message = "El ID de reserva debe ser positivo.") Long id) {
        return reservas.obtener(id);
    }

    @PatchMapping("/{id}/cancelar")
    public ReservaDto cancelar(@PathVariable @Positive(message = "El ID de reserva debe ser positivo.") Long id) {
        return reservas.cancelar(id);
    }
}
