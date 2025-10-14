package ps.utn.frc.tup.ManitasApp.controllers.Auth;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.Jwt.JwtService;
import ps.utn.frc.tup.ManitasApp.dtos.ChangePasswordRequest;
import ps.utn.frc.tup.ManitasApp.dtos.UserDTO;
import ps.utn.frc.tup.ManitasApp.models.Role;
import ps.utn.frc.tup.ManitasApp.models.User;
import ps.utn.frc.tup.ManitasApp.services.Email.EmailService;
import ps.utn.frc.tup.ManitasApp.services.User.UserService;
import ps.utn.frc.tup.ManitasApp.dtos.EmailVerificationRequest;
import ps.utn.frc.tup.ManitasApp.dtos.ResendVerificationRequest;
import ps.utn.frc.tup.ManitasApp.dtos.VerificationResponse;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final EmailService emailService;

    @PostMapping(value = "login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request)
    {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping(value = "register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request)
    {
        Map<String, Object> response = new HashMap<>();
        try {
            // Verificar si el usuario ya existe
            UserDTO existingUser = userService.findByEmail(request.getEmail());
            
            if (existingUser != null) {
                if (existingUser.isVerified()) {
                    response.put("status", "error");
                    response.put("message", "Mail ya registrado.");
                    return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
                } else {
                    // Usuario existe pero no verificado, generar nuevo token y reenviar
                    String newToken = userService.generateNewVerificationToken(request.getEmail());
                    if (newToken != null) {
                        emailService.sendVerificationEmail(request.getEmail(), newToken);
                        response.put("status", "pending");
                        response.put("message", "Email de verificación reenviado.");
                        return ResponseEntity.ok(response);
                    }
                    response.put("status", "error");
                    response.put("message", "Error al generar token de verificación.");
                    return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
                }
            }
            
            // Usuario nuevo, registrar
            authService.register(request);
            response.put("status", "success");
            response.put("message", "Registro exitoso. Por favor, verifica tu email.");
            return ResponseEntity.status(HttpStatus.CREATED).body(response);
            
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error durante el registro: " + e.getMessage());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody ChangePasswordRequest request) {

        String username = request.getUsername(); // del JWT
        userService.changePassword(request);
        return ResponseEntity.ok("Contraseña actualizada correctamente");
    }

    /**
     * Endpoint para verificar el email del usuario
     */
    @PostMapping("verify-email")
    public ResponseEntity<VerificationResponse> verifyEmail(@RequestBody EmailVerificationRequest request) {
        try {
            boolean verified = userService.verifyUserEmail(request.getToken());
            
            if (verified) {
                return ResponseEntity.ok(VerificationResponse.builder()
                        .success(true)
                        .message("Email verificado exitosamente. Ya puedes iniciar sesión.")
                        .redirectUrl("/login")
                        .build());
            } else {
                return ResponseEntity.badRequest().body(VerificationResponse.builder()
                        .success(false)
                        .message("Token inválido o expirado.")
                        .build());
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(VerificationResponse.builder()
                            .success(false)
                            .message("Error durante la verificación: " + e.getMessage())
                            .build());
        }
    }

    /**
     * Endpoint para reenviar email de verificación
     */
    @PostMapping("resend-verification")
    public ResponseEntity<String> resendVerification(@RequestBody ResendVerificationRequest request) {
        try {
            String newToken = userService.generateNewVerificationToken(request.getEmail());
            
            if (newToken != null) {
                emailService.sendVerificationEmail(request.getEmail(), newToken);
                return ResponseEntity.ok("Email de verificación enviado.");
            } else {
                return ResponseEntity.badRequest().body("Usuario no encontrado o ya verificado.");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Error al reenviar verificación: " + e.getMessage());
        }
    }

    /**
     * Endpoint GET para verificación via URL (compatible con links de email)
     */
    @GetMapping("verify")
    public ResponseEntity<String> verifyEmailViaUrl(@RequestParam("token") String token) {
        try {
            boolean verified = userService.verifyUserEmail(token);
            
            if (verified) {
                return ResponseEntity.ok("<html><body><h2>¡Email verificado exitosamente!</h2><p>Ya puedes <a href='/login'>iniciar sesión</a>.</p></body></html>");
            } else {
                return ResponseEntity.badRequest().body("<html><body><h2>Error</h2><p>Token inválido o expirado.</p></body></html>");
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("<html><body><h2>Error</h2><p>Error durante la verificación.</p></body></html>");
        }
    }

}
