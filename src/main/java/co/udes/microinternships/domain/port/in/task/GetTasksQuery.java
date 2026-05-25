package co.udes.microinternships.domain.port.in.task;

import co.udes.microinternships.domain.model.task.Task;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GetTasksQuery {
    List<Task> all();
    Optional<Task> byId(UUID id);
    List<Task> byPublisher(UUID publisherId);
    List<Task> search(String term);
}
