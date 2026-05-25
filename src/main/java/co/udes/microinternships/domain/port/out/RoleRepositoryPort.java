package co.udes.microinternships.domain.port.out;

import co.udes.microinternships.domain.model.role.Role;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RoleRepositoryPort {
    Role save(Role role);
    Optional<Role> findById(UUID id);
    Optional<Role> findByName(String name);
    List<Role> findAll();
    List<Role> findByNameOrDescriptionContaining(String term);
    void deleteById(UUID id);
    boolean existsByName(String name);
}
