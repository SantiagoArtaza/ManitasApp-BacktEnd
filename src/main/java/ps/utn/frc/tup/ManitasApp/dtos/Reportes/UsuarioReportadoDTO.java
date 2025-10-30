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
public class UsuarioReportadoDTO {
    private Long id;
    private String username;
    private String email;
    private Long cantidadReportes;
    private String motivoPrincipal;
    private LocalDateTime ultimoReporte;
    private String estadoCuenta;
}
