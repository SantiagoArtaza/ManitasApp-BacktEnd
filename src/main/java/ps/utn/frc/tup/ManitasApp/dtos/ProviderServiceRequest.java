package ps.utn.frc.tup.ManitasApp.dtos;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class ProviderServiceRequest {
    private Long subcategoryId;
    private Long providerId;
    private String description;
    private BigDecimal price;
    private Boolean active;
}
