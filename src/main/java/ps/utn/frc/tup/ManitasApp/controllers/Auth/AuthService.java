package ps.utn.frc.tup.ManitasApp.controllers.Auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import ps.utn.frc.tup.ManitasApp.Jwt.JwtService;
import ps.utn.frc.tup.ManitasApp.models.Role;
import ps.utn.frc.tup.ManitasApp.models.User;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;
import ps.utn.frc.tup.ManitasApp.services.Token.TokenService;
import ps.utn.frc.tup.ManitasApp.services.Email.EmailService;

import java.util.Set;
import java.util.stream.Collectors;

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
        // Primero verificar el usuario antes de intentar autenticación
        User user = userRepository.findByUsername(request.getUsername()).orElseThrow();

        // Verificar que el usuario esté verificado
        if (!user.isVerified()) {
            throw new RuntimeException("Usuario no verificado. Por favor, verifica tu email antes de iniciar sesión.");
        }


        // Verificar que el usuario esté habilitado
        if (!user.isEnabled()) {
            throw new RuntimeException("Usuario no habilitado. Por favor, comuniquese con soporte.");
        }

        // Solo autenticar si el usuario está verificado
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        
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
        emailService.sendVerificationEmail(savedUser.getEmail(), verificationToken);
        
        // No retornamos JWT hasta que el usuario se verifique
        return AuthResponse
                .builder()
                .token(null) // No token hasta verificación
                .build();
    }

}

