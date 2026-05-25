package co.udes.microinternships.shared.mapper;

import co.udes.microinternships.domain.model.task.Task;
import co.udes.microinternships.shared.dto.TaskDto;
import org.springframework.stereotype.Component;

@Component
public class TaskMapper {

    public TaskDto toDto(Task t) {
        return new TaskDto(
                t.getId(), t.getTitle(), t.getDescription(), t.getCategory(),
                t.getBudget().amount(), t.getBudget().currency(),
                t.getDeadline(), t.getModality(), t.getStatus(),
                t.getPublisherId(), t.getPublicationDate()
        );
    }
}
