package ps.utn.frc.tup.ManitasApp.controllers.Review;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ps.utn.frc.tup.ManitasApp.dtos.review.ReviewDtoApi;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.models.review.ReviewsEntity;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;
import ps.utn.frc.tup.ManitasApp.repositories.reviews.ReviewsRepository;

import java.util.List;

@RestController
@RequestMapping("/api/v1/reviews")
public class ReviewController {

    private final UserRepository userRepository;
    private final ReviewsRepository reviewsRepository;

    public ReviewController(UserRepository userRepository, ReviewsRepository reviewsRepository) {
        this.userRepository = userRepository;
        this.reviewsRepository = reviewsRepository;
    }

    @jakarta.annotation.PostConstruct
    void check() {
        System.out.println(">>> userRepository bean = " + userRepository);
        System.out.println(">>> reviewsRepository bean = " + reviewsRepository);
    }

    @PutMapping
    @Transactional
    public ResponseEntity<ReviewsEntity> upsertReview(@RequestBody ReviewDtoApi request) {
        User provider = userRepository.findByUsername(request.getProvider())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider no encontrado"));
        User reviewer = userRepository.findByUsername(request.getReviewer())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reviewer no encontrado"));

        boolean isCreate = (request.getId() == null || request.getId() == 0);

        ReviewsEntity entity = isCreate
                ? ReviewsEntity.builder()
                .provider(provider)
                .reviewer(reviewer)
                .review(request.getReview())
                .stars(request.getStars())
                .active(Boolean.TRUE.equals(request.getActive()))
                .build()
                : reviewsRepository.findById(request.getId())
                .map(r -> {
                    r.setReview(request.getReview());
                    r.setStars(request.getStars());
                    r.setActive(Boolean.TRUE.equals(request.getActive()));
                    return r;
                })
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Review no encontrada"));

        ReviewsEntity saved = reviewsRepository.save(entity);
        return new ResponseEntity<>(saved, isCreate ? HttpStatus.CREATED : HttpStatus.OK);
    }
    @GetMapping
    public ResponseEntity<List<ReviewsEntity>> getAllReviews() {
        List<ReviewsEntity> reviews = reviewsRepository.findAll()
                .stream()
                .filter(ReviewsEntity::getActive)  // opcional: solo activas
                .toList();
        return ResponseEntity.ok(reviews);
    }

    @GetMapping(value = "getbyid/{providerId}")
    public ResponseEntity<List<ReviewsEntity>> getAllReviewsByProvider(@PathVariable Long providerId) {

        List<ReviewsEntity> reviews = reviewsRepository.findByproviderId(providerId)
                .stream()
                .filter(ReviewsEntity::getActive)  // opcional: solo activas
                .toList();
        return ResponseEntity.ok(reviews);


    }
}
