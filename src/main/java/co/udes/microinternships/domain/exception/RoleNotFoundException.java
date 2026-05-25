package co.udes.microinternships.domain.exception;

public class RoleNotFoundException extends NotFoundException {
    public RoleNotFoundException(String name) {
        super("Rol no encontrado: " + name);
    }
}
