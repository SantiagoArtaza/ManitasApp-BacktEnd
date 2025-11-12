package ps.utn.frc.tup.ManitasApp.models;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "payments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Payment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "mercadopago_payment_id", unique = true)
    private Long mercadoPagoPaymentId;
    
    @Column(name = "preference_id")
    private String preferenceId;
    
    @Column(name = "external_reference")
    private String externalReference;

    // Enlace al contrato del dominio (cuando external_reference contiene CT-<id>)
    @Column(name = "contract_id")
    private Long contractId;

    // Enlace al ProviderService (cuando external_reference contiene PS-<id>)
    @Column(name = "provider_service_id")
    private Long providerServiceId;
    
    @Column(name = "status", nullable = false)
    private String status; // approved, rejected, pending, in_process, cancelled
    
    @Column(name = "status_detail")
    private String statusDetail;
    
    @Column(name = "payment_type")
    private String paymentType; // credit_card, debit_card, account_money, etc.
    
    @Column(name = "payment_method_id")
    private String paymentMethodId; // visa, master, rapipago, etc.
    
    @Column(name = "transaction_amount", precision = 10, scale = 2)
    private BigDecimal transactionAmount;
    
    @Column(name = "currency_id")
    private String currencyId;
    
    @Column(name = "payer_email")
    private String payerEmail;
    
    @Column(name = "payer_first_name")
    private String payerFirstName;
    
    @Column(name = "payer_last_name")
    private String payerLastName;
    
    @Column(name = "merchant_order_id")
    private Long merchantOrderId;
    
    @Column(name = "date_created")
    private LocalDateTime dateCreated;
    
    @Column(name = "date_approved")
    private LocalDateTime dateApproved;
    
    @Column(name = "date_last_updated")
    private LocalDateTime dateLastUpdated;
    
    @Column(name = "webhook_received_at")
    private LocalDateTime webhookReceivedAt;
    
    @Column(name = "processed")
    private Boolean processed = false;
    
    @Column(name = "processing_notes", length = 1000)
    private String processingNotes;
    
    @PrePersist
    protected void onCreate() {
        if (webhookReceivedAt == null) {
            webhookReceivedAt = LocalDateTime.now();
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        dateLastUpdated = LocalDateTime.now();
    }
}
