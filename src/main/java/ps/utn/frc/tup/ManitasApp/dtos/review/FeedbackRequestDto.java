package ps.utn.frc.tup.ManitasApp.dtos.review;

import lombok.Data;

@Data
public class FeedbackRequestDto {
    private int rating;
    private String message;
    private String email;
}
