package co.udes.microinternships.infrastructure.persistence.repository;

import co.udes.microinternships.domain.model.task.TaskStatus;
import co.udes.microinternships.infrastructure.persistence.entity.TaskJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface TaskJpaRepository extends JpaRepository<TaskJpaEntity, UUID> {
    List<TaskJpaEntity> findByPublisherId(UUID publisherId);
    List<TaskJpaEntity> findByStatus(TaskStatus status);
    List<TaskJpaEntity> findByTitleContainingIgnoreCase(String term);
}
