package ps.utn.frc.tup.ManitasApp.models.review;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "feedback")
@Data
public class FeedbackEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private int rating;

    @Column(length = 1000)
    private String message;

    private String email;

    private LocalDateTime createdAt = LocalDateTime.now();
}
