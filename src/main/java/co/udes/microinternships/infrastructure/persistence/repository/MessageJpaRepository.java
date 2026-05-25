package co.udes.microinternships.infrastructure.persistence.repository;

import co.udes.microinternships.infrastructure.persistence.entity.MessageJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MessageJpaRepository extends JpaRepository<MessageJpaEntity, UUID> {
    List<MessageJpaEntity> findByTaskIdOrderBySentAtAsc(UUID taskId);
}
