package ps.utn.frc.tup.ManitasApp.controllers.Auth;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.dtos.ChangePasswordRequest;
import ps.utn.frc.tup.ManitasApp.models.Role;
import ps.utn.frc.tup.ManitasApp.models.User;
import ps.utn.frc.tup.ManitasApp.services.User.UserService;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserService userService;


    @PostMapping(value = "login")
    public ResponseEntity<AuthResponse> login(@RequestBody LoginRequest request)
    {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping(value = "register")
    public ResponseEntity<AuthResponse> register(@RequestBody RegisterRequest request)
    {
        System.out.println("👉 Datos recibidos: " + request);
        return ResponseEntity.ok(authService.register(request));
    }

    @PostMapping("change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody ChangePasswordRequest request) {

        String username = request.getUsername(); // del JWT
        userService.changePassword(request);
        return ResponseEntity.ok("Contraseña actualizada correctamente");
    }

}
