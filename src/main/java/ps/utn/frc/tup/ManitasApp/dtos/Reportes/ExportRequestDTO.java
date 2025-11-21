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
public class ExportRequestDTO {
    private String tipoReporte; // "kpis", "pagos", "usuarios_reportados", "prestadores_top", "auditoria"
    private LocalDateTime fechaInicio;
    private LocalDateTime fechaFin;
    private Integer limit;
    // Filtro opcional para exportes de pagos: nombre completo de prestador o coincidencia parcial
    private String prestador;
}
