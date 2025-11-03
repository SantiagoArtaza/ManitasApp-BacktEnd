package ps.utn.frc.tup.ManitasApp.dtos.MercadoPago;

import io.swagger.v3.oas.annotations.media.Schema;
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
public class PreferenceResponse {
    @Schema(example = "PREF-1234567890", description = "ID único de la preferencia")
    private String preferenceId;

    @Schema(description = "URL de checkout para redirigir al usuario", example = "https://www.mercadopago.com.ar/checkout/v1/redirect?pref_id=PREF-1234567890")
    private String initPoint;

    @Schema(description = "Referencia externa del dominio", example = "PS-123")
    private String externalReference;

    @Schema(description = "Monto total de la preferencia")
    private BigDecimal totalAmount;

    @Schema(description = "Moneda (ej: ARS, USD)", example = "ARS")
    private String currencyId;

    @Schema(description = "Estado de la preferencia", example = "active")
    private String status;

    @Schema(description = "Timestamp de creación")
    private LocalDateTime dateCreated;

    @Schema(description = "URL de devolución en caso de éxito")
    private String backUrlSuccess;

    @Schema(description = "URL de devolución en caso de fallo")
    private String backUrlFailure;

    @Schema(description = "URL de devolución en caso de pendiente")
    private String backUrlPending;

    @Schema(description = "Auto retorno habilitado", example = "all")
    private String autoReturn;

    @Schema(description = "URL para notificaciones de Mercado Pago")
    private String notificationUrl;
}
