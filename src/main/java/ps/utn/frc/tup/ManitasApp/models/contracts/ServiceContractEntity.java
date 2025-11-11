package ps.utn.frc.tup.ManitasApp.models.contracts;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.models.service.DayOfWeek;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderServiceEntity;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "service_contract")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceContractEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_service_id")
    private ProviderServiceEntity providerService;

    @ManyToOne(optional = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id")
    private User customer;

    /** Día específico (fecha calendario). Opcional si aún no se maneja en el front. */
    private LocalDate bookedDate;

    /** Día de semana elegido, según disponibilidad del servicio. */
    @Enumerated(EnumType.STRING)
    private DayOfWeek bookedDayOfWeek;

    private LocalTime startTime;
    private LocalTime endTime;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    private String status; // PENDIENTE / CONFIRMADO / CANCELADO
    private String paymentReference; // opcional

    /** Motivo de cancelación cuando status = CANCELADO */
    private String cancellationReason;

    /** Fecha/hora de cancelación */
    private LocalDateTime canceledAt;

    /** Usuario que realizó la cancelación (opcional) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "canceled_by_user_id")
    private User canceledBy;

    /** Baja lógica del contrato en listados del cliente */
    private Boolean archived;

    /** Fecha/hora de finalización del servicio */
    private LocalDateTime completedAt;

    /** Usuario que marcó como completado (opcional) */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "completed_by_user_id")
    private User completedBy;
}
