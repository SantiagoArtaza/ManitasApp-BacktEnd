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
public class KPIsDTO {
    private Long totalUsuarios;
    private Long totalPrestadores;
    private Long totalServicios;
    private Long totalSolicitudesPendientes;
    private Long totalUsuariosReportados;
    private BigDecimal ingresosTotales;
    private BigDecimal promedioCalificacion;
}
