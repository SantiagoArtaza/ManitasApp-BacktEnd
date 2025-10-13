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

import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final JwtService jwtService;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword()));
        UserDetails user=userRepository.findByUsername(request.getUsername()).orElseThrow();
        String token=jwtService.getToken(user);
        return AuthResponse.builder()
                .token(token)
                .build();
    }


    public AuthResponse register(RegisterRequest request) {
        User user = User
                .builder()
                .username(request.getUsername())
                .firstname(request.getFirstname())
                .lastname(request.lastname)
                .email(request.email)
                .tel(String.valueOf(request.tel))
                .dni(Integer.parseInt(String.valueOf(request.dni)))
                .password(passwordEncoder.encode( request.getPassword()))
                .photo(request.getPhoto())
                .role(Role.valueOf(request.getRole().toUpperCase()))
                .enabled(true)
                .delete(false)
                .build();

        userRepository.save(user);

        return AuthResponse
                .builder()
                .token(jwtService.getToken(user))
                .build();
    }

}

