package ps.utn.frc.tup.ManitasApp.services.Token;

import org.springframework.stereotype.Service;
import java.security.SecureRandom;
import java.util.UUID;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Base64;

@Service
public class TokenService {

    private static final int TOKEN_VALIDITY_HOURS = 24;
    private static final SecureRandom secureRandom = new SecureRandom();

    /**
     * Genera un token de verificación seguro
     * @return token único para verificación
     */
    public String generateVerificationToken() {
        return UUID.randomUUID().toString();
    }

    /**
     * Genera un token de reset de contraseña más seguro
     * @return token seguro para reset de contraseña
     */
    public String generateSecureResetToken() {
        byte[] randomBytes = new byte[32];
        secureRandom.nextBytes(randomBytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(randomBytes);
    }

    /**
     * Verifica si un token es válido (no nulo y no vacío)
     * @param token el token a verificar
     * @return true si el token es válido
     */
    public boolean isValidToken(String token) {
        return token != null && !token.trim().isEmpty();
    }

    /**
     * Obtiene la fecha de expiración para un token
     * @return fecha de expiración
     */
    public LocalDateTime getTokenExpirationDate() {
        return LocalDateTime.now().plus(TOKEN_VALIDITY_HOURS, ChronoUnit.HOURS);
    }

    /**
     * Verifica si un token ha expirado basándose en una fecha de creación
     * @param tokenCreationDate fecha cuando se creó el token
     * @return true si el token ha expirado
     */
    public boolean isTokenExpired(LocalDateTime tokenCreationDate) {
        if (tokenCreationDate == null) {
            return true;
        }
        return LocalDateTime.now().isAfter(tokenCreationDate.plus(TOKEN_VALIDITY_HOURS, ChronoUnit.HOURS));
    }
}
