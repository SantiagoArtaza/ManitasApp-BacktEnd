package ps.utn.frc.tup.ManitasApp.repositories.contracts;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ps.utn.frc.tup.ManitasApp.models.contracts.ServiceContractEntity;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ServiceContractRepository extends JpaRepository<ServiceContractEntity, Long> {
    List<ServiceContractEntity> findByCustomerId(Integer customer_id);

    List<ServiceContractEntity> findByProviderService_IdAndBookedDate(Long providerServiceId, LocalDate bookedDate);

    List<ServiceContractEntity> findByCustomerIdAndArchivedFalse(Integer customer_id);

    List<ServiceContractEntity> findTop1ByProviderService_IdAndCustomer_IdAndStatusOrderByCreatedAtDesc(
            Long providerServiceId, Integer customerId, String status);

    List<ServiceContractEntity> findByProviderService_Provider_IdAndArchivedFalse(Integer providerId);

    // Buscar por estado (para procesos de autocierre)
    List<ServiceContractEntity> findByStatusIgnoreCase(String status);

}
