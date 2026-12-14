package com.reservasmart.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.reservasmart.ReservaSmartApplication;
import com.reservasmart.entity.EstadoReserva;
import com.reservasmart.entity.Reserva;
import com.reservasmart.entity.Sala;
import com.reservasmart.repository.ReservaRepository;
import com.reservasmart.repository.SalaRepository;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(classes = ReservaSmartApplication.class)
@ActiveProfiles("test")
@Import(RelojIntegracionConfig.class)
class ReservaIntegracionTest {

    @Autowired
    WebApplicationContext contexto;

    @Autowired
    ReservaRepository reservas;

    @Autowired
    SalaRepository salas;

    MockMvc mockMvc;
    Sala salaActiva;
    Sala salaInactiva;

    @BeforeEach
    void preparar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
        reservas.deleteAll();
        salas.deleteAll();
        salaActiva = salas.save(new Sala("Sala Activa", 6));
        salaInactiva = salas.save(new Sala("Sala Inactiva", 4));
        salaInactiva.desactivar();
        salas.save(salaInactiva);
    }

    @Test
    @DisplayName("IT-DIS-01/RF-02: consulta disponibilidad y marca una franja ocupada")
    void consultaDisponibilidadReal() throws Exception {
        reservas.save(new Reserva(salaActiva, LocalDate.of(2026, 12, 15), 10));

        mockMvc.perform(get("/api/salas/{id}/disponibilidad", salaActiva.getId())
                        .param("fecha", "2026-12-15"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.salaId").value(salaActiva.getId()))
                .andExpect(jsonPath("$.activa").value(true))
                .andExpect(jsonPath("$.franjas").isArray())
                .andExpect(jsonPath("$.franjas.length()").value(10));
    }

    @Test
    @DisplayName("IT-RES-01/RF-03: registra una reserva confirmada")
    void registraReservaReal() throws Exception {
        String cuerpo = """
                {"salaId":%d,"fecha":"2026-12-15","inicio":"09:00"}
                """.formatted(salaActiva.getId());

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"))
                .andExpect(jsonPath("$.inicio").value("09:00"))
                .andExpect(jsonPath("$.fin").value("10:00"));

        assertEquals(1, reservas.count());
    }

    @Test
    @DisplayName("IT-RES-02/RF-04: rechaza una reserva duplicada")
    void rechazaReservaDuplicadaReal() throws Exception {
        reservas.save(new Reserva(salaActiva, LocalDate.of(2026, 12, 15), 10));
        String cuerpo = """
                {"salaId":%d,"fecha":"2026-12-15","inicio":"10:00"}
                """.formatted(salaActiva.getId());

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("FRANJA_OCUPADA"));

        assertEquals(1, reservas.findAll().size());
    }

    @Test
    @DisplayName("IT-RES-03/RF-03: rechaza una reserva en sala inactiva")
    void rechazaSalaInactivaReal() throws Exception {
        String cuerpo = """
                {"salaId":%d,"fecha":"2026-12-15","inicio":"10:00"}
                """.formatted(salaInactiva.getId());

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.codigo").value("SALA_INACTIVA"));

        assertEquals(0, reservas.count());
    }

    @Test
    @DisplayName("IT-CAN-01/RF-06: cancela y libera la franja")
    void cancelaYLiberarFranjaReal() throws Exception {
        MvcResult alta = mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"salaId":%d,"fecha":"2026-12-15","inicio":"11:00"}
                                """.formatted(salaActiva.getId())))
                .andExpect(status().isCreated())
                .andReturn();

        String contenido = alta.getResponse().getContentAsString();
        long id = extraerId(contenido);

        mockMvc.perform(patch("/api/reservas/{id}/cancelar", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));

        Reserva cancelada = reservas.findById(id).orElseThrow();
        assertEquals(EstadoReserva.CANCELADA, cancelada.getEstado());

        mockMvc.perform(get("/api/salas/{id}/disponibilidad", salaActiva.getId())
                        .param("fecha", "2026-12-15")
                        .param("inicio", "11:00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.franjas[0].disponible").value(true));

        mockMvc.perform(post("/api/reservas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"salaId":%d,"fecha":"2026-12-15","inicio":"11:00"}
                                """.formatted(salaActiva.getId())))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("IT-HIS-01/RF-05: filtra reservas por sala, fecha y estado")
    void filtraReservasReal() throws Exception {
        reservas.save(new Reserva(salaActiva, LocalDate.of(2026, 12, 15), 10));
        Reserva cancelada = new Reserva(salaActiva, LocalDate.of(2026, 12, 16), 12);
        cancelada.cancelar();
        reservas.save(cancelada);

        mockMvc.perform(get("/api/reservas")
                        .param("salaId", salaActiva.getId().toString())
                        .param("fecha", "2026-12-15")
                        .param("estado", "CONFIRMADA"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].inicio").value("10:00"));
    }

    @Test
    @DisplayName("IT-DAS-01/RF-07: mantiene indicadores y próximas coherentes")
    void verificaIndicadoresReal() throws Exception {
        Reserva confirmadaHoy = new Reserva(salaActiva, LocalDate.of(2026, 12, 14), 12);
        reservas.save(confirmadaHoy);
        Reserva canceladaHoy = new Reserva(salaActiva, LocalDate.of(2026, 12, 14), 13);
        canceladaHoy.cancelar();
        reservas.save(canceladaHoy);

        mockMvc.perform(get("/api/dashboard"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.salasActivas").value(1))
                .andExpect(jsonPath("$.confirmadasHoy").value(1))
                .andExpect(jsonPath("$.canceladasHoy").value(1))
                .andExpect(jsonPath("$.proximas").isArray())
                .andExpect(jsonPath("$.proximas.length()").value(1));
    }

    @Test
    @DisplayName("IT-CON-01/RF-04: solicitudes independientes permiten una sola confirmación")
    void rechazaDobleAltaConcurrenteReal() throws Exception {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch inicio = new CountDownLatch(1);
        Callable<Integer> solicitar = () -> {
            inicio.await();
            try {
                return mockMvc.perform(post("/api/reservas")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content("""
                                        {"salaId":%d,"fecha":"2026-12-15","inicio":"14:00"}
                                        """.formatted(salaActiva.getId())))
                        .andReturn()
                        .getResponse()
                        .getStatus();
            } catch (Exception error) {
                throw new RuntimeException(error);
            }
        };

        Future<Integer> uno = executor.submit(solicitar);
        Future<Integer> dos = executor.submit(solicitar);
        inicio.countDown();

        int estadoUno = uno.get();
        int estadoDos = dos.get();
        executor.shutdown();

        List<Integer> estados = List.of(estadoUno, estadoDos);
        assertTrue(estados.contains(201));
        assertTrue(estados.contains(409));
        assertEquals(1, reservas.findAll().stream()
                .filter(reserva -> reserva.getEstado() == EstadoReserva.CONFIRMADA)
                .count());
    }

    private long extraerId(String json) {
        return Long.parseLong(json.replaceAll("(?s).*\\\"id\\\"\\s*:\\s*(\\d+).*", "$1"));
    }
}
