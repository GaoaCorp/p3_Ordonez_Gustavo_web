package co.udes.microinternships.domain.port.in.task;

import co.udes.microinternships.application.command.CreateTaskCommand;
import co.udes.microinternships.domain.model.task.Task;

public interface CreateTaskUseCase {
    Task execute(CreateTaskCommand command);
}
