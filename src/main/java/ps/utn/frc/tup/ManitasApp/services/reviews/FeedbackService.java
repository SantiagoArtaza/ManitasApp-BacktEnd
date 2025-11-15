package ps.utn.frc.tup.ManitasApp.services.reviews;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import ps.utn.frc.tup.ManitasApp.dtos.review.FeedbackRequestDto;
import ps.utn.frc.tup.ManitasApp.models.review.FeedbackEntity;
import ps.utn.frc.tup.ManitasApp.repositories.reviews.FeedbackRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FeedbackService {
    private final FeedbackRepository feedbackRepository;

    public void saveFeedback(FeedbackRequestDto request) {
        FeedbackEntity fb = new FeedbackEntity();
        fb.setRating(request.getRating());
        fb.setMessage(request.getMessage());
        fb.setEmail(request.getEmail());

        feedbackRepository.save(fb);
    }

    public List<FeedbackEntity> getAll() {
        return feedbackRepository.findAll(Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}
