package co.udes.microinternships.domain.exception;

public class DuplicateApplicationException extends DomainException {
    public DuplicateApplicationException() {
        super("El estudiante ya se postuló a esta tarea");
    }
}
