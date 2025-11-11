package ps.utn.frc.tup.ManitasApp.dtos.UserServices;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.models.service.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserServicesDTO {

    private Long id;
    private String title;
    private String description;
    private BigDecimal price;
    private Tarifa tarifa;
    private Modalidad modalidad;
    private Boolean active;
    private String archive;

    // Info del prestador
    private User provider;

    // Info de la ubicación
    private Location location;

    // Info de disponibilidad
    private List<ProviderAvailabilityEntity> availabilities;

    // Info de la subcategoría (nombre y categoría principal)
    private ServiceSubcategoryEntity subcategory;
}
