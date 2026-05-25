package co.udes.microinternships.domain.exception;

import java.util.UUID;

public class ApplicationNotFoundException extends NotFoundException {
    public ApplicationNotFoundException(UUID id) {
        super("Postulación no encontrada: " + id);
    }
}
