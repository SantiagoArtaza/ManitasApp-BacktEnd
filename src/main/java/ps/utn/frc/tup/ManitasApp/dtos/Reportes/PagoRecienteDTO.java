package ps.utn.frc.tup.ManitasApp.dtos.Reportes;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PagoRecienteDTO {
    private Long id;
    private String usuario;
    private String prestador;
    private String servicio;
    private String metodo;
    private BigDecimal monto;
    private String estado;
    private LocalDateTime fecha;
}
