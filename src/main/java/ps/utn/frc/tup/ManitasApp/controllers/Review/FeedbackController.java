package ps.utn.frc.tup.ManitasApp.controllers.Review;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ps.utn.frc.tup.ManitasApp.dtos.review.FeedbackRequestDto;
import ps.utn.frc.tup.ManitasApp.models.review.FeedbackEntity;
import ps.utn.frc.tup.ManitasApp.services.reviews.FeedbackService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/feedback")
@CrossOrigin("*")
@RequiredArgsConstructor
public class FeedbackController {
    private final FeedbackService feedbackService;

    @PostMapping
    public ResponseEntity<Map<String,String>> sendFeedback(@RequestBody FeedbackRequestDto request) {
        feedbackService.saveFeedback(request);
        return ResponseEntity.ok(Map.of("message", "Feedback recibido"));
    }

    @GetMapping
    public ResponseEntity<List<FeedbackEntity>> getAll() {
        return ResponseEntity.ok(feedbackService.getAll());
    }
}
