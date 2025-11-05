package ps.utn.frc.tup.ManitasApp.repositories.contracts;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import ps.utn.frc.tup.ManitasApp.models.contracts.ServiceContractEntity;

import java.util.List;

@Repository
public interface ServiceContractRepository extends JpaRepository<ServiceContractEntity, Long> {
    List<ServiceContractEntity> findByProviderService_Id(Long providerServiceId);
}

