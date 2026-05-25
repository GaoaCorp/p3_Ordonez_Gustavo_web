package co.udes.microinternships.domain.exception;

public class PasswordMismatchException extends DomainException {
    public PasswordMismatchException() { super("La contraseña actual es incorrecta"); }
}
