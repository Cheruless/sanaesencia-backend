package cl.sanaesencia.common.error;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Traduce excepciones de negocio a respuestas JSON con formato estándar.
 * Es compartido por los tres servicios (se escanea con cl.sanaesencia).
 */
@RestControllerAdvice
public class ManejadorGlobalErrores {

    @ExceptionHandler(ApiException.class)
    public ResponseEntity<ErrorResponse> manejarApi(ApiException ex) {
        return ResponseEntity.status(ex.getEstadoHttp())
                .body(new ErrorResponse(ex.getCodigo(), ex.getMessage(), null));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> manejarValidacion(MethodArgumentNotValidException ex) {
        String detalle = ex.getBindingResult().getFieldErrors().stream()
                .map(e -> e.getField() + ": " + e.getDefaultMessage())
                .findFirst()
                .orElse("Datos inválidos");
        return ResponseEntity.badRequest()
                .body(new ErrorResponse("DATOS_INVALIDOS", "Datos inválidos", detalle));
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ErrorResponse> manejarEstado(IllegalStateException ex) {
        return ResponseEntity.status(401)
                .body(new ErrorResponse("NO_AUTORIZADO", ex.getMessage(), null));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> manejarGeneral(Exception ex) {
        return ResponseEntity.internalServerError()
                .body(new ErrorResponse("ERROR_INTERNO", "Error inesperado", ex.getMessage()));
    }
}
