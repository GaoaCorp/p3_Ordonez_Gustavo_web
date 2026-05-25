package co.udes.microinternships.infrastructure.persistence.repository;

import co.udes.microinternships.infrastructure.persistence.entity.ReviewJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ReviewJpaRepository extends JpaRepository<ReviewJpaEntity, UUID> {
    List<ReviewJpaEntity> findByTaskId(UUID taskId);
    List<ReviewJpaEntity> findByReceiverId(UUID receiverId);
}
