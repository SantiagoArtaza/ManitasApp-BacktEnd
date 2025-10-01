package ps.utn.frc.tup.ManitasApp.controllers.Auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    int dni;
    String password;

}
