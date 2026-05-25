package co.udes.microinternships.domain.exception;

public class InvalidStateTransitionException extends DomainException {
    public InvalidStateTransitionException(String msg) { super(msg); }
}
