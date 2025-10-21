package ps.utn.frc.tup.ManitasApp.dtos.Auth.request;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {
    String username;
    String password;
    @Builder.Default
    boolean rememberMe = false; // Opción para recordar sesión
}
