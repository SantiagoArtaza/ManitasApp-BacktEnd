package ps.utn.frc.tup.ManitasApp.repositories.Services;

import org.springframework.data.jpa.repository.JpaRepository;
import ps.utn.frc.tup.ManitasApp.models.service.ServiceSubcategoryEntity;

import java.util.List;

public interface ServiceSubcategoryRepository extends JpaRepository<ServiceSubcategoryEntity, Long> {
    List<ServiceSubcategoryEntity> findByGeneralServiceId(Long generalServiceId);
}
