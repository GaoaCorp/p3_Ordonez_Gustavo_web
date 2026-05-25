package co.udes.microinternships.domain.exception;

import java.util.UUID;

public class UserNotFoundException extends NotFoundException {
    public UserNotFoundException(UUID id) {
        super("Usuario no encontrado: " + id);
    }
    public UserNotFoundException(String email) {
        super("Usuario no encontrado con email: " + email);
    }
}
