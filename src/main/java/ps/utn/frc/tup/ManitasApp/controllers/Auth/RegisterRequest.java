package ps.utn.frc.tup.ManitasApp.controllers.Auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
    String username;
    String firstname;
    String lastname;
    String email;
    String tel;
    String photo;
    String role;
    int dni;
    String password;
    private String verificationToken;
    private boolean isVerified;
    private String resetToken;

}
