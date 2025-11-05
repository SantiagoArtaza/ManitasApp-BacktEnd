package ps.utn.frc.tup.ManitasApp.dtos.contracts;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class ContractResponse {
    private Long id;
    private Long serviceId;
    private Integer customerId;
    private LocalDate bookedDate;
    private String bookedDayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalDateTime createdAt;
    private String status;
    private String paymentReference;
}

