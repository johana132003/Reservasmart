package com.reservasmart.controller;

import com.reservasmart.dto.CrearSala;
import com.reservasmart.dto.DisponibilidadDto;
import com.reservasmart.dto.EditarSala;
import com.reservasmart.dto.SalaDto;
import com.reservasmart.service.ReservaService;
import com.reservasmart.service.SalaService;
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

@Tag(name = "Salas")
@RestController
@RequestMapping("/api/salas")
public class SalaController {

    private final SalaService salas;
    private final ReservaService reservas;

    public SalaController(SalaService salas, ReservaService reservas) {
        this.salas = salas;
        this.reservas = reservas;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SalaDto crear(@Valid @RequestBody CrearSala datos) {
        return salas.crear(datos);
    }

    @GetMapping
    public List<SalaDto> listar() {
        return salas.listar();
    }

    @GetMapping("/{id}")
    public SalaDto obtener(@PathVariable @Positive(message = "El ID de sala debe ser positivo.") Long id) {
        return salas.obtener(id);
    }

    @PatchMapping("/{id}")
    public SalaDto editar(@PathVariable @Positive(message = "El ID de sala debe ser positivo.") Long id,
                          @Valid @RequestBody EditarSala datos) {
        return salas.editar(id, datos);
    }

    @PatchMapping("/{id}/desactivar")
    public SalaDto desactivar(@PathVariable @Positive(message = "El ID de sala debe ser positivo.") Long id) {
        return salas.desactivar(id);
    }

    @GetMapping("/{id}/disponibilidad")
    public DisponibilidadDto disponibilidad(
            @PathVariable @Positive(message = "El ID de sala debe ser positivo.") Long id,
            @RequestParam @DateTimeFormat(pattern = "uuuu-MM-dd") LocalDate fecha,
            @RequestParam(required = false) String inicio) {
        return reservas.disponibilidad(id, fecha, inicio);
    }
}
