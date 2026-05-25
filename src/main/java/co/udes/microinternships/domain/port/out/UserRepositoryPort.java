package co.udes.microinternships.domain.port.out;

import co.udes.microinternships.domain.model.user.User;
import co.udes.microinternships.domain.vo.Email;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Puerto de salida para persistencia de Usuarios.
 * La implementación concreta vive en infrastructure.persistence.adapter.
 */
public interface UserRepositoryPort {
    User save(User user);
    Optional<User> findById(UUID id);
    Optional<User> findByEmail(Email email);
    boolean existsByEmail(Email email);
    List<User> findAll();
    List<User> findByNameContaining(String term);
    void deleteById(UUID id);
    long count();
}
