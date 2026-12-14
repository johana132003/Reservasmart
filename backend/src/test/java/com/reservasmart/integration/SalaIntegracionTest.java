package com.reservasmart.integration;

import static org.hamcrest.Matchers.hasSize;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.reservasmart.ReservaSmartApplication;
import com.reservasmart.repository.ReservaRepository;
import com.reservasmart.repository.SalaRepository;
import com.reservasmart.entity.Sala;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(classes = ReservaSmartApplication.class)
@ActiveProfiles("test")
@Import(RelojIntegracionConfig.class)
class SalaIntegracionTest {

    @Autowired
    WebApplicationContext contexto;

    @Autowired
    ReservaRepository reservas;

    @Autowired
    SalaRepository salas;

    MockMvc mockMvc;

    @BeforeEach
    void preparar() {
        mockMvc = MockMvcBuilders.webAppContextSetup(contexto).build();
        reservas.deleteAll();
        salas.deleteAll();
    }

    @Test
    @DisplayName("IT-SAL-01/RF-01: crea y consulta una sala real")
    void creaYConsultaSalaReal() throws Exception {
        // Arrange
        String cuerpo = "{\"nombre\":\"Sala Integración\",\"capacidad\":6}";

        // Act
        mockMvc.perform(post("/api/salas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .characterEncoding(StandardCharsets.UTF_8)
                        .content(cuerpo))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Sala Integración"))
                .andExpect(jsonPath("$.capacidad").value(6))
                .andExpect(jsonPath("$.activa").value(true));

        // Assert
        Sala guardada = salas.findAll().getFirst();
        assertEquals("Sala Integración", guardada.getNombre());
        assertEquals(6, guardada.getCapacidad());
        mockMvc.perform(get("/api/salas/" + guardada.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Sala Integración"));
    }

    @Test
    @DisplayName("IT-SAL-02/RF-01: rechaza nombre vacío y capacidad cero")
    void rechazaDatosInvalidosDeSala() throws Exception {
        mockMvc.perform(post("/api/salas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"   \",\"capacidad\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("VALIDACION"))
                .andExpect(jsonPath("$.campos").exists());

        assertEquals(0, salas.count());
    }

    @Test
    @DisplayName("IT-SAL-03/RF-01: permite editar nombre y capacidad")
    void editaSalaReal() throws Exception {
        Sala sala = salas.save(new Sala("Sala Original", 2));

        mockMvc.perform(patch("/api/salas/" + sala.getId())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nombre\":\"Sala Editada\",\"capacidad\":10}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombre").value("Sala Editada"))
                .andExpect(jsonPath("$.capacidad").value(10))
                .andExpect(jsonPath("$.activa").value(true));

        Sala persistida = salas.findById(sala.getId()).orElseThrow();
        assertEquals("Sala Editada", persistida.getNombre());
        assertEquals(10, persistida.getCapacidad());
    }

    @Test
    @DisplayName("IT-SAL-04/RF-01: el modelo actual permite nombres duplicados")
    void verificaComportamientoActualDeNombresDuplicados() throws Exception {
        String cuerpo = "{\"nombre\":\"Sala Compartida\",\"capacidad\":4}";

        mockMvc.perform(post("/api/salas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/salas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cuerpo))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/salas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[*].nombre").value(org.hamcrest.Matchers.hasItem("Sala Compartida")));
    }
}
