package co.udes.microinternships.domain.exception;

/** Excepción base de la capa de dominio. */
public abstract class DomainException extends RuntimeException {
    protected DomainException(String message) { super(message); }
    protected DomainException(String message, Throwable cause) { super(message, cause); }
}
