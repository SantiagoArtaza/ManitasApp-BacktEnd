package ps.utn.frc.tup.ManitasApp.dtos.review;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderServiceEntity;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReviewDto {
    private Long id;
    private User provider;
    private User reviewer;
    private Long service;
    private String review;
    private Long stars;
    private Boolean active;
}
