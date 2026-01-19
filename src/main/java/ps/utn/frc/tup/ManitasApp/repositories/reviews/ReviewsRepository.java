package ps.utn.frc.tup.ManitasApp.repositories.reviews;

import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import ps.utn.frc.tup.ManitasApp.models.review.ReviewsEntity;

import java.util.List;
@Repository
public interface ReviewsRepository extends JpaRepository<ReviewsEntity, Long> {

    @Query("SELECT r FROM ReviewsEntity r LEFT JOIN FETCH r.provider LEFT JOIN FETCH r.reviewer LEFT JOIN FETCH r.service WHERE r.provider.id = :providerId")
    List<ReviewsEntity> findByProviderId(@Param("providerId") Long providerId);


    @Query("SELECT r FROM ReviewsEntity r LEFT JOIN FETCH r.provider LEFT JOIN FETCH r.reviewer LEFT JOIN FETCH r.service WHERE r.service.id = :serviceId")
    List<ReviewsEntity> findByServiceId(@Param("serviceId") Long serviceId);
    
    @Query("SELECT r FROM ReviewsEntity r LEFT JOIN FETCH r.provider LEFT JOIN FETCH r.reviewer LEFT JOIN FETCH r.service")
    List<ReviewsEntity> findAllWithDetails();

    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
      UPDATE reviews
         SET 
             provider=:provider,
             reviewer=:reviewer,
             service=:service,
             review = :review,
             stars  = :stars,
             active = :active
       WHERE id = :id
      """, nativeQuery = true)
    int updateServiceNative(@Param("id") Long id,
                            @Param("provider")String provider,
                            @Param("reviewer")String reviewer,
                            @Param("service")String service,
                            @Param("review") String review,
                            @Param("stars") Long stars,
                            @Param("active") Boolean active
                           );

}
