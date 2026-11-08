package cl.duoc.mscarrito.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

// 1. Estructura estándar del error para el Frontend (con soporte para lista de errores por campo)
record ApiError(
        int status,
        String error,
        String message,
        String path,
        LocalDateTime timestamp,
        Map<String, String> errors
) {
    // Constructor sobrecargado para errores que no requieren mapa de campos detallados
    public ApiError(int status, String error, String message, String path, LocalDateTime timestamp) {
        this(status, error, message, path, timestamp, null);
    }
}

// 2. El manejador global
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // Manejo de errores 404 (Ej: No se encontró el carrito o el producto)
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiError> handleNotFoundExceptions(IllegalArgumentException ex, WebRequest request) {
        String path = request.getDescription(false).replace("uri=", "");
        log.warn("Recurso no encontrado (404) en [{}]: {}", path, ex.getMessage());

        ApiError apiError = new ApiError(
                HttpStatus.NOT_FOUND.value(),
                HttpStatus.NOT_FOUND.getReasonPhrase(),
                ex.getMessage(),
                path,
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiError, HttpStatus.NOT_FOUND);
    }

    // Manejo de errores 400 - Validación de campos (@Valid)
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiError> handleValidationExceptions(MethodArgumentNotValidException ex, WebRequest request) {
        String path = request.getDescription(false).replace("uri=", "");

        // Mapeamos cada campo inválido con su mensaje de error
        Map<String, String> erroresCampos = new HashMap<>();
        for (FieldError fieldError : ex.getBindingResult().getFieldErrors()) {
            erroresCampos.put(fieldError.getField(), fieldError.getDefaultMessage());
        }

        log.warn("Error de validación de datos (400) en [{}]: {}", path, erroresCampos);

        ApiError apiError = new ApiError(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Error en la validación de los datos enviados.",
                path,
                LocalDateTime.now(),
                erroresCampos
        );
        return new ResponseEntity<>(apiError, HttpStatus.BAD_REQUEST);
    }

    // Manejo de errores genéricos 500 (Cualquier fallo no esperado en el servidor)
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiError> handleGlobalExceptions(Exception ex, WebRequest request) {
        String path = request.getDescription(false).replace("uri=", "");

        // El último parámetro 'ex' imprime la traza completa (Stack Trace) en el log de errores
        log.error("Excepción no controlada (500) en [{}]: ", path, ex);

        ApiError apiError = new ApiError(
                HttpStatus.INTERNAL_SERVER_ERROR.value(),
                HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase(),
                "Ha ocurrido un error interno en el servidor.",
                path,
                LocalDateTime.now()
        );
        return new ResponseEntity<>(apiError, HttpStatus.INTERNAL_SERVER_ERROR);
    }
}