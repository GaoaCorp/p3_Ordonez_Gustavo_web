package co.udes.microinternships.domain.model.role;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Rol del sistema (ADMIN, STUDENT, PUBLISHER, etc.).
 * Agrupa permisos asignados a usuarios.
 */
public class Role {

    private UUID id;
    private String name;
    private String description;
    private final Set<Permission> permissions;

    public Role(UUID id, String name, String description, Set<Permission> permissions) {
        this.id = id;
        this.name = Objects.requireNonNull(name);
        this.description = description;
        this.permissions = permissions == null ? new HashSet<>() : new HashSet<>(permissions);
    }

    public static Role of(String name, String description) {
        return new Role(null, name, description, new HashSet<>());
    }

    public void rename(String newName) {
        this.name = Objects.requireNonNull(newName);
    }

    public void describe(String newDescription) {
        this.description = newDescription;
    }

    public void addPermission(Permission p) {
        this.permissions.add(Objects.requireNonNull(p));
    }

    public void removePermission(Permission p) {
        this.permissions.remove(p);
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Set<Permission> getPermissions() { return new HashSet<>(permissions); }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Role r)) return false;
        return Objects.equals(name, r.name);
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(name);
    }
}
