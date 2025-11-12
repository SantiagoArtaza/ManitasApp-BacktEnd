package ps.utn.frc.tup.ManitasApp.services.MercadoPago;

import com.mercadopago.resources.payment.Payment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ps.utn.frc.tup.ManitasApp.dtos.MercadoPago.WebhookNotificationDTO;
import ps.utn.frc.tup.ManitasApp.repositories.PaymentRepository;
import ps.utn.frc.tup.ManitasApp.repositories.contracts.ServiceContractRepository;
import ps.utn.frc.tup.ManitasApp.models.contracts.ServiceContractEntity;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;
import ps.utn.frc.tup.ManitasApp.services.notifications.NotificationsService;
import ps.utn.frc.tup.ManitasApp.models.notifications.Notification;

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
    
    @Autowired
    private ServiceContractRepository contractRepository;
    
    @Autowired
    private UserRepository userRepository;
    @Autowired
    private NotificationsService notificationsService;
    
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
        Long contractId = parseContractId(mpPayment.getExternalReference());
        Long providerServiceId = parseProviderServiceId(mpPayment.getExternalReference());

        ps.utn.frc.tup.ManitasApp.models.Payment payment = ps.utn.frc.tup.ManitasApp.models.Payment.builder()
                .mercadoPagoPaymentId(mpPayment.getId())
                .preferenceId(mpPayment.getAdditionalInfo() != null && 
                             mpPayment.getAdditionalInfo().getItems() != null ? 
                             mpPayment.getAdditionalInfo().getItems().get(0).getId() : null)
                .externalReference(mpPayment.getExternalReference())
                .contractId(contractId)
                .providerServiceId(providerServiceId)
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
        // Completar enlaces si están vacíos
        if (payment.getContractId() == null) {
            payment.setContractId(parseContractId(mpPayment.getExternalReference()));
        }
        if (payment.getProviderServiceId() == null) {
            payment.setProviderServiceId(parseProviderServiceId(mpPayment.getExternalReference()));
        }
        
        if (mpPayment.getDateApproved() != null && payment.getDateApproved() == null) {
            payment.setDateApproved(mpPayment.getDateApproved().toInstant()
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime());
        }
        
        payment.setDateLastUpdated(LocalDateTime.now());
        
        paymentRepository.save(payment);
    }

    private Long parseContractId(String externalRef) {
        try {
            if (externalRef == null) return null;
            // Formatos soportados: "CT-123", "CT-123|PS-456"
            for (String part : externalRef.split("\\|")) {
                part = part.trim();
                if (part.startsWith("CT-")) {
                    return Long.parseLong(part.substring(3));
                }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    private Long parseProviderServiceId(String externalRef) {
        try {
            if (externalRef == null) return null;
            for (String part : externalRef.split("\\|")) {
                part = part.trim();
                if (part.startsWith("PS-")) {
                    return Long.parseLong(part.substring(3));
                }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }
    
    /**
     * Maneja la lógica cuando un pago es aprobado
     */
    private void handleApprovedPayment(Payment mpPayment) {
        log.info("Pago aprobado - External Reference: {}, Monto: {} {}", 
                 mpPayment.getExternalReference(), 
                 mpPayment.getTransactionAmount(), 
                 mpPayment.getCurrencyId());
        
        // Vincular contrato si viene en external_reference como CT-<id>
        try {
            Long contractId = parseContractId(mpPayment.getExternalReference());
            if (contractId != null) {
                contractRepository.findById(contractId).ifPresent(contract -> {
                    // Si el contrato no está cancelado, pasarlo a CONFIRMADO
                    if (!"CANCELADO".equalsIgnoreCase(contract.getStatus())) {
                        contract.setStatus("CONFIRMADO");
                        // Guardar referencia de pago si no estaba
                        if (contract.getPaymentReference() == null || contract.getPaymentReference().isBlank()) {
                            contract.setPaymentReference(mpPayment.getExternalReference());
                        }
                        contractRepository.save(contract);
                        log.info("Contrato {} marcado como CONFIRMADO por pago {}", contractId, mpPayment.getId());

                        // Notificaciones: cliente (payment_made) y prestador (payment_received)
                        try {
                            String serviceTitle = contract.getProviderService() != null ? contract.getProviderService().getTitle() : "Servicio";
                            String customerUsername = contract.getCustomer() != null ? contract.getCustomer().getUsername() : null;
                            String providerUsername = contract.getProviderService() != null && contract.getProviderService().getProvider() != null
                                    ? contract.getProviderService().getProvider().getUsername() : null;

                            if (customerUsername != null) {
                                notificationsService.create(
                                        customerUsername,
                                        "payment_made",
                                        "Pago realizado",
                                        "Abonaste el servicio: " + serviceTitle,
                                        "client",
                                        mpPayment.getExternalReference()
                                );
                            }
                            if (providerUsername != null) {
                                notificationsService.create(
                                        providerUsername,
                                        "payment_received",
                                        "Pago acreditado",
                                        "Te acreditaron: " + serviceTitle,
                                        "provider",
                                        mpPayment.getExternalReference()
                                );
                            }
                        } catch (Exception ex) {
                            log.warn("No se pudieron crear notificaciones de pago aprobado", ex);
                        }
                    }
                });
            } else {
                // Fallback: intentar vincular por ProviderService y payerEmail -> cliente, buscando contrato PENDIENTE más reciente
                Long psId = parseProviderServiceId(mpPayment.getExternalReference());
                String email = (mpPayment.getPayer() != null) ? mpPayment.getPayer().getEmail() : null;
                if (psId != null && email != null) {
                    userRepository.findByEmail(email).ifPresent(customer -> {
                        var list = contractRepository.findTop1ByProviderService_IdAndCustomer_IdAndStatusOrderByCreatedAtDesc(
                                psId, customer.getId(), "PENDIENTE");
                        if (!list.isEmpty()) {
                            ServiceContractEntity contract = list.get(0);
                            contract.setStatus("CONFIRMADO");
                            if (contract.getPaymentReference() == null || contract.getPaymentReference().isBlank()) {
                                contract.setPaymentReference(mpPayment.getExternalReference());
                            }
                            contractRepository.save(contract);
                            log.info("Contrato {} (fallback) marcado como CONFIRMADO por pago {}", contract.getId(), mpPayment.getId());
                        }
                    });
                }
            }
        } catch (Exception e) {
            log.error("No se pudo actualizar contrato desde pago aprobado", e);
        }
    }
    
    /**
     * Maneja la lógica cuando un pago es rechazado
     */
    private void handleRejectedPayment(Payment mpPayment) {
        log.info("Pago rechazado - External Reference: {}, Razón: {}", 
                 mpPayment.getExternalReference(), 
                 mpPayment.getStatusDetail());
        try {
            Long contractId = parseContractId(mpPayment.getExternalReference());
            if (contractId != null) {
                contractRepository.findById(contractId).ifPresent(contract -> {
                    String serviceTitle = contract.getProviderService() != null ? contract.getProviderService().getTitle() : "Servicio";
                    String customerUsername = contract.getCustomer() != null ? contract.getCustomer().getUsername() : null;
                    String providerUsername = contract.getProviderService() != null && contract.getProviderService().getProvider() != null
                            ? contract.getProviderService().getProvider().getUsername() : null;

                    if (customerUsername != null) {
                        notificationsService.create(
                                customerUsername,
                                "payment_canceled",
                                "Pago rechazado",
                                "Tu pago fue rechazado para: " + serviceTitle,
                                "client",
                                mpPayment.getStatusDetail()
                        );
                    }
                    if (providerUsername != null) {
                        notificationsService.create(
                                providerUsername,
                                "payment_canceled",
                                "Pago rechazado del cliente",
                                "El pago del cliente fue rechazado: " + serviceTitle,
                                "provider",
                                mpPayment.getStatusDetail()
                        );
                    }
                });
            }
        } catch (Exception e) {
            log.warn("No se pudieron crear notificaciones de pago rechazado", e);
        }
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
