package ps.utn.frc.tup.ManitasApp.controllers.Auth;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.dtos.Auth.request.*;
import ps.utn.frc.tup.ManitasApp.dtos.Auth.response.AuthResponse;
import ps.utn.frc.tup.ManitasApp.dtos.Auth.response.VerificationResponse;
import ps.utn.frc.tup.ManitasApp.dtos.User.response.UserDTO;
import ps.utn.frc.tup.ManitasApp.services.Auth.AuthService;
import ps.utn.frc.tup.ManitasApp.services.Email.EmailService;
import ps.utn.frc.tup.ManitasApp.services.User.UserService;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Scanner;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;
    private final EmailService emailService;

    /**
     * Método auxiliar para cargar templates HTML desde resources/templates
     */
    private String loadHtmlTemplate(String templateName) {
        try {
            ClassPathResource resource = new ClassPathResource("templates/" + templateName);
            try (Scanner scanner = new Scanner(resource.getInputStream(), StandardCharsets.UTF_8)) {
                return scanner.useDelimiter("\\Z").next();
            }
        } catch (IOException e) {
            return "<html><body><h2>Error</h2><p>Template not found.</p></body></html>";
        }
    }

    @PostMapping(value = "login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request)
    {
        AuthResponse response = authService.login(request);
        return ResponseEntity.ok(response);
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
                        emailService.sendVerificationEmail(request.getEmail(),existingUser.getUsername(), newToken);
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
                emailService.sendVerificationEmail(request.getEmail(),request.getEmail(), newToken);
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
                return ResponseEntity.ok(loadHtmlTemplate("verification_success.html"));
            } else {
                return ResponseEntity.badRequest().body(loadHtmlTemplate("verification_error.html"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(loadHtmlTemplate("internal_error.html"));
        }
    }

    /**
     * Endpoint para solicitar recuperación de contraseña
     */
    @PostMapping("forgot-password")
    public ResponseEntity<Map<String, Object>> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            // Generar token y enviar email (siempre devolver success por seguridad)
            boolean tokenGenerated = userService.generatePasswordResetToken(request.getEmail());
            
            if (tokenGenerated) {
                // Obtener usuario para enviar el email
                UserDTO user = userService.findByEmail(request.getEmail());
                if (user != null && user.getResetToken() != null) {
                    emailService.sendForgotPasswordEmail(request.getEmail(), user.getResetToken());
                }
            }
            
            // Siempre devolver éxito por razones de seguridad
            response.put("status", "success");
            response.put("message", "Si el email está registrado, recibirás un correo con instrucciones para restablecer tu contraseña.");
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error procesando solicitud.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Endpoint para resetear contraseña con token
     */
    @PostMapping("reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody ResetPasswordRequest request) {
        Map<String, Object> response = new HashMap<>();
        try {
            boolean resetSuccessful = userService.resetPassword(request.getToken(), request.getNewPassword());
            
            if (resetSuccessful) {
                response.put("status", "success");
                response.put("message", "Contraseña actualizada exitosamente. Ya puedes iniciar sesión.");
                return ResponseEntity.ok(response);
            } else {
                response.put("status", "error");
                response.put("message", "Token inválido o expirado.");
                return ResponseEntity.badRequest().body(response);
            }
        } catch (Exception e) {
            response.put("status", "error");
            response.put("message", "Error al resetear contraseña.");
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    /**
     * Endpoint GET para resetear contraseña vía URL (compatible con links de email)
     */
    @GetMapping("reset-password")
    public ResponseEntity<String> resetPasswordViaUrl(@RequestParam("token") String token) {
        try {
            // Validar que el token existe
            UserDTO user = userService.findByResetToken(token);
            
            if (user != null) {
                // Cargar template y reemplazar el token dinámicamente
                String htmlTemplate = loadHtmlTemplate("reset_password_form.html");
                String htmlWithToken = htmlTemplate.replace("{{token}}", token);
                return ResponseEntity.ok(htmlWithToken);
            } else {
                return ResponseEntity.badRequest().body(loadHtmlTemplate("reset_token_error.html"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(loadHtmlTemplate("internal_error.html"));
        }
    }

    /**
     * Endpoint para procesar formulario HTML de reset de contraseña
     */
    @PostMapping("reset-password-form")
    public ResponseEntity<String> resetPasswordForm(
            @RequestParam("token") String token,
            @RequestParam("newPassword") String newPassword) {
        try {
            boolean resetSuccessful = userService.resetPassword(token, newPassword);
            
            if (resetSuccessful) {
                return ResponseEntity.ok(loadHtmlTemplate("reset_success.html"));
            } else {
                return ResponseEntity.badRequest().body(loadHtmlTemplate("reset_password_error.html"));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(loadHtmlTemplate("internal_error.html"));
        }
    }

    @GetMapping("/check-email")
    public ResponseEntity<Map<String, Object>> checkEmail(@RequestParam String email) {
        Map<String, Object> response = new HashMap<>();
        boolean exists = userService.existsByEmail(email);

        if (exists) {
            response.put("exists", true);
            response.put("message", "El email ya está registrado.");
        } else {
            response.put("exists", false);
            response.put("message", "El email está disponible.");
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/check-username")
    public ResponseEntity<Map<String, Object>> checkUasername(@RequestParam String username) {
        Map<String, Object> response = new HashMap<>();
        boolean exists = userService.existsByUsername(username);

        if (exists) {
            response.put("exists", true);
            response.put("message", "El username ya está registrado.");
        } else {
            response.put("exists", false);
            response.put("message", "El username está disponible.");
        }

        return ResponseEntity.ok(response);
    }

    @GetMapping("/is-verified/{email}")
    public ResponseEntity<Boolean> isVerified(@PathVariable String email) {
        return ResponseEntity.ok(userService.isUserVerified(email));
    }
}
