package ps.utn.frc.tup.ManitasApp.dtos.roleChange;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ps.utn.frc.tup.ManitasApp.models.roleChange.RequestStatus;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleChangeRequestDTO {
    private Long id;
    private Long userId;
    private String userFirstname;
    private String userLastname;
    private String userEmail;
    private String userPhoto;
    private LocalDateTime requestDate;
    private RequestStatus requestStatus;
    private String rejectionReason;
    private String motivation;
}
