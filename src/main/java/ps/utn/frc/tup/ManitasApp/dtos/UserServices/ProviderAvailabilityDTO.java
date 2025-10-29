package ps.utn.frc.tup.ManitasApp.dtos.UserServices;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ps.utn.frc.tup.ManitasApp.models.service.DayOfWeek;

import java.time.LocalTime;

/**
 * DTO para la disponibilidad semanal de un servicio.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProviderAvailabilityDTO {
    private DayOfWeek dayOfWeek;
    private Boolean available;
    private LocalTime startTime;
    private LocalTime endTime;
}
