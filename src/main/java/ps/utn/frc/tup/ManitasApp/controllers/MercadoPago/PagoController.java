package ps.utn.frc.tup.ManitasApp.controllers.MercadoPago;

import com.mercadopago.resources.payment.Payment;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.dtos.MercadoPago.CreatePreferenceRequest;
import ps.utn.frc.tup.ManitasApp.dtos.MercadoPago.PreferenceResponse;
import ps.utn.frc.tup.ManitasApp.services.MercadoPago.MercadoPagoService;
import com.mercadopago.resources.preference.Preference;

import java.util.Map;

@RestController
@RequestMapping("/api/pagos")
@CrossOrigin(origins = "http://localhost:4200")
@Tag(name = "Pagos", description = "Integración con Mercado Pago")
public class PagoController {
    @Autowired
    private MercadoPagoService mercadoPagoService;

    @Value("${mercadopago.public.key}")
    private String publicKey;

    @GetMapping("/public-key")
    @Operation(summary = "Obtiene la Public Key para el frontend")
    public ResponseEntity<Map<String, String>> getPublicKey() {
        return ResponseEntity.ok(Map.of("publicKey", publicKey));
    }

    @PostMapping("/crear-preferencia")
    @Operation(summary = "Crea una preferencia de pago de Mercado Pago",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    required = true,
                    description = "Datos de la preferencia",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = CreatePreferenceRequest.class),
                            examples = @ExampleObject(
                                    name = "Ejemplo",
                                    value = "{\n  \"titulo\": \"Servicio de plomería\",\n  \"descripcion\": \"Reparación de fuga en cocina\",\n  \"monto\": 15000.00,\n  \"referenciaExterna\": \"RESERVA_123\"\n}"
                            )
                    )
            )
    )
    public ResponseEntity<PreferenceResponse> crearPreferencia(
            @org.springframework.web.bind.annotation.RequestBody CreatePreferenceRequest request) {

        Preference preference = mercadoPagoService.crearPreferencia(request);

        PreferenceResponse response = new PreferenceResponse();
        response.setPreferenceId(preference.getId());
        response.setInitPoint(preference.getInitPoint());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/webhook")
    @Operation(summary = "Endpoint de webhook para notificaciones de Mercado Pago")
    public ResponseEntity<Void> webhook(@org.springframework.web.bind.annotation.RequestBody Map<String, Object> payload) {
        try {
            String type = (String) payload.get("type");

            if ("payment".equals(type)) {
                Map<String, Object> data = (Map<String, Object>) payload.get("data");
                Long paymentId = ((Number) data.get("id")).longValue();

                // Obtener información del pago
                Payment payment = mercadoPagoService.obtenerPago(paymentId);

                // Aquí podrías actualizar tu dominio con payment.getExternalReference()
                // y payment.getStatus() == "approved".
            }

            return ResponseEntity.ok().build();

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    @PostMapping("/crear-preferencia-simulado")
    @Operation(summary = "Simula creación de preferencia (sin llamar a Mercado Pago)")
    @ApiResponse(responseCode = "200", description = "Preferencia simulada",
            content = @Content(mediaType = "application/json",
                    schema = @Schema(implementation = PreferenceResponse.class)))
    public ResponseEntity<PreferenceResponse> crearPreferenciaSimulado(
            @org.springframework.web.bind.annotation.RequestBody CreatePreferenceRequest request) {
        String fakeId = "PREF-SIM-" + System.currentTimeMillis();
        PreferenceResponse response = new PreferenceResponse();
        response.setPreferenceId(fakeId);
        response.setInitPoint("https://www.mercadopago.com.ar/checkout/v1/redirect?pref_id=" + fakeId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    @Operation(summary = "Estado de configuración de pagos")
    public ResponseEntity<Map<String, Object>> health() {
        boolean hasPublicKey = publicKey != null && !publicKey.isBlank() && !"TU_PUBLIC_KEY".equalsIgnoreCase(publicKey);
        return ResponseEntity.ok(Map.of(
                "publicKeyConfigured", hasPublicKey
        ));
    }
}
