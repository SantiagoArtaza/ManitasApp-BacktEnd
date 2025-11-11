package ps.utn.frc.tup.ManitasApp.dtos.contracts;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AvailableSlotResponse {
    private Long availabilityId;
    private LocalTime startTime;
    private LocalTime endTime;
}

