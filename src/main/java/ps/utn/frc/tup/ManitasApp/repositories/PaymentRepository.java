package ps.utn.frc.tup.ManitasApp.repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ps.utn.frc.tup.ManitasApp.models.Payment;

import java.util.List;
import java.util.Optional;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {
    
    Optional<Payment> findByMercadoPagoPaymentId(Long mercadoPagoPaymentId);
    
    Optional<Payment> findByPreferenceId(String preferenceId);
    
    List<Payment> findByExternalReference(String externalReference);
    
    List<Payment> findByStatus(String status);
    
    Optional<Payment> findByExternalReferenceAndStatus(String externalReference, String status);
    
    boolean existsByMercadoPagoPaymentId(Long mercadoPagoPaymentId);

    List<Payment> findByContractId(Long contractId);

    List<Payment> findByProviderServiceId(Long providerServiceId);
}
