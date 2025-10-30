package ps.utn.frc.tup.ManitasApp.dtos.Reportes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuditoriaDTO {
    private Long id;
    private String usuario;
    private String accion;
    private String entidad;
    private String detalles;
    private LocalDateTime fecha;
    private String ipOrigen;
}
