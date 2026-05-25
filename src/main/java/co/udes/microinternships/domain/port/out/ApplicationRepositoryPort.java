package co.udes.microinternships.domain.port.out;

import co.udes.microinternships.domain.model.application.Application;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ApplicationRepositoryPort {
    Application save(Application application);
    Optional<Application> findById(UUID id);
    boolean existsByTaskAndStudent(UUID taskId, UUID studentId);
    List<Application> findByTask(UUID taskId);
    List<Application> findByStudent(UUID studentId);
    void deleteById(UUID id);
}
