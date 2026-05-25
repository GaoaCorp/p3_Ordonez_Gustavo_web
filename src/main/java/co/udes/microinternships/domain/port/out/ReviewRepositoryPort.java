package co.udes.microinternships.domain.port.out;

import co.udes.microinternships.domain.model.review.Review;

import java.util.List;
import java.util.UUID;

public interface ReviewRepositoryPort {
    Review save(Review review);
    List<Review> findByTask(UUID taskId);
    List<Review> findByReceiver(UUID receiverId);
}
