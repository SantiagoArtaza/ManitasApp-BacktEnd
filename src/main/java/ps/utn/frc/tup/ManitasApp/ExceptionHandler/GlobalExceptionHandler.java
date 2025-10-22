package ps.utn.frc.tup.ManitasApp.ExceptionHandler;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.time.LocalDateTime;
import java.util.Map;

@ControllerAdvice
public class GlobalExceptionHandler {
    /**
     * Maneja errores de argumentos inválidos (por ejemplo, datos mal formados).
     */
    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
                Map.of(
                        "timestamp", LocalDateTime.now(),
                        "status", 400,
                        "code", "BAD_REQUEST",
                        "message", ex.getMessage()
                )
        );
    }

    /**
     * Indisponibilidad de servicios externos (ej. Mercado Pago).
     */
    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalState(IllegalStateException ex) {
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(
                Map.of(
                        "timestamp", LocalDateTime.now(),
                        "status", 503,
                        "code", "SERVICE_UNAVAILABLE",
                        "message", ex.getMessage()
                )
        );
    }

    /**
     * Maneja errores genéricos de lógica de negocio o Runtime.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntime(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_GATEWAY).body(
                Map.of(
                        "timestamp", LocalDateTime.now(),
                        "status", 502,
                        "code", "RUNTIME_ERROR",
                        "message", ex.getMessage()
                )
        );
    }

    /**
     * Maneja credenciales incorrectas durante la autenticación.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<Map<String, Object>> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of(
                        "timestamp", LocalDateTime.now(),
                        "status", 401,
                        "code", "BAD_CREDENTIALS",
                        "message", "Credenciales inválidas. Verifique su usuario y contraseña."
                )
        );
    }

    /**
     * Maneja usuarios que existen pero aún no verificaron su correo electrónico.
     */
    @ExceptionHandler(DisabledException.class)
    public ResponseEntity<Map<String, Object>> handleDisabledUser(DisabledException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(
                Map.of(
                        "timestamp", LocalDateTime.now(),
                        "status", 401,
                        "code", "USER_NOT_VERIFIED",
                        "message", ex.getMessage()
                )
        );
    }

    /**
     * Maneja usuarios bloqueados o deshabilitados por el sistema o soporte.
     */
    @ExceptionHandler(LockedException.class)
    public ResponseEntity<Map<String, Object>> handleLockedUser(LockedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(
                Map.of(
                        "timestamp", LocalDateTime.now(),
                        "status", 403,
                        "code", "USER_DISABLED",
                        "message", ex.getMessage()
                )
        );
    }

    /**
     * Maneja cualquier otro error no previsto.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGeneric(Exception ex) {
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(
                Map.of(
                        "timestamp", LocalDateTime.now(),
                        "status", 500,
                        "code", "INTERNAL_ERROR",
                        "message", ex.getMessage()
                )
        );
    }
}
