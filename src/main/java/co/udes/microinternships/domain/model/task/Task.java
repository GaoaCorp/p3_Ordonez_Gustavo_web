package co.udes.microinternships.domain.model.task;

import co.udes.microinternships.domain.vo.Money;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Modelo de dominio de Task (Micropasantía).
 *
 * Centro del sistema: alrededor de Task giran Application, Payment, Review y Message.
 * Encapsula las transiciones de estado válidas.
 */
public class Task {

    private UUID id;
    private String title;
    private String description;
    private Category category;
    private Money budget;
    private LocalDate deadline;
    private Modality modality;
    private TaskStatus status;
    private UUID publisherId;
    private LocalDateTime publicationDate;
    private LocalDateTime updatedAt;

    public Task(UUID id,
                String title,
                String description,
                Category category,
                Money budget,
                LocalDate deadline,
                Modality modality,
                TaskStatus status,
                UUID publisherId,
                LocalDateTime publicationDate,
                LocalDateTime updatedAt) {
        this.id = id;
        this.title = requireText(title, "title");
        this.description = requireText(description, "description");
        this.category = Objects.requireNonNull(category, "category");
        this.budget = Objects.requireNonNull(budget, "budget");
        if (budget.isZero()) throw new IllegalArgumentException("El presupuesto debe ser mayor a 0");
        this.deadline = Objects.requireNonNull(deadline, "deadline");
        this.modality = modality == null ? Modality.REMOTO : modality;
        this.status = status == null ? TaskStatus.PUBLICADA : status;
        this.publisherId = Objects.requireNonNull(publisherId, "publisherId");
        this.publicationDate = publicationDate;
        this.updatedAt = updatedAt;
    }

    /** Crea una nueva tarea publicada (valida que la deadline no sea pasada). */
    public static Task publish(String title, String description, Category category, Money budget,
                               LocalDate deadline, Modality modality, UUID publisherId) {
        if (deadline == null || deadline.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException("La fecha límite debe ser futura");
        }
        return new Task(null, title, description, category, budget, deadline, modality,
                TaskStatus.PUBLICADA, publisherId, LocalDateTime.now(), LocalDateTime.now());
    }

    // ───────── Transiciones de estado ──────────────────────────────

    public void startWork() {
        requireStatus(TaskStatus.PUBLICADA, "Solo una tarea PUBLICADA puede iniciar trabajo");
        this.status = TaskStatus.EN_CURSO;
    }

    public void deliver() {
        requireStatus(TaskStatus.EN_CURSO, "Solo una tarea EN_CURSO puede entregarse");
        this.status = TaskStatus.ENTREGADA;
    }

    public void finish() {
        requireStatus(TaskStatus.ENTREGADA, "Solo una tarea ENTREGADA puede finalizarse");
        this.status = TaskStatus.FINALIZADA;
    }

    public void cancel() {
        if (this.status == TaskStatus.FINALIZADA) {
            throw new IllegalStateException("No se puede cancelar una tarea FINALIZADA");
        }
        this.status = TaskStatus.CANCELADA;
    }

    private void requireStatus(TaskStatus expected, String msg) {
        if (this.status != expected) {
            throw new IllegalStateException(msg + ". Estado actual: " + this.status);
        }
    }

    private static String requireText(String s, String field) {
        if (s == null || s.isBlank()) throw new IllegalArgumentException(field + " no puede estar vacío");
        return s.trim();
    }

    // ───────── Getters / setters ───────────────────────────────────

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Category getCategory() { return category; }
    public Money getBudget() { return budget; }
    public LocalDate getDeadline() { return deadline; }
    public Modality getModality() { return modality; }
    public TaskStatus getStatus() { return status; }
    public UUID getPublisherId() { return publisherId; }
    public LocalDateTime getPublicationDate() { return publicationDate; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }

    public void updateBasicInfo(String title, String description, Category category, Money budget,
                                LocalDate deadline, Modality modality) {
        this.title = requireText(title, "title");
        this.description = requireText(description, "description");
        this.category = Objects.requireNonNull(category);
        this.budget = Objects.requireNonNull(budget);
        this.deadline = Objects.requireNonNull(deadline);
        this.modality = modality;
    }
}
