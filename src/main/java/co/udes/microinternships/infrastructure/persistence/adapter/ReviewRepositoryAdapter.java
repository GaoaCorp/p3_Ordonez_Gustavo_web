package co.udes.microinternships.infrastructure.persistence.adapter;

import co.udes.microinternships.domain.model.review.Review;
import co.udes.microinternships.domain.port.out.ReviewRepositoryPort;
import co.udes.microinternships.infrastructure.persistence.entity.ReviewJpaEntity;
import co.udes.microinternships.infrastructure.persistence.repository.ReviewJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class ReviewRepositoryAdapter implements ReviewRepositoryPort {

    private final ReviewJpaRepository jpa;

    public ReviewRepositoryAdapter(ReviewJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Review save(Review r) {
        ReviewJpaEntity e = r.getId() != null
                ? jpa.findById(r.getId()).orElse(new ReviewJpaEntity())
                : new ReviewJpaEntity();
        e.setTaskId(r.getTaskId());
        e.setSenderId(r.getSenderId());
        e.setReceiverId(r.getReceiverId());
        e.setScore(r.getScore());
        e.setComment(r.getComment());
        if (e.getReviewDate() == null) e.setReviewDate(r.getReviewDate());
        return toDomain(jpa.save(e));
    }

    @Override
    public List<Review> findByTask(UUID t) { return jpa.findByTaskId(t).stream().map(this::toDomain).toList(); }

    @Override
    public List<Review> findByReceiver(UUID r) { return jpa.findByReceiverId(r).stream().map(this::toDomain).toList(); }

    private Review toDomain(ReviewJpaEntity e) {
        return new Review(e.getId(), e.getTaskId(), e.getSenderId(), e.getReceiverId(),
                e.getScore(), e.getComment(), e.getReviewDate());
    }
}
