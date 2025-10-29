package ps.utn.frc.tup.ManitasApp.dtos.MercadoPago;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class CreatePreferenceRequest {
    @Schema(example = "Servicio de plomería")
    private String titulo;

    @Schema(example = "Reparación de fuga en cocina")
    private String descripcion;

    @Schema(example = "15000.00")
    private BigDecimal monto;

    @Schema(description = "ID del ProviderService para enlazar con Mercado Pago", example = "123")
    private Long providerServiceId; // ID de ProviderServiceEntity

    @Schema(description = "ID propio para relacionar el pago con tu dominio", example = "RESERVA_123")
    private String referenciaExterna; // ID de tu servicio/reserva
}
