package ps.utn.frc.tup.ManitasApp.services.MercadoPago;

import com.mercadopago.resources.payment.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ps.utn.frc.tup.ManitasApp.dtos.MercadoPago.WebhookNotificationDTO;
import ps.utn.frc.tup.ManitasApp.repositories.PaymentRepository;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.Optional;

@Service
public class WebhookService {
    
    private static final Logger log = LoggerFactory.getLogger(WebhookService.class);
    
    @Autowired
    private PaymentRepository paymentRepository;
    
    @Autowired
    private MercadoPagoService mercadoPagoService;
    
    /**
     * Procesa la notificación del webhook de Mercado Pago
     */
    @Transactional
    public void processWebhookNotification(WebhookNotificationDTO notification) {
        log.info("Webhook recibido - type={}, action={}, data.id={}",
                notification.getType(),
                notification.getAction(),
                notification.getData() != null ? notification.getData().getId() : "null");

        try {
            // 🧩 CASO 1: Notificación de pago
            if ("payment".equalsIgnoreCase(notification.getType())) {
                Long paymentId = Long.parseLong(notification.getData().getId());
                log.info("📦 Procesando pago directo con ID {}", paymentId);

                Payment mpPayment = mercadoPagoService.obtenerPago(paymentId);
                log.info("✅ Pago obtenido: id={}, status={}", mpPayment.getId(), mpPayment.getStatus());

                // Guardar o actualizar
                Optional<ps.utn.frc.tup.ManitasApp.models.Payment> existingPayment =
                        paymentRepository.findByMercadoPagoPaymentId(paymentId);

                if (existingPayment.isPresent()) {
                    updateExistingPayment(existingPayment.get(), mpPayment);
                } else {
                    createNewPayment(mpPayment);
                }

                if ("approved".equalsIgnoreCase(mpPayment.getStatus())) {
                    handleApprovedPayment(mpPayment);
                } else if ("rejected".equalsIgnoreCase(mpPayment.getStatus())) {
                    handleRejectedPayment(mpPayment);
                }
            }

            // 🧩 CASO 2: Notificación de orden (merchant_order)
            else if ("merchant_order".equalsIgnoreCase(notification.getType())) {
                log.info("🧾 Notificación de orden recibida, ID: {}", notification.getData().getId());
                // Las órdenes generalmente generan notificaciones de pago también
                // Por ahora solo registramos que se recibió
                log.info("✅ Notificación de orden procesada (el pago asociado llegará por separado)");
            }

            else {
                log.warn("⚠️ Notificación ignorada - tipo desconocido: {}", notification.getType());
            }

        } catch (Exception e) {
            log.error("💥 Error procesando webhook notification", e);
            throw new RuntimeException("Error procesando webhook", e);
        }
    }


    /**
     * Crea un nuevo registro de pago en la base de datos
     */
    private void createNewPayment(Payment mpPayment) {
        ps.utn.frc.tup.ManitasApp.models.Payment payment = ps.utn.frc.tup.ManitasApp.models.Payment.builder()
                .mercadoPagoPaymentId(mpPayment.getId())
                .preferenceId(mpPayment.getAdditionalInfo() != null && 
                             mpPayment.getAdditionalInfo().getItems() != null ? 
                             mpPayment.getAdditionalInfo().getItems().get(0).getId() : null)
                .externalReference(mpPayment.getExternalReference())
                .status(mpPayment.getStatus())
                .statusDetail(mpPayment.getStatusDetail())
                .paymentType(mpPayment.getPaymentTypeId())
                .paymentMethodId(mpPayment.getPaymentMethodId())
                .transactionAmount(mpPayment.getTransactionAmount())
                .currencyId(mpPayment.getCurrencyId())
                .payerEmail(mpPayment.getPayer() != null ? mpPayment.getPayer().getEmail() : null)
                .payerFirstName(mpPayment.getPayer() != null ? mpPayment.getPayer().getFirstName() : null)
                .payerLastName(mpPayment.getPayer() != null ? mpPayment.getPayer().getLastName() : null)
                .merchantOrderId(mpPayment.getOrder() != null ? mpPayment.getOrder().getId() : null)
                .dateCreated(mpPayment.getDateCreated() != null ? 
                           mpPayment.getDateCreated().toInstant()
                                   .atZone(ZoneId.systemDefault())
                                   .toLocalDateTime() : null)
                .dateApproved(mpPayment.getDateApproved() != null ? 
                            mpPayment.getDateApproved().toInstant()
                                    .atZone(ZoneId.systemDefault())
                                    .toLocalDateTime() : null)
                .webhookReceivedAt(LocalDateTime.now())
                .processed(false)
                .build();
        
        paymentRepository.save(payment);
    }
    
    /**
     * Actualiza un pago existente con nueva información
     */
    private void updateExistingPayment(ps.utn.frc.tup.ManitasApp.models.Payment payment, Payment mpPayment) {
        payment.setStatus(mpPayment.getStatus());
        payment.setStatusDetail(mpPayment.getStatusDetail());
        payment.setPaymentType(mpPayment.getPaymentTypeId());
        payment.setPaymentMethodId(mpPayment.getPaymentMethodId());
        
        if (mpPayment.getDateApproved() != null && payment.getDateApproved() == null) {
            payment.setDateApproved(mpPayment.getDateApproved().toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime());
        }
        
        payment.setDateLastUpdated(LocalDateTime.now());
        
        paymentRepository.save(payment);
    }
    
    /**
     * Maneja la lógica cuando un pago es aprobado
     */
    private void handleApprovedPayment(Payment mpPayment) {
        log.info("Pago aprobado - External Reference: {}, Monto: {} {}", 
                 mpPayment.getExternalReference(), 
                 mpPayment.getTransactionAmount(), 
                 mpPayment.getCurrencyId());
        
        // Aquí puedes agregar lógica de negocio:
        // - Marcar servicio como pagado
        // - Enviar email de confirmación
        // - Actualizar estado del pedido
        // - Notificar al proveedor del servicio
        // Ejemplo:
        // if (mpPayment.getExternalReference() != null && mpPayment.getExternalReference().startsWith("PS-")) {
        //     Long providerServiceId = Long.parseLong(mpPayment.getExternalReference().substring(3));
        //     providerServiceService.markAsPaid(providerServiceId);
        // }
    }
    
    /**
     * Maneja la lógica cuando un pago es rechazado
     */
    private void handleRejectedPayment(Payment mpPayment) {
        log.info("Pago rechazado - External Reference: {}, Razón: {}", 
                 mpPayment.getExternalReference(), 
                 mpPayment.getStatusDetail());
        
        // Aquí puedes agregar lógica de negocio:
        // - Enviar email notificando el rechazo
        // - Sugerir método de pago alternativo
        // - Registrar intento fallido
    }
    
    /**
	 * Obtiene información de un pago por su external reference
	 * Si no existe en BD, lo busca en Mercado Pago y lo crea
	 */
	public Optional<ps.utn.frc.tup.ManitasApp.models.Payment> getPaymentByExternalReference(String externalReference) {
		// Buscar primero en la BD
		Optional<ps.utn.frc.tup.ManitasApp.models.Payment> existingPayment = 
			paymentRepository.findByExternalReference(externalReference).stream().findFirst();
		
		if (existingPayment.isPresent()) {
			return existingPayment;
		}
		
		// Si no está en BD, intentar buscarlo en Mercado Pago
		try {
			log.info("Pago no encontrado en BD, buscando en Mercado Pago por referencia: {}", externalReference);
			
			// Buscar pagos por external_reference en Mercado Pago
			// Nota: Esto requiere buscar todos los pagos recientes y filtrar
			// En producción, considera implementar búsqueda más específica
			
			// Por ahora, retornamos vacío y dejamos que el webhook lo procese
			log.warn("No se puede buscar en MP sin payment_id. Esperando webhook...");
			return Optional.empty();
			
		} catch (Exception e) {
			log.error("Error buscando pago en Mercado Pago", e);
			return Optional.empty();
		}
	}
    
    /**
     * Obtiene información de un pago por su preference ID
     */
    public Optional<ps.utn.frc.tup.ManitasApp.models.Payment> getPaymentByPreferenceId(String preferenceId) {
        return paymentRepository.findByPreferenceId(preferenceId);
    }
}
