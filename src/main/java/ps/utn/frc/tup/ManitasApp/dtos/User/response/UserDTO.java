package ps.utn.frc.tup.ManitasApp.dtos.User.response;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserDTO {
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
    private String verificationToken;

    private boolean isVerified;

    @Column(name = "reset_token")
    private String resetToken;

    private LocalDateTime createdAt;
}
