package ps.utn.frc.tup.ManitasApp.models.service;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalTime;

@Entity
@Table(name = "provider_availability")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProviderAvailabilityEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Día de la semana (ej: LUNES, MARTES, etc.) */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DayOfWeek dayOfWeek;

    /** Hora de inicio de disponibilidad */
    @Column(name = "start_time")
    private LocalTime startTime;

    /** Hora de fin de disponibilidad */
    @Column(name = "end_time")
    private LocalTime endTime;

    /** Indica si el día está disponible o no (por ejemplo, checkbox del form) */
    private Boolean available;

    /** Relación con el servicio del prestador */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "provider_service_id", nullable = false)
    @JsonIgnore
    private ProviderServiceEntity providerService;
}
