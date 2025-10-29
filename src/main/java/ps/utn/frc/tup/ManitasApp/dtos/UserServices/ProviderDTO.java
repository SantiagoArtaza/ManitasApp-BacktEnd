package ps.utn.frc.tup.ManitasApp.dtos.UserServices;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * Datos básicos del prestador (sin incluir credenciales).
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProviderDTO {
    private Long id;
    private String nombre;
    private String apellido;
    private String email;
    private String telefono;
}
