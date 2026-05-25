package co.udes.microinternships.domain.port.out;

import co.udes.microinternships.domain.model.task.Task;
import co.udes.microinternships.domain.model.task.TaskStatus;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepositoryPort {
    Task save(Task task);
    Optional<Task> findById(UUID id);
    List<Task> findAll();
    List<Task> findByPublisher(UUID publisherId);
    List<Task> findByStatus(TaskStatus status);
    List<Task> searchByTitle(String term);
    void deleteById(UUID id);
}
