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

    @Value("${mercadopago.auto.return:approved}")
    private String autoReturn;

    @Value("${mercadopago.notification.url:}")
    private String notificationUrl;

    @PostConstruct
    public void init() {
        if (accessToken != null && !accessToken.isBlank() && !"TU_ACCESS_TOKEN".equalsIgnoreCase(accessToken)) {
            MercadoPagoConfig.setAccessToken(accessToken);
        } else {
            log.warn("Mercado Pago access token no configurado o inválido. Endpoints reales devolverán 400.");
        }
    }

    public Preference crearPreferencia(CreatePreferenceRequest request) {
        // Validaciones de configuración
        if (accessToken == null || accessToken.isBlank() || "TU_ACCESS_TOKEN".equalsIgnoreCase(accessToken)) {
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

        PreferenceBackUrlsRequest backUrls = PreferenceBackUrlsRequest.builder()
                .success(backUrlSuccess)
                .failure(backUrlFailure)
                .pending(backUrlPending)
                .build();

        PreferenceRequest.PreferenceRequestBuilder builder = PreferenceRequest.builder()
                .items(items)
                .backUrls(backUrls)
                .autoReturn(autoReturn)
                .externalReference(request.getReferenciaExterna())
                .binaryMode(true);

        if (notificationUrl != null && !notificationUrl.isBlank()) {
            builder.notificationUrl(notificationUrl);
        }

        PreferenceRequest preference = builder.build();

        try {
            return client.create(preference);
        } catch (MPApiException | MPException e) {
            log.error("Error de Mercado Pago al crear preferencia: {}", e.getMessage());
            // Tratar los errores del proveedor como indisponibilidad para no devolver 502 genérico
            throw new IllegalStateException("No se pudo crear la preferencia en Mercado Pago: " + e.getMessage(), e);
        } catch (Exception e) {
            log.error("Error inesperado al crear preferencia", e);
            throw new IllegalStateException("Error inesperado creando preferencia", e);
        }
    }

    public Payment obtenerPago(Long paymentId) {
        try {
            PaymentClient client = new PaymentClient();
            return client.get(paymentId);
        } catch (Exception e) {
            throw new RuntimeException("Error al obtener pago", e);
        }
    }
}
