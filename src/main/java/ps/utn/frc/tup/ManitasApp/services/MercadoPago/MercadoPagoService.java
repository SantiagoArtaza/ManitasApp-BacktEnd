package ps.utn.frc.tup.ManitasApp.services.MercadoPago;

import com.mercadopago.MercadoPagoConfig;
import com.mercadopago.client.payment.PaymentClient;
import com.mercadopago.client.preference.PreferenceBackUrlsRequest;
import com.mercadopago.client.preference.PreferenceClient;
import com.mercadopago.client.preference.PreferenceItemRequest;
import com.mercadopago.client.preference.PreferenceRequest;
import com.mercadopago.exceptions.MPApiException;
import com.mercadopago.exceptions.MPException;
import com.mercadopago.resources.payment.Payment;
import com.mercadopago.resources.preference.Preference;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import ps.utn.frc.tup.ManitasApp.dtos.MercadoPago.CreatePreferenceRequest;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class MercadoPagoService {
    private static final Logger log = LoggerFactory.getLogger(MercadoPagoService.class);
    @Value("${mercadopago.access.token:}")
    private String accessToken;

    @Value("${mercadopago.backurl.success}")
    private String backUrlSuccess;

    @Value("${mercadopago.backurl.failure}")
    private String backUrlFailure;

    @Value("${mercadopago.backurl.pending}")
    private String backUrlPending;

    @Value("${mercadopago.auto.return:}")
    private String autoReturn;

    @Value("${mercadopago.notification.url:}")
    private String notificationUrl;

	@PostConstruct
	public void init() {
		if (accessToken != null && !accessToken.isBlank()) {
			MercadoPagoConfig.setAccessToken(accessToken);
			log.info("Mercado Pago configurado correctamente");
		} else {
			log.warn("Mercado Pago access token no configurado. Endpoints reales devolverán error.");
		}
		log.info("Back URLs configuradas:");
		log.info("  Success: {}", backUrlSuccess);
		log.info("  Failure: {}", backUrlFailure);
		log.info("  Pending: {}", backUrlPending);
		log.info("  AutoReturn: {}", autoReturn);
	}

    public Preference crearPreferencia(CreatePreferenceRequest request) {
        // Validaciones de configuración
        if (accessToken == null || accessToken.isBlank()) {
            throw new IllegalArgumentException("Configura mercadopago.access.token con un Access Token válido (sandbox o producción)");
        }
        if (backUrlSuccess == null || backUrlFailure == null || backUrlPending == null
                || backUrlSuccess.isBlank() || backUrlFailure.isBlank() || backUrlPending.isBlank()) {
            throw new IllegalArgumentException("Configura mercadopago.backurl.success/failure/pending con URLs válidas");
        }

        // Validaciones de request
        if (request == null) {
            throw new IllegalArgumentException("El cuerpo de la solicitud es requerido");
        }
        if (request.getTitulo() == null || request.getTitulo().isBlank()) {
            throw new IllegalArgumentException("El título es requerido");
        }
        if (request.getDescripcion() == null || request.getDescripcion().isBlank()) {
            throw new IllegalArgumentException("La descripción es requerida");
        }
        BigDecimal monto = request.getMonto();
        if (monto == null || monto.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("El monto debe ser mayor a 0");
        }

        // Generar referencia externa usando el providerServiceId si está presente
        String referenciaExterna = request.getReferenciaExterna();
        if (request.getProviderServiceId() != null) {
            String psRef = "PS-" + request.getProviderServiceId();
            referenciaExterna = (referenciaExterna != null && !referenciaExterna.isBlank())
                    ? (referenciaExterna + "|" + psRef)
                    : psRef;
        }

        PreferenceClient client = new PreferenceClient();

        List<PreferenceItemRequest> items = new ArrayList<>();
        PreferenceItemRequest item = PreferenceItemRequest.builder()
                .title(request.getTitulo())
                .description(request.getDescripcion())
                .quantity(1)
                .unitPrice(monto)
                .currencyId("ARS")
                .build();
        items.add(item);

		// Usar URLs hardcoded si las del .env no funcionan
		String successUrl = (backUrlSuccess != null && !backUrlSuccess.isBlank()) 
			? backUrlSuccess : "http://localhost:4200/dashboard/payment-success";
		String failureUrl = (backUrlFailure != null && !backUrlFailure.isBlank()) 
			? backUrlFailure : "http://localhost:4200/dashboard/payment-failure";
		String pendingUrl = (backUrlPending != null && !backUrlPending.isBlank()) 
			? backUrlPending : "http://localhost:4200/dashboard/payment-pending";
		
		log.info("Usando back_urls: success={}, failure={}, pending={}", successUrl, failureUrl, pendingUrl);
		
		PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
				.success(successUrl)
				.failure(failureUrl)
				.pending(pendingUrl)
				.build();

		PreferenceRequest.PreferenceRequestBuilder builder = PreferenceRequest.builder()
				.items(items)
				.backUrls(backUrls)
				.externalReference(referenciaExterna);
		
		// Solo agregar autoReturn si está configurado (requiere URLs públicas)
		// COMENTADO TEMPORALMENTE - autoReturn requiere URLs públicas y puede causar problemas en localhost
		// if (autoReturn != null && !autoReturn.isBlank()) {
		// 	builder.autoReturn(autoReturn);
		// }

        if (notificationUrl != null && !notificationUrl.isBlank()) {
            builder.notificationUrl(notificationUrl);
        }

        PreferenceRequest preference = builder.build();

        try {
            return client.create(preference);
        } catch (MPApiException e) {
            log.error("MPApiException - Status: {}, Message: {}", e.getStatusCode(), e.getMessage());
            if (e.getApiResponse() != null) {
                log.error("API Response Content: {}", e.getApiResponse().getContent());
                log.error("API Response Status Code: {}", e.getApiResponse().getStatusCode());
            }
            throw new IllegalStateException("Error de API de Mercado Pago [" + e.getStatusCode() + "]: " + e.getMessage(), e);
        } catch (MPException e) {
            log.error("MPException: {}", e.getMessage(), e);
            throw new IllegalStateException("Error de Mercado Pago: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error inesperado al crear preferencia", e);
            throw new IllegalStateException("Error inesperado creando preferencia: " + e.getMessage(), e);
        }
    }

    public Payment obtenerPago(Long paymentId) {

        try {
            log.info("Intentando obtener información del pago en Mercado Pago: {}", paymentId);

            PaymentClient paymentClient = new PaymentClient();
            Payment payment = paymentClient.get(paymentId);

            log.info("Pago obtenido correctamente: id={}, status={}, monto={}",
                    payment.getId(), payment.getStatus(), payment.getTransactionAmount());
            return payment;

        } catch (MPApiException e) {
            log.error("❌ Error al consultar pago {} en Mercado Pago. Respuesta API: {}",
                    paymentId, e.getApiResponse() != null ? e.getApiResponse().getContent() : "sin respuesta", e);
            throw new RuntimeException("Error al obtener pago", e);
        } catch (Exception e) {
            log.error("❌ Error inesperado al obtener pago {}", paymentId, e);
            throw new RuntimeException("Error al obtener pago", e);
        }
    }
}
