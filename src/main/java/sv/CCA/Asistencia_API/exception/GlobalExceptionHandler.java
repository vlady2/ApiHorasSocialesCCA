package sv.CCA.Asistencia_API.exception;

import java.time.LocalDateTime;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Errores de validación de los DTO
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidaciones(
            MethodArgumentNotValidException ex) {

        String mensaje = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("Los datos enviados no son válidos.");

        return crearRespuesta(HttpStatus.BAD_REQUEST, mensaje);
    }

    // Datos incorrectos o reglas de negocio incumplidas
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ErrorResponse> manejarArgumentos(
            IllegalArgumentException ex) {

        return crearRespuesta(HttpStatus.BAD_REQUEST, ex.getMessage());
    }

    // Restricciones de integridad de la base de datos
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponse> manejarIntegridad(
            DataIntegrityViolationException ex) {

        return crearRespuesta(
                HttpStatus.CONFLICT,
                "No se pudo completar la operación porque existe un conflicto con los datos registrados."
        );
    }

    // JSON incorrecto o con estructura inválida
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> manejarJson(
            HttpMessageNotReadableException ex) {

        return crearRespuesta(
                HttpStatus.BAD_REQUEST,
                "El formato de los datos enviados no es válido."
        );
    }

    // Cualquier error inesperado
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarErrorGeneral(
            Exception ex) {

        return crearRespuesta(
                HttpStatus.INTERNAL_SERVER_ERROR,
                "Ocurrió un error interno en el servidor."
        );
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ErrorResponse> manejarEstadoHttp(
            ResponseStatusException ex) {

        HttpStatus estado = HttpStatus.valueOf(
                ex.getStatusCode().value()
        );

        return crearRespuesta(
                estado,
                ex.getReason() != null
                        ? ex.getReason()
                        : "La operación no pudo completarse."
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
        public ResponseEntity<ErrorResponse> manejarAccesoDenegado(
                AccessDeniedException ex) {

        return crearRespuesta(
                HttpStatus.FORBIDDEN,
                ex.getMessage()
        );
        }
    // Método para construir las respuestas
    private ResponseEntity<ErrorResponse> crearRespuesta(
            HttpStatus estado, String mensaje) {

        ErrorResponse respuesta = new ErrorResponse(
                estado.value(),
                estado.getReasonPhrase(),
                mensaje,
                LocalDateTime.now()
        );

        return ResponseEntity.status(estado).body(respuesta);
    }

    // Estructura de la respuesta de error
    public record ErrorResponse(
            int estado,
            String error,
            String mensaje,
            LocalDateTime fecha
    ) {
    }
}
