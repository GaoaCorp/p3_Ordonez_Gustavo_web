package co.udes.microinternships.domain.exception;

import java.util.UUID;

public class TaskNotFoundException extends NotFoundException {
    public TaskNotFoundException(UUID id) {
        super("Tarea no encontrada: " + id);
    }
}
