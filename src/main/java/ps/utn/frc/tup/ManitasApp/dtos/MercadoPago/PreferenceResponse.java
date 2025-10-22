package ps.utn.frc.tup.ManitasApp.dtos.MercadoPago;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class PreferenceResponse {
    @Schema(example = "PREF-1234567890")
    private String preferenceId;

    @Schema(description = "URL de checkout para redirigir al usuario", example = "https://www.mercadopago.com.ar/checkout/v1/redirect?pref_id=PREF-1234567890")
    private String initPoint; // URL de Mercado Pago
}
