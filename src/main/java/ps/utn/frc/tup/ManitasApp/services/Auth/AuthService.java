package ps.utn.frc.tup.ManitasApp.services.Auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ps.utn.frc.tup.ManitasApp.Jwt.JwtService;
import ps.utn.frc.tup.ManitasApp.dtos.Auth.request.LoginRequest;
import ps.utn.frc.tup.ManitasApp.dtos.Auth.request.RegisterRequest;
import ps.utn.frc.tup.ManitasApp.dtos.Auth.response.AuthResponse;
import ps.utn.frc.tup.ManitasApp.models.auth.Role;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;
import ps.utn.frc.tup.ManitasApp.services.Token.TokenService;
import ps.utn.frc.tup.ManitasApp.services.Email.EmailService;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final TokenService tokenService;
    private final EmailService emailService;
    public AuthResponse login(LoginRequest request) {
        // Buscar usuario
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new BadCredentialsException("Credenciales inválidas. Verifique su usuario y contraseña."));

        // Validar verificación
        if (!user.isVerified()) {
            throw new DisabledException("Usuario no verificado. Por favor, verifica tu email antes de iniciar sesión.");
        }

        // Validar habilitación
        if (!user.isEnabled()) {
            throw new LockedException("Usuario no habilitado. Por favor, comuníquese con soporte.");
        }

        // Autenticar credenciales
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
            );
        } catch (BadCredentialsException e) {
            throw new BadCredentialsException("Credenciales inválidas. Verifique su usuario y contraseña.");
        }

        // Generar token JWT
        String token = jwtService.getToken(user, request.isRememberMe());
        return AuthResponse.builder()
                .token(token)
                .build();
    }


    public AuthResponse register(RegisterRequest request) {
        // Generar token de verificación
        String verificationToken = tokenService.generateVerificationToken();
        
        User user = User
                .builder()
                .username(request.getUsername())
                .firstname(request.getFirstname())
                .lastname(request.getLastname())
                .email(request.getEmail())
                .tel(request.getTel())
                .dni(request.getDni())
                .password(passwordEncoder.encode(request.getPassword()))
                .photo(request.getPhoto())
                .role(Role.valueOf(request.getRole().toUpperCase()))
                .enabled(true)
                .delete(false)
                .verificationToken(verificationToken)
                .isVerified(false) // Usuario no verificado inicialmente
                .build();

        User savedUser = userRepository.save(user);
        
        // Enviar email de verificación
        emailService.sendVerificationEmail(savedUser.getEmail(),savedUser.getUsername(), verificationToken);
        
        // No retornamos JWT hasta que el usuario se verifique
        return AuthResponse
                .builder()
                .token(null) // No token hasta verificación
                .build();
    }

}

