package ps.utn.frc.tup.ManitasApp.repositories.userService;
import jakarta.transaction.Transactional;
import org.apache.coyote.Response;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import ps.utn.frc.tup.ManitasApp.dtos.User.response.UserResponse;
import ps.utn.frc.tup.ManitasApp.models.auth.Role;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.models.service.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface UserServiceRepository extends JpaRepository<ProviderServiceEntity, Long> {
    @Query("SELECT ps FROM ProviderServiceEntity ps WHERE ps.subcategory.id = :subcategoryId")
    List<ProviderServiceEntity> findBySubcategoryId(@Param("subcategoryId") Long subcategoryId);

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
      UPDATE provider_service
         SET subcategory_id = :subcategoryId,
             title          = :title,
             tarifa         = :tarifa,
             price          = :price,
             modalidad      = :modalidad,
             location_id    = :locationId,
             description    = :description,
             archive        = :archive,
             active         = :active
       WHERE id = :id
      """, nativeQuery = true)
    int updateServiceNative(@Param("id") Long id,
                            @Param("subcategoryId") Long subcategoryId,
                            @Param("title") String title,
                            @Param("tarifa") String tarifa,
                            @Param("price") BigDecimal price,
                            @Param("modalidad") String modalidad,
                            @Param("locationId") Long locationId,
                            @Param("description") String description,
                            @Param("archive") String archive,
                            @Param("active") Boolean active);
}





