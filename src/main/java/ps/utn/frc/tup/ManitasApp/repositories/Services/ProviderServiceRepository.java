package ps.utn.frc.tup.ManitasApp.repositories.Services;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderServiceEntity;

import java.util.List;
import java.util.Optional;

public interface ProviderServiceRepository extends JpaRepository<ProviderServiceEntity,Long> {
    
    @Query("SELECT COUNT(ps) FROM ProviderServiceEntity ps WHERE ps.provider.id = :providerId")
    long countByProviderId(@Param("providerId") Integer providerId);

    @Query("SELECT ps FROM ProviderServiceEntity ps LEFT JOIN FETCH ps.provider LEFT JOIN FETCH ps.subcategory WHERE ps.id = :serviceId AND ps.provider.id = :providerId")
    Optional<ProviderServiceEntity> findByIdAndProviderId(@Param("serviceId") Long serviceId, @Param("providerId") Integer providerId);

    @Query("SELECT ps FROM ProviderServiceEntity ps LEFT JOIN FETCH ps.provider LEFT JOIN FETCH ps.subcategory WHERE ps.provider.id = :providerId")
    List<ProviderServiceEntity> findByProviderId(@Param("providerId") Integer providerId);
}
