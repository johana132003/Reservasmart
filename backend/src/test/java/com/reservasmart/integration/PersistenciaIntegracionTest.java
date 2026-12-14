package com.reservasmart.integration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.reservasmart.ReservaSmartApplication;
import com.reservasmart.entity.Reserva;
import com.reservasmart.entity.Sala;
import com.reservasmart.repository.ReservaRepository;
import com.reservasmart.repository.SalaRepository;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

class PersistenciaIntegracionTest {

    @Test
    @DisplayName("IT-PER-01/RF-08: conserva datos al reiniciar H2 temporal")
    void reiniciaSobreBaseTemporalReal() throws Exception {
        Path temporal = Files.createTempDirectory("reservasmart-it-");
        Path base = temporal.resolve("reservasmart");
        String url = "jdbc:h2:file:" + base.toAbsolutePath().toString().replace("\\", "/");

        ConfigurableApplicationContext primero = SpringApplication.run(
                ReservaSmartApplication.class,
                "--spring.main.web-application-type=none",
                "--spring.datasource.url=" + url,
                "--spring.flyway.enabled=true",
                "--spring.jpa.hibernate.ddl-auto=validate");

        SalaRepository salasUno = primero.getBean(SalaRepository.class);
        ReservaRepository reservasUno = primero.getBean(ReservaRepository.class);
        reservasUno.deleteAll();
        salasUno.deleteAll();
        Sala sala = salasUno.save(new Sala("Sala Persistente", 7));
        reservasUno.save(new Reserva(sala, LocalDate.of(2026, 12, 20), 17));
        primero.close();

        ConfigurableApplicationContext segundo = SpringApplication.run(
                ReservaSmartApplication.class,
                "--spring.main.web-application-type=none",
                "--spring.datasource.url=" + url,
                "--spring.flyway.enabled=true",
                "--spring.jpa.hibernate.ddl-auto=validate");

        SalaRepository salasDos = segundo.getBean(SalaRepository.class);
        ReservaRepository reservasDos = segundo.getBean(ReservaRepository.class);
        assertEquals(1, salasDos.count());
        assertEquals(1, reservasDos.count());
        Sala persistida = salasDos.findAll().getFirst();
        Reserva reserva = reservasDos.findAll().getFirst();
        assertEquals("Sala Persistente", persistida.getNombre());
        assertEquals(7, persistida.getCapacidad());
        assertEquals(17, reserva.getHoraInicio());
        segundo.close();
        Path archivoH2 = base.resolveSibling(base.getFileName() + ".mv.db");
        assertTrue(Files.exists(archivoH2),
                "Debe existir el archivo temporal H2 después de reiniciar");
    }
}
