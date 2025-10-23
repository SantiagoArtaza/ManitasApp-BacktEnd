package ps.utn.frc.tup.ManitasApp.dtos.roleChange;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class RoleChangeRequestCreateDTO {

    @NotNull(message = "El ID de usuario es obligatorio")
    private Long userId;

    @NotBlank(message = "La motivación no puede estar vacía")
    private String motivation;
}
