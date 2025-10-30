package ps.utn.frc.tup.ManitasApp.dtos.Reportes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PrestadorTopDTO {
    private Long id;
    private String username;
    private String nombreCompleto;
    private Long totalServicios;
    private BigDecimal promedioCalificacion;
    private Long totalTrabajos;
    private BigDecimal ingresosGenerados;
}
