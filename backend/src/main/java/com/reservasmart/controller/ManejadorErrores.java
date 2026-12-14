package com.reservasmart.controller;

import com.reservasmart.dto.ErrorDto;
import com.reservasmart.service.NegocioException;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import org.hibernate.exception.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class ManejadorErrores extends ResponseEntityExceptionHandler {

    private static final Logger LOG = LoggerFactory.getLogger(ManejadorErrores.class);

    @ExceptionHandler(NegocioException.class)
    ResponseEntity<ErrorDto> negocio(NegocioException error) {
        return ResponseEntity.status(error.getEstado())
                .body(new ErrorDto(error.getCodigo(), error.getMessage()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    ResponseEntity<ErrorDto> integridad(DataIntegrityViolationException error) {
        if (error.getCause() instanceof ConstraintViolationException causa
                && causa.getConstraintName() != null
                && causa.getConstraintName().toUpperCase(Locale.ROOT).contains("UK_RESERVA_FRANJA_CONFIRMADA")) {
            return negocio(NegocioException.franjaOcupada());
        }
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorDto("CONFLICTO_INTEGRIDAD", "Los datos entran en conflicto con un registro existente."));
    }

    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception error, Object body,
            HttpHeaders headers, HttpStatusCode estado, WebRequest request) {
        if (estado.is5xxServerError()) {
            return new ResponseEntity<>(errorInterno(error), headers, estado);
        }
        ErrorDto detalle = switch (error) {
            case MethodArgumentNotValidException e -> {
                Map<String, String> campos = new LinkedHashMap<>();
                e.getBindingResult().getFieldErrors().forEach(campo ->
                        campos.putIfAbsent(campo.getField(), campo.getDefaultMessage()));
                yield new ErrorDto("VALIDACION", "Revise los datos enviados.", campos);
            }
            case HandlerMethodValidationException e -> {
                Map<String, String> campos = new LinkedHashMap<>();
                for (var resultado : e.getParameterValidationResults()) {
                    for (var fallo : resultado.getResolvableErrors()) {
                        String nombre = fallo instanceof FieldError campo ? campo.getField()
                                : resultado.getMethodParameter().getParameterName();
                        campos.putIfAbsent(nombre, fallo.getDefaultMessage());
                    }
                }
                yield new ErrorDto("VALIDACION", "Revise los datos enviados.", campos);
            }
            case MissingServletRequestParameterException e ->
                    new ErrorDto("PARAMETRO_OBLIGATORIO", "Falta el parámetro " + e.getParameterName() + ".");
            case HttpMessageNotReadableException e ->
                    new ErrorDto("CUERPO_INVALIDO", "Revise los campos, tipos y formatos del cuerpo JSON.");
            default -> switch (estado.value()) {
                case 404 -> new ErrorDto("NO_ENCONTRADO", "El recurso solicitado no existe.");
                case 405 -> new ErrorDto("METODO_INVALIDO", "Método HTTP no permitido para este recurso.");
                case 415 -> new ErrorDto("FORMATO_INVALIDO", "Envíe el cuerpo en formato JSON.");
                default -> new ErrorDto("SOLICITUD_INVALIDA", "Revise los parámetros y el formato de la solicitud.");
            };
        };
        return new ResponseEntity<>(detalle, headers, estado);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<ErrorDto> inesperado(Exception error) {
        return ResponseEntity.internalServerError().body(errorInterno(error));
    }

    private ErrorDto errorInterno(Exception error) {
        LOG.error("Error inesperado al procesar la solicitud", error);
        return new ErrorDto("ERROR_INTERNO", "No fue posible procesar la solicitud.");
    }
}
