package co.udes.microinternships.domain.exception;

/** Recurso no encontrado por id u otro identificador. */
public class NotFoundException extends DomainException {
    public NotFoundException(String message) { super(message); }
}
