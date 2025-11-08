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

    @Query("SELECT ps FROM ReviewsEntity ps WHERE ps.provider.id = :providerId")
    List<ReviewsEntity> findByproviderId(@Param("providerId") Long providerId);


    @Transactional
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query(value = """
      UPDATE reviews
         SET review = :review,
             stars  = :stars,
             active = :active
       WHERE id = :id
      """, nativeQuery = true)
    int updateServiceNative(@Param("id") Long id,
                            @Param("review") String review,
                            @Param("stars") Long stars,
                            @Param("active") Boolean active);
}
