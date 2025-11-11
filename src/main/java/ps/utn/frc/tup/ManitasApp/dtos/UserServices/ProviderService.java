package ps.utn.frc.tup.ManitasApp.dtos.UserServices;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.models.service.*;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProviderService {

    private Long id;
    private Long subcategory;
    private String provider; // tu entidad de usuario con rol PRESTADOR
    private String Title ;
    private Tarifa tarifa ;
    private BigDecimal price;
    private Modalidad modalidad;
    private Location location;
    private List<ProviderAvailabilityEntity> availabilities;
    private String description;
    private Boolean active;
    private String archive;
}
