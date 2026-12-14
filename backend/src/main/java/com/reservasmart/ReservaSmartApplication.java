package com.reservasmart;

import java.time.Clock;
import java.time.ZoneId;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.jackson.autoconfigure.JsonMapperBuilderCustomizer;
import org.springframework.context.annotation.Bean;
import tools.jackson.databind.cfg.CoercionAction;
import tools.jackson.databind.cfg.CoercionInputShape;
import tools.jackson.databind.type.LogicalType;

@OpenAPIDefinition(info = @Info(title = "ReservaSmart", version = "1.0.0", description = """
        Reservas de una hora en America/Bogota, con inicios de 08:00 a 17:00.
        Las fechas se expresan como AAAA-MM-DD y las horas como HH:mm.
        Los errores incluyen codigo, mensaje y, si corresponde, campos.
        HTTP 400 indica datos inválidos, 404 un recurso inexistente, 409 un conflicto
        de disponibilidad o estado y 500 un fallo interno.
        """))
@SpringBootApplication
public class ReservaSmartApplication {

    public static void main(String[] args) {
        SpringApplication.run(ReservaSmartApplication.class, args);
    }

    @Bean
    Clock reloj() {
        return Clock.system(ZoneId.of("America/Bogota"));
    }

    @Bean
    JsonMapperBuilderCustomizer textosEstrictos() {
        return builder -> builder.withCoercionConfig(LogicalType.Textual, config -> config
                .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail));
    }
}
