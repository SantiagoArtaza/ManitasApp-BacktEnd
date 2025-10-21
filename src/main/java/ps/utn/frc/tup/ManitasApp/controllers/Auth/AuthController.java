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
import ps.utn.frc.tup.ManitasApp.dtos.ForgotPasswordRequest;
import ps.utn.frc.tup.ManitasApp.dtos.ResendVerificationRequest;
import ps.utn.frc.tup.ManitasApp.dtos.ResetPasswordRequest;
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
                return ResponseEntity.ok("""
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>ManitasApp - Verificación exitosa</title>
                    <style>
                        body {
                            font-family: 'Arial', sans-serif;
                            background-color: #f5f5f5; /* cream */
                            color: #2F2F2F; /* gray */
                            text-align: center;
                            padding: 40px;
                        }
                        .container {
                            background-color: #FCFCFC; /* white */
                            max-width: 600px;
                            margin: auto;
                            border-radius: 12px;
                            box-shadow: 0 0 10px rgba(0,0,0,0.1);
                            padding: 40px 30px;
                        }
                        h2 {
                            color: #000000; /* black */
                        }
                        p {
                            font-size: 16px;
                            line-height: 1.5;
                        }
                        .btn {
                            display: inline-block;
                            margin-top: 20px;
                            background-color: #F6F930; /* yellow */
                            color: #000000; /* black */
                            text-decoration: none;
                            padding: 12px 24px;
                            border-radius: 8px;
                            font-weight: bold;
                            transition: all 0.3s ease;
                        }
                        .btn:hover {
                            background-color: #e5e42d;
                        }
                        .logo {
                            width: 300px;
                            margin-bottom: 20px;
                        }
                        footer {
                            margin-top: 40px;
                            font-size: 14px;
                            color: #777;
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <img class="logo" src="https://i.postimg.cc/mh4pkBd5/logo-Manitas-App-Fondo-Transparente.png" alt="ManitasApp Logo">
                        <h2>¡Tu correo fue verificado exitosamente!</h2>
                        <p>Gracias por unirte a <strong>ManitasApp</strong> 🤝</p>
                        <p>Ahora puedes iniciar sesión y comenzar a conectar con profesionales y clientes.</p>
                        <a href="http://localhost:4200/login" class="btn">Ir al inicio de sesión</a>
                    </div>
                </body>
                </html>
            """);
            } else {
                return ResponseEntity.badRequest().body("""
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>ManitasApp - Error de verificación</title>
                    <style>
                        body {
                            font-family: 'Arial', sans-serif;
                            background-color: #f5f5f5;
                            color: #2F2F2F;
                            text-align: center;
                            padding: 40px;
                        }
                        .container {
                            background-color: #FCFCFC;
                            max-width: 600px;
                            margin: auto;
                            border-radius: 12px;
                            box-shadow: 0 0 10px rgba(0,0,0,0.1);
                            padding: 40px 30px;
                        }
                        h2 {
                            color: #000000;
                        }
                        .error {
                            color: red;
                            font-weight: bold;
                        }
                        a {
                            color: #F6F930;
                            text-decoration: none;
                            font-weight: bold;
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <h2>❌ Error de verificación</h2>
                        <p class="error">El token es inválido o ha expirado.</p>
                        <p>Podés volver a solicitar un nuevo correo de verificación desde la app.</p>
                        <a href="http://localhost:4200/register">Volver al registro</a>
                    </div>
                </body>
                </html>
            """);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("<html><body><h2>Error</h2><p>Error durante la verificación.</p></body></html>");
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
                // Retornar formulario HTML básico
                String htmlForm = String.format("""
                <html>
                <head>
                    <meta charset="UTF-8">
                    <meta name="viewport" content="width=device-width, initial-scale=1.0">
                    <title>Restablecer Contraseña - ManitasApp</title>
                    <style>
                        :root {
                            --white: #FCFCFC;
                            --cream: #f5f5f5;
                            --yellow: #F6F930;
                            --gray: #2F2F2F;
                            --black: #000000;
                            --font-stack: "Arial", sans-serif;
                        }

                        body {
                            font-family: var(--font-stack);
                            background-color: var(--cream);
                            color: var(--gray);
                            margin: 0;
                            padding: 0;
                            display: flex;
                            justify-content: center;
                            align-items: center;
                            height: 100vh;
                        }

                        .container {
                            background-color: var(--white);
                            border-radius: 16px;
                            box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
                            width: 90%%;
                            max-width: 380px;
                            padding: 40px 30px;
                            text-align: center;
                        }

                        .logo {
                            width: 70px;
                            margin-bottom: 20px;
                        }

                        h2 {
                            color: var(--black);
                            margin-bottom: 10px;
                        }

                        p {
                            font-size: 15px;
                            margin-bottom: 25px;
                        }

                        .form-group {
                            text-align: left;
                            margin-bottom: 18px;
                        }

                        label {
                            display: block;
                            font-weight: bold;
                            margin-bottom: 6px;
                            color: var(--gray);
                        }

                        input {
                            width: 100%%;
                            padding: 10px;
                            border: 1px solid #ddd;
                            border-radius: 8px;
                            font-size: 14px;
                        }

                        input:focus {
                            outline: none;
                            border-color: var(--yellow);
                            box-shadow: 0 0 3px var(--yellow);
                        }

                        button {
                            background-color: var(--yellow);
                            color: var(--black);
                            border: none;
                            border-radius: 8px;
                            padding: 12px 20px;
                            font-weight: bold;
                            font-size: 15px;
                            cursor: pointer;
                            transition: all 0.3s ease;
                            width: 100%%;
                            margin-top: 10px;
                        }

                        button:hover {
                            background-color: #e5e42d;
                        }

                        .message {
                            margin: 15px 0;
                            padding: 10px;
                            border-radius: 6px;
                            font-size: 14px;
                        }

                        .success {
                            background-color: #d4edda;
                            color: #155724;
                            border: 1px solid #c3e6cb;
                        }

                        .error {
                            background-color: #f8d7da;
                            color: #721c24;
                            border: 1px solid #f5c6cb;
                        }

                        footer {
                            margin-top: 25px;
                            font-size: 13px;
                            color: #888;
                        }
                    </style>

                    <script>
                        function submitForm(event) {
                            event.preventDefault();
                            const form = event.target;
                            const formData = new FormData(form);

                            fetch('/auth/reset-password-form', {
                                method: 'POST',
                                headers: {
                                    'Content-Type': 'application/x-www-form-urlencoded',
                                },
                                body: new URLSearchParams(formData)
                            })
                            .then(response => response.text())
                            .then(html => {
                                document.body.innerHTML = html;
                            })
                            .catch(() => {
                                document.getElementById('message').innerHTML =
                                    '<div class="error">⚠️ Error procesando la solicitud. Intentalo nuevamente.</div>';
                            });
                        }
                    </script>
                </head>

                <body>
                    <div class="container">
                        <img src="https://i.postimg.cc/mh4pkBd5/logo-Manitas-App-Fondo-Transparente.png" alt="ManitasApp Logo" class="logo">
                        <h2>Restablecer Contraseña</h2>
                        <p>Ingresá tu nueva contraseña para continuar.</p>

                        <div id="message"></div>

                        <form onsubmit="submitForm(event)">
                            <input type="hidden" name="token" value="%s">
                            <div class="form-group">
                                <label for="newPassword">Nueva Contraseña</label>
                                <input type="password" id="newPassword" name="newPassword" required minlength="6" placeholder="••••••••">
                            </div>
                            <button type="submit">Restablecer Contraseña</button>
                        </form>

                        <footer>
                            © 2025 ManitasApp — Todos los derechos reservados
                        </footer>
                    </div>
                </body>
                </html>
            """, token);
                return ResponseEntity.ok(htmlForm);
            } else {
                return ResponseEntity.badRequest().body("""
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>ManitasApp - Error de verificación</title>
                    <style>
                        body {
                            font-family: 'Arial', sans-serif;
                            background-color: #f5f5f5;
                            color: #2F2F2F;
                            text-align: center;
                            padding: 40px;
                        }
                        .container {
                            background-color: #FCFCFC;
                            max-width: 600px;
                            margin: auto;
                            border-radius: 12px;
                            box-shadow: 0 0 10px rgba(0,0,0,0.1);
                            padding: 40px 30px;
                        }
                        h2 {
                            color: #000000;
                        }
                        .error {
                            color: red;
                            font-weight: bold;
                        }
                        a {
                            color: #F6F930;
                            text-decoration: none;
                            font-weight: bold;
                        }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <h2>❌ Error de verificación</h2>
                        <p class="error">El token es inválido o ha expirado.</p>
                        <a href="http://localhost:4200/login">Volver a login</a>
                    </div>
                </body>
                </html>
            """);
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("<html><body><h2>Error</h2><p>Error procesando solicitud.</p></body></html>");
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
                return ResponseEntity.ok("""
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>Contraseña Actualizada - ManitasApp</title>
                    <style>
                        :root {
                            --white: #FCFCFC;
                            --cream: #f5f5f5;
                            --yellow: #F6F930;
                            --gray: #2F2F2F;
                            --black: #000000;
                        }

                        body {
                            font-family: Arial, sans-serif;
                            background-color: var(--cream);
                            color: var(--gray);
                            display: flex;
                            justify-content: center;
                            align-items: center;
                            height: 100vh;
                            margin: 0;
                        }

                        .container {
                            background-color: var(--white);
                            border-radius: 16px;
                            box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
                            text-align: center;
                            padding: 40px 30px;
                            width: 90%;
                            max-width: 380px;
                        }

                        .logo {
                            width: 70px;
                            margin-bottom: 20px;
                        }

                        h2 {
                            color: var(--black);
                            margin-bottom: 15px;
                        }

                        .success {
                            background-color: #d4edda;
                            color: #155724;
                            border: 1px solid #c3e6cb;
                            padding: 10px;
                            border-radius: 8px;
                            margin-bottom: 20px;
                        }

                        .error {
                            background-color: #f8d7da;
                            color: #721c24;
                            border: 1px solid #f5c6cb;
                            padding: 10px;
                            border-radius: 8px;
                            margin-bottom: 20px;
                        }

                        a {
                            display: inline-block;
                            background-color: var(--yellow);
                            color: var(--black);
                            text-decoration: none;
                            padding: 12px 20px;
                            border-radius: 8px;
                            font-weight: bold;
                            transition: all 0.3s ease;
                        }

                        a:hover {
                            background-color: #e5e42d;
                        }

                        footer {
                            margin-top: 25px;
                            font-size: 13px;
                            color: #888;
                        }
                    </style>
                </head>

                <body>
                    <div class="container">
                        <img src="https://i.postimg.cc/mh4pkBd5/logo-Manitas-App-Fondo-Transparente.png" alt="ManitasApp Logo" class="logo">
                        <div class="success">
                            <h2>¡Contraseña actualizada exitosamente!</h2>
                            <p>Tu nueva contraseña fue guardada correctamente.</p>
                        </div>
                        <p>Ya puedes iniciar sesión con tus nuevas credenciales.</p>
                        <a href="http://localhost:4200/login">Ir al inicio de sesión</a>
                    </div>
                </body>
                </html>
            """
                );
            } else {
                return ResponseEntity.badRequest().body("""
                <html>
                <head>
                    <meta charset="UTF-8">
                    <title>Error - ManitasApp</title>
                    <style>
                        body {
                            font-family: Arial, sans-serif;
                            background-color: #f5f5f5;
                            color: #2F2F2F;
                            text-align: center;
                            padding-top: 100px;
                        }

                        .container {
                            background-color: #FCFCFC;
                            border-radius: 16px;
                            box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
                            padding: 40px 30px;
                            max-width: 380px;
                            margin: auto;
                        }

                        .error {
                            background-color: #f8d7da;
                            color: #721c24;
                            border: 1px solid #f5c6cb;
                            padding: 10px;
                            border-radius: 8px;
                            margin-bottom: 20px;
                        }

                        a {
                            color: #F6F930;
                            text-decoration: none;
                            font-weight: bold;
                        }

                        a:hover {
                            text-decoration: underline;
                        }
                    </style>
                </head>

                <body>
                    <div class="container">
                        <h2>❌ Error al restablecer contraseña</h2>
                        <div class="error">El token es inválido o ha expirado.</div>
                        <p>Podés volver a solicitar un nuevo correo desde la app.</p>
                        <a href="http://localhost:4200/forgot-password">Volver a intentar</a>
                    </div>
                </body>
                </html>
            """
                );
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("""
            <html>
            <head>
                <meta charset="UTF-8">
                <title>Error Interno - ManitasApp</title>
                <style>
                    body {
                        font-family: Arial, sans-serif;
                        background-color: #f5f5f5;
                        color: #2F2F2F;
                        text-align: center;
                        padding-top: 100px;
                    }

                    .container {
                        background-color: #FCFCFC;
                        border-radius: 16px;
                        box-shadow: 0 4px 10px rgba(0, 0, 0, 0.1);
                        padding: 40px 30px;
                        max-width: 380px;
                        margin: auto;
                    }

                    .error {
                        background-color: #f8d7da;
                        color: #721c24;
                        border: 1px solid #f5c6cb;
                        padding: 10px;
                        border-radius: 8px;
                        margin-bottom: 20px;
                    }
                </style>
            </head>

            <body>
                <div class="container">
                    <h2>⚠️ Error interno</h2>
                    <div class="error">Ocurrió un problema al procesar tu solicitud.</div>
                    <p>Por favor, intentá nuevamente más tarde.</p>
                </div>
            </body>
            </html>
        """
                    );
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
}
