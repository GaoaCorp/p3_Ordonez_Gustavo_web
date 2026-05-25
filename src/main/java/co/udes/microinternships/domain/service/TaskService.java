package co.udes.microinternships.domain.service;

import co.udes.microinternships.application.command.CreateTaskCommand;
import co.udes.microinternships.domain.model.task.Task;
import co.udes.microinternships.domain.port.in.task.CreateTaskUseCase;
import co.udes.microinternships.domain.port.in.task.GetTasksQuery;
import co.udes.microinternships.domain.port.out.TaskRepositoryPort;
import co.udes.microinternships.domain.vo.Money;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class TaskService implements CreateTaskUseCase, GetTasksQuery {

    private final TaskRepositoryPort taskRepository;

    public TaskService(TaskRepositoryPort taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Override
    @Transactional
    public Task execute(CreateTaskCommand cmd) {
        Task task = Task.publish(
                cmd.title(),
                cmd.description(),
                cmd.category(),
                Money.cop(cmd.budget()),
                cmd.deadline(),
                cmd.modality(),
                cmd.publisherId()
        );
        return taskRepository.save(task);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> all() { return taskRepository.findAll(); }

    @Override
    @Transactional(readOnly = true)
    public Optional<Task> byId(UUID id) { return taskRepository.findById(id); }

    @Override
    @Transactional(readOnly = true)
    public List<Task> byPublisher(UUID publisherId) {
        return taskRepository.findByPublisher(publisherId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Task> search(String term) {
        if (term == null || term.isBlank()) return taskRepository.findAll();
        return taskRepository.searchByTitle(term.trim());
    }
}
