package ps.utn.frc.tup.ManitasApp.controllers.Review;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ps.utn.frc.tup.ManitasApp.dtos.review.ReviewDto;
import ps.utn.frc.tup.ManitasApp.dtos.review.ReviewDtoApi;
import ps.utn.frc.tup.ManitasApp.models.auth.User;
import ps.utn.frc.tup.ManitasApp.models.review.ReviewsEntity;
import ps.utn.frc.tup.ManitasApp.models.service.ProviderServiceEntity;
import ps.utn.frc.tup.ManitasApp.repositories.User.UserRepository;
import ps.utn.frc.tup.ManitasApp.repositories.reviews.ReviewsRepository;
import ps.utn.frc.tup.ManitasApp.repositories.userService.UserServiceRepository;
import ps.utn.frc.tup.ManitasApp.services.reviews.ReviewsService;
import ps.utn.frc.tup.ManitasApp.services.notifications.NotificationsService;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/v1/reviews")
@Slf4j
public class ReviewController {

    private final UserRepository userRepository;
    private final ReviewsRepository reviewsRepository;
    private final ReviewsService reviewsService;
    private final UserServiceRepository userServiceRepository;
    private final NotificationsService notificationsService;

    @jakarta.annotation.PostConstruct
    void check() {
        log.debug("Repositories initialized - userRepository: {}, reviewsRepository: {}", 
                userRepository != null, reviewsRepository != null);
    }

    @PutMapping
    @Transactional
    public ResponseEntity<ReviewsEntity> upsertReview(@RequestBody ReviewDtoApi request) {
        User provider = userRepository.findByUsername(request.getProvider())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider no encontrado"));
        User reviewer = userRepository.findByUsername(request.getReviewer())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Reviewer no encontrado"));
        ProviderServiceEntity providerServiceEntity = userServiceRepository.findById(request.getService())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Provider no encontrado"));



        boolean isCreate = (request.getId() == null || request.getId() == 0);

        ReviewsEntity entity = isCreate
                ? ReviewsEntity.builder()
                .provider(provider)
                .reviewer(reviewer)
                .service(providerServiceEntity)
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

        // Notificar al prestador cuando recibe una reseña (solo creación)
        try {
            if (isCreate && provider != null) {
                String providerUsername = provider.getUsername();
                String reviewerUsername = reviewer != null ? reviewer.getUsername() : "Un cliente";
                String serviceTitle = providerServiceEntity != null ? providerServiceEntity.getTitle() : "tu servicio";
                notificationsService.create(
                        providerUsername,
                        "new_review",
                        "Nueva reseña",
                        reviewerUsername + " opinó sobre " + serviceTitle,
                        "provider",
                        String.valueOf(saved.getId())
                );
            }
        } catch (Exception ignored) {}

        return new ResponseEntity<>(saved, isCreate ? HttpStatus.CREATED : HttpStatus.OK);
    }
    @GetMapping
    public ResponseEntity<List<ReviewsEntity>> getAllReviews() {
        List<ReviewsEntity> reviews = reviewsRepository.findAll()

                .stream()
                .filter(ReviewsEntity::getActive)  // opcional: solo activas
                .toList();
        log.debug("Retrieved {} active reviews", reviews.size());
        return ResponseEntity.ok(reviews);
    }

    @GetMapping(value = "getbyidprovider/{providerId}")
    public ResponseEntity<List<ReviewDto>> getAllReviewsByProvider(@PathVariable Long providerId) {

        List<ReviewDto> reviews = reviewsService.findReviewByProviderId(providerId)
                .stream()// opcional: solo activas
                .toList();
        log.debug("Retrieved {} reviews for provider {}", reviews.size(), providerId);
        return ResponseEntity.ok(reviews);


    }
    @GetMapping(value = "getbyidservice/{serviceId}")
    public ResponseEntity<List<ReviewDto>> getAllReviewsByservice(@PathVariable Long serviceId) {

        List<ReviewDto> reviews = reviewsService.findReviewByServiceId(serviceId)
                .stream()// opcional: solo activas
                .toList();
        log.debug("Retrieved {} reviews for service {}", reviews.size(), serviceId);
        return ResponseEntity.ok(reviews);


    }
}
