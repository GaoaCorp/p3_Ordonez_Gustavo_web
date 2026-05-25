package co.udes.microinternships.infrastructure.persistence.adapter;

import co.udes.microinternships.domain.model.task.Task;
import co.udes.microinternships.domain.model.task.TaskStatus;
import co.udes.microinternships.domain.port.out.TaskRepositoryPort;
import co.udes.microinternships.domain.vo.Money;
import co.udes.microinternships.infrastructure.persistence.entity.TaskJpaEntity;
import co.udes.microinternships.infrastructure.persistence.repository.TaskJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
public class TaskRepositoryAdapter implements TaskRepositoryPort {

    private final TaskJpaRepository jpa;

    public TaskRepositoryAdapter(TaskJpaRepository jpa) { this.jpa = jpa; }

    @Override
    public Task save(Task task) {
        TaskJpaEntity e = task.getId() != null
                ? jpa.findById(task.getId()).orElse(new TaskJpaEntity())
                : new TaskJpaEntity();
        e.setTitle(task.getTitle());
        e.setDescription(task.getDescription());
        e.setCategory(task.getCategory());
        e.setBudget(task.getBudget().amount());
        e.setCurrency(task.getBudget().currency());
        e.setDeadline(task.getDeadline());
        e.setModality(task.getModality());
        e.setStatus(task.getStatus());
        e.setPublisherId(task.getPublisherId());
        return toDomain(jpa.save(e));
    }

    @Override
    public Optional<Task> findById(UUID id) { return jpa.findById(id).map(this::toDomain); }

    @Override
    public List<Task> findAll() { return jpa.findAll().stream().map(this::toDomain).toList(); }

    @Override
    public List<Task> findByPublisher(UUID pid) { return jpa.findByPublisherId(pid).stream().map(this::toDomain).toList(); }

    @Override
    public List<Task> findByStatus(TaskStatus s) { return jpa.findByStatus(s).stream().map(this::toDomain).toList(); }

    @Override
    public List<Task> searchByTitle(String t) { return jpa.findByTitleContainingIgnoreCase(t).stream().map(this::toDomain).toList(); }

    @Override
    public void deleteById(UUID id) { jpa.deleteById(id); }

    private Task toDomain(TaskJpaEntity e) {
        return new Task(
                e.getId(), e.getTitle(), e.getDescription(), e.getCategory(),
                new Money(e.getBudget(), e.getCurrency()), e.getDeadline(),
                e.getModality(), e.getStatus(), e.getPublisherId(),
                e.getCreatedAt(), e.getUpdatedAt()
        );
    }
}
