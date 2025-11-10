package ps.utn.frc.tup.ManitasApp.dtos.review;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewDtoApi {
    private Long id;
    private String provider;
    private String reviewer;
    private Long service;
    private String review;
    private Long stars;
    private Boolean active;
}
