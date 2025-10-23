package ps.utn.frc.tup.ManitasApp.models.roleChange;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ps.utn.frc.tup.ManitasApp.models.auth.User;

import java.time.LocalDateTime;

@Entity
@Table(name = "role_change_request")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RoleChangeRequestEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Usuario que realizó la solicitud
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "request_date", nullable = false)
    private LocalDateTime requestDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "request_status", nullable = false)
    private RequestStatus requestStatus;

    @Column(length = 500)
    private String rejectionReason;

    @Column(name = "motivation", length = 500)
    private String motivation;
}
