package ps.utn.frc.tup.ManitasApp.controllers.MercadoPago;

import com.mercadopago.resources.payment.Payment;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.dtos.MercadoPago.CreatePreferenceRequest;
import ps.utn.frc.tup.ManitasApp.dtos.MercadoPago.PreferenceResponse;
import ps.utn.frc.tup.ManitasApp.dtos.MercadoPago.WebhookNotificationDTO;
import ps.utn.frc.tup.ManitasApp.services.MercadoPago.MercadoPagoService;
import ps.utn.frc.tup.ManitasApp.services.MercadoPago.WebhookService;
import com.mercadopago.resources.preference.Preference;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/pagos")
@CrossOrigin(origins = "http://localhost:4200")
@Tag(name = "Pagos", description = "Integración con Mercado Pago")
public class PagoController {
    
    private static final Logger log = LoggerFactory.getLogger(PagoController.class);
    
    @Autowired
    private MercadoPagoService mercadoPagoService;
    
    @Autowired
    private WebhookService webhookService;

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
                                    value = "{\n  \"titulo\": \"Servicio de plomería\",\n  \"descripcion\": \"Reparación de fuga en cocina\",\n  \"monto\": 15000.00,\n  \"providerServiceId\": 123\n}"
                            )
                    )
            )
    )
    public ResponseEntity<PreferenceResponse> crearPreferencia(
            @org.springframework.web.bind.annotation.RequestBody CreatePreferenceRequest request) {

        Preference preference = mercadoPagoService.crearPreferencia(request);

        // Mapear todos los datos de Preference a PreferenceResponse
        PreferenceResponse response = PreferenceResponse.builder()
                .preferenceId(preference.getId())
                .initPoint(preference.getInitPoint())
                .externalReference(preference.getExternalReference())
                .totalAmount(request.getMonto())
                .currencyId("ARS")
                .status("active")
                .dateCreated(preference.getDateCreated().toLocalDateTime())
                .backUrlSuccess(preference.getBackUrls() != null ? preference.getBackUrls().getSuccess() : null)
                .backUrlFailure(preference.getBackUrls() != null ? preference.getBackUrls().getFailure() : null)
                .backUrlPending(preference.getBackUrls() != null ? preference.getBackUrls().getPending() : null)
                .autoReturn(preference.getAutoReturn())
                .notificationUrl(preference.getNotificationUrl())
                .build();

        return ResponseEntity.ok(response);
    }

    @PostMapping("/webhook")
    @Operation(summary = "Endpoint de webhook para notificaciones de Mercado Pago")
    @ApiResponse(responseCode = "200", description = "Notificación procesada correctamente")
    @ApiResponse(responseCode = "500", description = "Error procesando notificación")
    public ResponseEntity<Void> webhook(
            @org.springframework.web.bind.annotation.RequestBody(required = false) WebhookNotificationDTO notification,
            @RequestParam(required = false) String id,
            @RequestParam(required = false) String topic,
            @RequestParam(required = false) String type) {
        try {
            log.info("📥 Webhook recibido - Body: {}, Params: id={}, topic={}, type={}", 
                    notification != null ? "present" : "null", id, topic, type);
            
            // Si la notificación viene vacía pero tenemos parámetros en la URL
            if ((notification == null || notification.getType() == null) && (id != null || topic != null)) {
                log.info("🔄 Construyendo notificación desde parámetros de URL");
                notification = new WebhookNotificationDTO();
                notification.setType(topic != null ? topic : type);
                
                WebhookNotificationDTO.WebhookDataDTO data = new WebhookNotificationDTO.WebhookDataDTO();
                data.setId(id);
                notification.setData(data);
                
                log.info("✅ Notificación reconstruida: tipo={}, id={}", notification.getType(), id);
            }
            
            // Procesar la notificación usando el servicio
            if (notification != null && notification.getType() != null) {
                webhookService.processWebhookNotification(notification);
            } else {
                log.warn("⚠️ Webhook recibido pero no se pudo procesar (datos insuficientes)");
            }
            
            return ResponseEntity.ok().build();
            
        } catch (Exception e) {
            log.error("💥 Error procesando webhook", e);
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
        PreferenceResponse response = PreferenceResponse.builder()
                .preferenceId(fakeId)
                .initPoint("https://www.mercadopago.com.ar/checkout/v1/redirect?pref_id=" + fakeId)
                .externalReference(request.getReferenciaExterna())
                .totalAmount(request.getMonto())
                .currencyId("ARS")
                .status("active")
                .build();
        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    @Operation(summary = "Estado de configuración de pagos")
    public ResponseEntity<Map<String, Object>> health() {
        boolean hasPublicKey = publicKey != null && !publicKey.isBlank();
        return ResponseEntity.ok(Map.of(
                "publicKeyConfigured", hasPublicKey
        ));
    }
    
    @GetMapping("/status/by-reference/{externalReference}")
    @Operation(summary = "Obtiene el estado de un pago por su referencia externa")
    @ApiResponse(responseCode = "200", description = "Estado del pago encontrado")
    @ApiResponse(responseCode = "404", description = "Pago no encontrado")
    @ApiResponse(responseCode = "503", description = "Pago aún no procesado por MP")
    public ResponseEntity<Map<String, Object>> getPaymentStatusByReference(
            @PathVariable String externalReference) {
        
        Optional<ps.utn.frc.tup.ManitasApp.models.Payment> payment = 
            webhookService.getPaymentByExternalReference(externalReference);
        
        if (payment.isEmpty()) {
            // Retornar 503 (Service Unavailable) en lugar de 404
            // Esto indica que el pago existe pero aún no se procesó
            log.info("Pago no encontrado en BD: {}", externalReference);
            return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                        "error", "Payment not yet processed", 
                        "externalReference", externalReference,
                        "message", "El pago está siendo procesado. Espera unos segundos."
                    ));
        }
        
        ps.utn.frc.tup.ManitasApp.models.Payment p = payment.get();
        Map<String, Object> response = new HashMap<>();
        response.put("externalReference", p.getExternalReference());
        response.put("status", p.getStatus());
        response.put("statusDetail", p.getStatusDetail());
        response.put("transactionAmount", p.getTransactionAmount());
        response.put("currencyId", p.getCurrencyId());
        response.put("paymentMethodId", p.getPaymentMethodId());
        response.put("dateCreated", p.getDateCreated());
        response.put("dateApproved", p.getDateApproved());
        response.put("payerEmail", p.getPayerEmail());
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/status/by-preference/{preferenceId}")
    @Operation(summary = "Obtiene el estado de un pago por su ID de preferencia")
    @ApiResponse(responseCode = "200", description = "Estado del pago encontrado")
    @ApiResponse(responseCode = "404", description = "Pago no encontrado")
    public ResponseEntity<Map<String, Object>> getPaymentStatusByPreference(
            @PathVariable String preferenceId) {
        
        Optional<ps.utn.frc.tup.ManitasApp.models.Payment> payment = 
            webhookService.getPaymentByPreferenceId(preferenceId);
        
        if (payment.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("error", "Payment not found", "preferenceId", preferenceId));
        }
        
        ps.utn.frc.tup.ManitasApp.models.Payment p = payment.get();
        Map<String, Object> response = new HashMap<>();
        response.put("externalReference", p.getExternalReference());
        response.put("status", p.getStatus());
        response.put("statusDetail", p.getStatusDetail());
        response.put("transactionAmount", p.getTransactionAmount());
        response.put("currencyId", p.getCurrencyId());
        response.put("paymentMethodId", p.getPaymentMethodId());
        response.put("dateCreated", p.getDateCreated());
        response.put("dateApproved", p.getDateApproved());
        response.put("payerEmail", p.getPayerEmail());
        
        return ResponseEntity.ok(response);
    }
    
    @PostMapping("/process-payment-by-preference/{preferenceId}")
    @Operation(summary = "Procesa un pago buscando por preference_id en Mercado Pago")
    @ApiResponse(responseCode = "200", description = "Pago procesado correctamente")
    @ApiResponse(responseCode = "404", description = "Pago no encontrado")
    public ResponseEntity<Map<String, Object>> processPaymentByPreference(@PathVariable String preferenceId) {
        try {
            log.info("Buscando pago por preference_id: {}", preferenceId);
            
            // Intentar obtener el pago desde la BD primero
            Optional<ps.utn.frc.tup.ManitasApp.models.Payment> existingPayment = 
                webhookService.getPaymentByPreferenceId(preferenceId);
            
            if (existingPayment.isPresent()) {
                ps.utn.frc.tup.ManitasApp.models.Payment p = existingPayment.get();
                Map<String, Object> response = new HashMap<>();
                response.put("success", true);
                response.put("paymentId", p.getMercadoPagoPaymentId());
                response.put("status", p.getStatus());
                response.put("externalReference", p.getExternalReference());
                response.put("source", "database");
                return ResponseEntity.ok(response);
            }
            
            // Si no está en BD, buscar en Mercado Pago
            // Por ahora retornamos que no lo encontramos y que se haga polling
            log.warn("Pago no encontrado en BD para preference: {}. Retornando para polling.", preferenceId);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", false);
            response.put("message", "Payment not yet processed. Keep polling.");
            response.put("preferenceId", preferenceId);
            
            return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
            
        } catch (Exception e) {
            log.error("Error procesando pago por preference: {}", preferenceId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error processing payment", "message", e.getMessage()));
        }
    }
    
    @PostMapping("/process-payment/{paymentId}")
    @Operation(summary = "Procesa un pago manualmente consultando a Mercado Pago")
    @ApiResponse(responseCode = "200", description = "Pago procesado correctamente")
    @ApiResponse(responseCode = "404", description = "Pago no encontrado en Mercado Pago")
    public ResponseEntity<Map<String, Object>> processPayment(@PathVariable Long paymentId) {
        try {
            log.info("Procesando pago manualmente: {}", paymentId);
            
            // Obtener pago desde Mercado Pago
            Payment mpPayment = mercadoPagoService.obtenerPago(paymentId);
            
            if (mpPayment == null) {
                return ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(Map.of("error", "Payment not found in MercadoPago", "paymentId", paymentId));
            }
            
            // Crear notificación simulada para procesarla
            WebhookNotificationDTO notification = new WebhookNotificationDTO();
            notification.setType("payment");
            notification.setAction("payment.created");
            WebhookNotificationDTO.WebhookDataDTO data = new WebhookNotificationDTO.WebhookDataDTO();
            data.setId(paymentId.toString());
            notification.setData(data);
            
            // Procesar con el webhook service
            webhookService.processWebhookNotification(notification);
            
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("paymentId", paymentId);
            response.put("status", mpPayment.getStatus());
            response.put("externalReference", mpPayment.getExternalReference());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            log.error("Error procesando pago manualmente: {}", paymentId, e);
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Error processing payment", "message", e.getMessage()));
        }
    }
}
