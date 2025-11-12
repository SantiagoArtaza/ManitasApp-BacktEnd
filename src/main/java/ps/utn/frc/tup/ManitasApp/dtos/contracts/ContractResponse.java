package ps.utn.frc.tup.ManitasApp.dtos.contracts;

import lombok.Builder;
import lombok.Data;
import ps.utn.frc.tup.ManitasApp.models.service.Modalidad;
import ps.utn.frc.tup.ManitasApp.models.service.Tarifa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@Builder
public class ContractResponse {
    private Long id;
    private Long serviceId;
    private Integer customerId;
    private String customerUsername;
    private String customerEmail;
    private String customerTel;
    private LocalDate bookedDate;
    private String bookedDayOfWeek;
    private LocalTime startTime;
    private LocalTime endTime;
    private LocalDateTime createdAt;
    private String status;
    private String paymentReference;
    private String paymentStatus;
    private String cancellationReason;
    private java.time.LocalDateTime canceledAt;
    private Integer canceledById;
    private java.time.LocalDateTime completedAt;
    private Integer completedById;

    // Información del servicio contratado (resumen)
    private String serviceTitle;
    private String serviceDescription;
    private BigDecimal servicePrice;
    private Tarifa serviceTarifa;
    private Modalidad serviceModalidad;

    // Información del prestador
    private Integer providerId;
    private String providerName;
    private String providerEmail;
    private String providerTel;

    // Información de categoría
    private Long subcategoryId;
    private String subcategoryName;
    private String generalCategoryName;
}
