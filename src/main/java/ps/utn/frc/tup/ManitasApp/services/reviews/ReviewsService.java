package ps.utn.frc.tup.ManitasApp.services.reviews;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import ps.utn.frc.tup.ManitasApp.dtos.UserServices.UserServicesDTO;
import ps.utn.frc.tup.ManitasApp.dtos.review.ReviewDto;
import ps.utn.frc.tup.ManitasApp.models.review.ReviewsEntity;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderServiceEntity;
import ps.utn.frc.tup.ManitasApp.repositories.reviews.ReviewsRepository;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewsService {

    private final ReviewsRepository repository; // <-- final para que Lombok genere el ctor

    @Transactional()
    public List<ReviewDto> findReviewByProviderId(Long id) {
        if (id == null) throw new IllegalArgumentException("providerId no puede ser null");

        List<ReviewsEntity> reviews = repository.findByProviderId(id);
        List<ReviewDto> reviewDtos = new ArrayList<>();
        for (ReviewsEntity e : reviews) {
            ReviewDto dto = ReviewDto.builder()
                    .id(e.getId())
                    .provider(e.getProvider())
                    .reviewer(e.getReviewer())
                    .review(e.getReview())
                    .stars(e.getStars())
                    .active(e.getActive())
                    .build();
            reviewDtos.add(dto);
        }
        return reviewDtos;
    }

    public List<ReviewDto> findReviewByServiceId(Long id) {
        if (id == null) throw new IllegalArgumentException("providerId no puede ser null");

        List<ReviewsEntity> reviews = repository.findByServiceId(id);

        List<ReviewDto> reviewDtoss = new ArrayList<>();
        for (ReviewsEntity e : reviews) {
            ReviewDto dto = ReviewDto.builder()
                    .id(e.getId())
                    .provider(e.getProvider())
                    .reviewer(e.getReviewer())
                    .service(e.getService().getId())
                    .review(e.getReview())
                    .stars(e.getStars())
                    .active(e.getActive())
                    .build();
            reviewDtoss.add(dto);
        }
        return reviewDtoss;
    }
}








