package co.udes.microinternships.domain.model.user;

import co.udes.microinternships.domain.model.role.Role;
import co.udes.microinternships.domain.vo.Email;
import co.udes.microinternships.domain.vo.FullName;
import co.udes.microinternships.domain.vo.HashedPassword;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

/**
 * Raíz del agregado User. Modelo de dominio puro (sin anotaciones JPA).
 *
 * Esta clase encapsula las reglas de negocio del usuario:
 *   - cambio de contraseña
 *   - cambio de email (que debe ser único, validado por el servicio)
 *   - activación/desactivación
 *   - asignación de roles
 *
 * La persistencia se realiza mediante UserJpaEntity en la capa de infraestructura.
 */
public class User {

    private UUID id;
    private FullName name;
    private Email email;
    private HashedPassword password;
    private UserStatus status;
    private UserType type;
    private final Set<Role> roles;

    // Auditoría
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime lastLoginAt;

    public User(UUID id,
                FullName name,
                Email email,
                HashedPassword password,
                UserStatus status,
                UserType type,
                Set<Role> roles,
                LocalDateTime createdAt,
                LocalDateTime updatedAt,
                LocalDateTime lastLoginAt) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "name");
        this.email = Objects.requireNonNull(email, "email");
        this.password = Objects.requireNonNull(password, "password");
        this.status = status == null ? UserStatus.ACTIVE : status;
        this.type = Objects.requireNonNull(type, "type");
        this.roles = roles == null ? new HashSet<>() : new HashSet<>(roles);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.lastLoginAt = lastLoginAt;
    }

    /** Factory para crear un usuario nuevo (sin id ni timestamps). */
    public static User newUser(FullName name, Email email, HashedPassword password, UserType type) {
        return new User(null, name, email, password, UserStatus.ACTIVE, type, new HashSet<>(), null, null, null);
    }

    // ───────── Comportamiento de dominio ──────────────────────────────

    public void rename(FullName newName) {
        this.name = Objects.requireNonNull(newName);
    }

    public void changeEmail(Email newEmail) {
        this.email = Objects.requireNonNull(newEmail);
    }

    public void changePassword(HashedPassword newPassword) {
        this.password = Objects.requireNonNull(newPassword);
    }

    public void activate() {
        this.status = UserStatus.ACTIVE;
    }

    public void deactivate() {
        this.status = UserStatus.INACTIVE;
    }

    public void lock() {
        this.status = UserStatus.LOCKED;
    }

    public void registerLogin(LocalDateTime when) {
        this.lastLoginAt = when;
    }

    public void addRole(Role role) {
        this.roles.add(Objects.requireNonNull(role));
    }

    public void removeRole(Role role) {
        this.roles.remove(role);
    }

    public void clearRoles() {
        this.roles.clear();
    }

    public boolean canLogin() {
        return status != null && status.canLogin();
    }

    // ───────── Getters ───────────────────────────────────────────────

    public UUID getId() { return id; }
    public void setId(UUID id) { this.id = id; }
    public FullName getName() { return name; }
    public Email getEmail() { return email; }
    public HashedPassword getPassword() { return password; }
    public UserStatus getStatus() { return status; }
    public UserType getType() { return type; }
    public Set<Role> getRoles() { return new HashSet<>(roles); }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    public LocalDateTime getLastLoginAt() { return lastLoginAt; }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof User u)) return false;
        return id != null && id.equals(u.id);
    }

    @Override
    public int hashCode() {
        return id == null ? 0 : id.hashCode();
    }
}
