package ps.utn.frc.tup.ManitasApp.dtos.User.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
    boolean enabled;
    boolean delete;
    int dni;
}
