package com.sunkan.common;

import java.util.LinkedHashMap;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduce errores a respuestas seguras: mensajes en español, sin SQL, rutas, trazas ni versiones.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(ApiExceptionHandler.class);

    // Errores propios del negocio: su mensaje ya es seguro para el usuario.
    @ExceptionHandler(RecursoNoEncontradoException.class)
    ProblemDetail noEncontrado(RecursoNoEncontradoException e) {
        return problema(HttpStatus.NOT_FOUND, e.getMessage());
    }

    @ExceptionHandler(ReglaNegocioException.class)
    ProblemDetail reglaNegocio(ReglaNegocioException e) {
        return problema(HttpStatus.BAD_REQUEST, e.getMessage());
    }

    @ExceptionHandler(PermisoDenegadoException.class)
    ProblemDetail permisoDenegado(PermisoDenegadoException e) {
        return problema(HttpStatus.FORBIDDEN, e.getMessage());
    }

    // Lo lanza PreAuthorize cuando el rol no tiene permiso.
    @ExceptionHandler(AccessDeniedException.class)
    ProblemDetail accesoDenegado(AccessDeniedException e) {
        return problema(HttpStatus.FORBIDDEN, "No tienes permiso para realizar esta acción");
    }

    @ExceptionHandler(BadCredentialsException.class)
    ProblemDetail credenciales(BadCredentialsException e) {
        return problema(HttpStatus.UNAUTHORIZED, "Credenciales inválidas");
    }

    // Falló la validación de @Valid: devuelve qué campo está mal y por qué.
    @ExceptionHandler(MethodArgumentNotValidException.class)
    ProblemDetail validacion(MethodArgumentNotValidException e) {
        ProblemDetail p = problema(HttpStatus.BAD_REQUEST, "Datos no válidos");
        Map<String, String> errores = new LinkedHashMap<>();
        e.getBindingResult().getFieldErrors().forEach(f -> errores.putIfAbsent(f.getField(), f.getDefaultMessage()));
        p.setProperty("errores", errores);
        return p;
    }

    // JSON mal formado o con valores que no se pueden convertir.
    @ExceptionHandler(HttpMessageNotReadableException.class)
    ProblemDetail cuerpoInvalido(HttpMessageNotReadableException e) {
        return problema(HttpStatus.BAD_REQUEST, "Solicitud no válida");
    }

    // La base rechazó el dato, por ejemplo un valor único repetido.
    @ExceptionHandler(DataIntegrityViolationException.class)
    ProblemDetail conflicto(DataIntegrityViolationException e) {
        log.warn("Violación de integridad de datos");
        return problema(HttpStatus.CONFLICT, "Conflicto con datos existentes");
    }

    // Cualquier otro error: se registra completo en el log y al usuario solo le llega un mensaje genérico.
    @ExceptionHandler(Exception.class)
    ProblemDetail interno(Exception e) {
        log.error("Error no controlado", e);
        return problema(HttpStatus.INTERNAL_SERVER_ERROR, "Error interno del servidor");
    }

    /** Arma la respuesta de error con el formato estándar ProblemDetail (status, title, detail). */
    private ProblemDetail problema(HttpStatus estado, String detalle) {
        return ProblemDetail.forStatusAndDetail(estado, detalle);
    }
}
