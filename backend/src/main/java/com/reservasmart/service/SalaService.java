package com.reservasmart.service;

import com.reservasmart.dto.CrearSala;
import com.reservasmart.dto.EditarSala;
import com.reservasmart.dto.SalaDto;
import com.reservasmart.entity.Sala;
import com.reservasmart.repository.ReservaRepository;
import com.reservasmart.repository.SalaRepository;
import java.time.Clock;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SalaService {

    private final SalaRepository salas;
    private final ReservaRepository reservas;
    private final Clock reloj;

    public SalaService(SalaRepository salas, ReservaRepository reservas, Clock reloj) {
        this.salas = salas;
        this.reservas = reservas;
        this.reloj = reloj;
    }

    @Transactional
    public SalaDto crear(CrearSala datos) {
        Sala sala = new Sala(datos.nombre(), datos.capacidad());
        return SalaDto.desde(salas.save(sala));
    }

    @Transactional(readOnly = true)
    public List<SalaDto> listar() {
        return salas.findAll(Sort.by("id")).stream().map(SalaDto::desde).toList();
    }

    @Transactional(readOnly = true)
    public SalaDto obtener(Long id) {
        return SalaDto.desde(buscar(id));
    }

    @Transactional
    public SalaDto editar(Long id, EditarSala datos) {
        Sala sala = bloquear(id);
        sala.editar(datos.nombre(), datos.capacidad());
        return SalaDto.desde(sala);
    }

    @Transactional
    public SalaDto desactivar(Long id) {
        Sala sala = bloquear(id);
        LocalDateTime ahora = LocalDateTime.now(reloj);
        if (reservas.hayConfirmadasDesde(id, ahora.toLocalDate(), Horario.horaMinimaHoy(ahora))) {
            throw new NegocioException(HttpStatus.CONFLICT, "SALA_CON_RESERVAS",
                    "La sala tiene reservas confirmadas pendientes y no se puede desactivar.");
        }
        sala.desactivar();
        return SalaDto.desde(sala);
    }

    Sala buscar(Long id) {
        return salas.findById(id).orElseThrow(SalaService::salaNoEncontrada);
    }

    Sala bloquear(Long id) {
        return salas.buscarParaActualizar(id).orElseThrow(SalaService::salaNoEncontrada);
    }

    private static NegocioException salaNoEncontrada() {
        return new NegocioException(HttpStatus.NOT_FOUND, "SALA_NO_ENCONTRADA",
                "La sala solicitada no existe.");
    }
}
