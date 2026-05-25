package co.udes.microinternships.infrastructure.persistence.repository;

import co.udes.microinternships.infrastructure.persistence.entity.ApplicationJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ApplicationJpaRepository extends JpaRepository<ApplicationJpaEntity, UUID> {
    boolean existsByTaskIdAndStudentId(UUID taskId, UUID studentId);
    List<ApplicationJpaEntity> findByTaskId(UUID taskId);
    List<ApplicationJpaEntity> findByStudentId(UUID studentId);
}
