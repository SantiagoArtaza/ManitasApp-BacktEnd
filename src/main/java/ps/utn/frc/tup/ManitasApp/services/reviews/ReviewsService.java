package ps.utn.frc.tup.ManitasApp.services.reviews;

import lombok.RequiredArgsConstructor;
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
    ReviewsRepository repository;



    List<ReviewDto> findReviewByproviderId(Long id) {

        List<ReviewsEntity> Reviews= repository.findByproviderId(id);
        List<ReviewDto> reviewDtos = new ArrayList<>();
        for(ReviewsEntity reviewsEntity:Reviews){
            ReviewDto dto = ReviewDto.builder()
                    .id(reviewsEntity.getId())
                    .provider(reviewsEntity.getProvider())
                    .reviewer(reviewsEntity.getReviewer())
                    .review(reviewsEntity.getReview())
                    .stars(reviewsEntity.getStars())
                    .active(reviewsEntity.getActive())
                    .build();
            reviewDtos.add(dto);
        }
        return reviewDtos;
    }







}
