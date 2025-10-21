package ps.utn.frc.tup.ManitasApp.dtos.Auth.request;

import lombok.Data;

@Data
public class ChangePasswordRequest {
    private String oldPassword;
    private String newPassword;
    private String username;
}
