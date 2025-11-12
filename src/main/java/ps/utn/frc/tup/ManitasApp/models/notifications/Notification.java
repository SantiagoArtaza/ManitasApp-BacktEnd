package ps.utn.frc.tup.ManitasApp.models.notifications;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;

@Entity
@Table(name = "notifications")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 80)
    private String username; // destinatario

    @Column(nullable = false, length = 40)
    private String type; // payment_received | payment_made | payment_canceled | new_review

    @Column(nullable = false, length = 140)
    private String title;

    @Column(nullable = false, length = 500)
    private String message;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private boolean read;

    @Column(name = "role_target", length = 20)
    private String roleTarget; // client | provider | admin (opcional)

    @Column(columnDefinition = "text")
    private String extra; // JSON opcional
}

