package co.udes.microinternships.domain.exception;

public class DuplicateEmailException extends DomainException {
    public DuplicateEmailException(String email) {
        super("Ya existe un usuario con el email: " + email);
    }
}
