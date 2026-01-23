package ps.utn.frc.tup.ManitasApp.config;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import ps.utn.frc.tup.ManitasApp.Jwt.JwtAuthenticationFilter;

import java.util.List;


@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {



    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final AuthenticationProvider authProvider;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        String[] SWAGGER_URLS = {
                "/v2/api-docs",
                "/v3/api-docs",
                "/v3/api-docs/**",
                "/swagger-resources",
                "/swagger-resources/**",
                "/configuration/ui",
                "/configuration/security",
                "/swagger-ui/**", // Ruta principal de Swagger UI
                "/swagger-ui.html"
        };


        return http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> {}) // 👈 Habilitar CORS
                .authorizeHttpRequests(authRequest ->
                        authRequest
                                // Endpoints públicos de autenticación
                                .requestMatchers(
                                        "/auth/login",
                                        "/auth/register",
                                        "/auth/verify-email",
                                        "/auth/resend-verification",
                                        "/auth/verify",
                                        "/auth/forgot-password",
                                        "/auth/reset-password",
                                        "/auth/reset-password-form",
                                        "/auth/check-email",
                                        "/auth/check-username",
                                        "/auth/is-verified/**"
                                ).permitAll()
                                // Endpoints de verificación de email
                                // Swagger UI
                                .requestMatchers(SWAGGER_URLS).permitAll()
                                // OPTIONS para CORS
                                .requestMatchers(HttpMethod.OPTIONS).permitAll()
                                // Disponibilidades públicas (sin auth)
                                .requestMatchers(HttpMethod.GET, "/api/v1/contracts/available").permitAll()
                                // Contratos requieren autenticación
                                .requestMatchers("/api/v1/contracts/**").authenticated()
                                // Todo lo demás queda público por compatibilidad
                                .anyRequest().permitAll()
                )
                .sessionManagement(sessionManager ->
                        sessionManager
                                .sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authenticationProvider(authProvider)
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:4200")); // 👈 tu frontend Angular
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true); // 👈 necesario si usas cookies/JWT en headers

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

}
