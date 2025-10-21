package ps.utn.frc.tup.ManitasApp.repositories.Services;

import org.springframework.data.jpa.repository.JpaRepository;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderServiceEntity;

public interface ProviderServiceRepository extends JpaRepository<ProviderServiceEntity,Long> {
}
