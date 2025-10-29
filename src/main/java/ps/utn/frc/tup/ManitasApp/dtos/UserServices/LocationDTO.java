package ps.utn.frc.tup.ManitasApp.dtos.UserServices;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Datos de ubicación del servicio ofrecido.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LocationDTO {
    private Double latitude;
    private Double longitude;
    private Double radio;
}
