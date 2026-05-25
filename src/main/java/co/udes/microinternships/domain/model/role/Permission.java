package co.udes.microinternships.domain.model.role;

import java.util.Objects;
import java.util.UUID;

/**
 * Permiso individual del sistema. Se compone de:
 *   - resource: sobre qué actúa (USER, TASK, PAYMENT, etc.)
 *   - action: qué se permite hacer (READ, CREATE, UPDATE, DELETE, ...)
 *
 * Convención: el nombre canónico es "{RESOURCE}_{ACTION}", p.ej. "TASK_CREATE".
 */
public class Permission {

    private UUID id;
    private String resource;
    private Action action;

    public Permission(UUID id, String resource, Action action) {
        this.id = id;
        this.resource = Objects.requireNonNull(resource);
        this.action = Objects.requireNonNull(action);
    }

    public String code() {
        return resource.toUpperCase() + "_" + action.name();
    }

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public String getResource() { return resource; }
    public Action getAction() { return action; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Permission p)) return false;
        return code().equals(p.code());
    }

    @Override
    public int hashCode() {
        return code().hashCode();
    }
}
