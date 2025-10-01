package ps.utn.frc.tup.ManitasApp.controllers.User;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ps.utn.frc.tup.ManitasApp.models.Role;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserRequest {
    int id;
    String username;
    String firstname;
    String lastname;
    String email;
    String tel;
    String photo;
    String role;
    int dni;
}
