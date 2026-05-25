package co.udes.microinternships.domain.model.application;

import co.udes.microinternships.domain.vo.Money;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.UUID;

/**
 * Postulación de un Student a una Task.
 * Restricción: un estudiante no puede postular dos veces a la misma tarea.
 */
public class Application {

    private UUID id;
    private UUID taskId;
    private UUID studentId;
    private String message;
    private Money economicProposal;
    private ApplicationStatus status;
    private LocalDateTime applicationDate;

    public Application(UUID id, UUID taskId, UUID studentId, String message,
                       Money economicProposal, ApplicationStatus status,
                       LocalDateTime applicationDate) {
        this.id = id;
        this.taskId = Objects.requireNonNull(taskId, "taskId");
        this.studentId = Objects.requireNonNull(studentId, "studentId");
        this.message = message;
        this.economicProposal = economicProposal;
        this.status = status == null ? ApplicationStatus.PENDIENTE : status;
        this.applicationDate = applicationDate;
    }

    public static Application submit(UUID taskId, UUID studentId, String message, Money proposal) {
        return new Application(null, taskId, studentId, message, proposal,
                ApplicationStatus.PENDIENTE, LocalDateTime.now());
    }

    public void accept() {
        requireStatus(ApplicationStatus.PENDIENTE, "Solo postulaciones PENDIENTES pueden aceptarse");
        this.status = ApplicationStatus.ACEPTADA;
    }

    public void reject() {
        requireStatus(ApplicationStatus.PENDIENTE, "Solo postulaciones PENDIENTES pueden rechazarse");
        this.status = ApplicationStatus.RECHAZADA;
    }

    public void cancel() {
        if (status == ApplicationStatus.ACEPTADA) {
            throw new IllegalStateException("No se puede cancelar una postulación ACEPTADA");
        }
        this.status = ApplicationStatus.CANCELADA;
    }

    private void requireStatus(ApplicationStatus expected, String msg) {
        if (this.status != expected) {
            throw new IllegalStateException(msg + ". Estado actual: " + this.status);
        }
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public UUID getTaskId() { return taskId; }
    public UUID getStudentId() { return studentId; }
    public String getMessage() { return message; }
    public Money getEconomicProposal() { return economicProposal; }
    public ApplicationStatus getStatus() { return status; }
    public LocalDateTime getApplicationDate() { return applicationDate; }
}
