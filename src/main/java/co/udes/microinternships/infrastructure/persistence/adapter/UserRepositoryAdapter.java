package co.udes.microinternships.infrastructure.persistence.adapter;

import co.udes.microinternships.domain.model.role.Role;
import co.udes.microinternships.domain.model.user.User;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import co.udes.microinternships.domain.vo.Email;
import co.udes.microinternships.domain.vo.FullName;
import co.udes.microinternships.domain.vo.HashedPassword;
import co.udes.microinternships.infrastructure.persistence.entity.RoleJpaEntity;
import co.udes.microinternships.infrastructure.persistence.entity.UserJpaEntity;
import co.udes.microinternships.infrastructure.persistence.repository.RoleJpaRepository;
import co.udes.microinternships.infrastructure.persistence.repository.UserJpaRepository;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/**
 * Adapter de salida que implementa UserRepositoryPort delegando en Spring Data JPA.
 *
 * Responsabilidad: traducir entre el modelo de dominio (User) y la entidad JPA
 * (UserJpaEntity). El dominio no conoce JPA.
 */
@Component
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserJpaRepository userJpaRepository;
    private final RoleJpaRepository roleJpaRepository;
    private final RoleRepositoryAdapter roleAdapter;

    public UserRepositoryAdapter(UserJpaRepository userJpaRepository,
                                 RoleJpaRepository roleJpaRepository,
                                 RoleRepositoryAdapter roleAdapter) {
        this.userJpaRepository = userJpaRepository;
        this.roleJpaRepository = roleJpaRepository;
        this.roleAdapter = roleAdapter;
    }

    @Override
    public User save(User user) {
        UserJpaEntity entity = (user.getId() != null)
                ? userJpaRepository.findById(user.getId()).orElse(new UserJpaEntity())
                : new UserJpaEntity();

        entity.setFirstName(user.getName().firstName());
        entity.setLastName(user.getName().lastName());
        entity.setEmail(user.getEmail().value());
        entity.setPasswordHash(user.getPassword().value());
        entity.setStatus(user.getStatus());
        entity.setType(user.getType());
        entity.setLastLoginAt(user.getLastLoginAt());

        // Roles: resolvemos por nombre
        Set<RoleJpaEntity> roleEntities = new HashSet<>();
        for (Role r : user.getRoles()) {
            roleJpaRepository.findByName(r.getName()).ifPresent(roleEntities::add);
        }
        entity.setRoles(roleEntities);

        UserJpaEntity saved = userJpaRepository.save(entity);
        return toDomain(saved);
    }

    @Override
    public Optional<User> findById(UUID id) {
        return userJpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<User> findByEmail(Email email) {
        return userJpaRepository.findByEmailIgnoreCase(email.value()).map(this::toDomain);
    }

    @Override
    public boolean existsByEmail(Email email) {
        return userJpaRepository.existsByEmailIgnoreCase(email.value());
    }

    @Override
    public List<User> findAll() {
        return userJpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<User> findByNameContaining(String term) {
        return userJpaRepository.searchByTerm(term).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        userJpaRepository.deleteById(id);
    }

    @Override
    public long count() {
        return userJpaRepository.count();
    }

    // ──────────────────────────── Mappers ────────────────────────────

    public User toDomain(UserJpaEntity e) {
        Set<Role> roles = new HashSet<>();
        if (e.getRoles() != null) {
            for (RoleJpaEntity re : e.getRoles()) {
                roles.add(roleAdapter.toDomain(re));
            }
        }
        return new User(
                e.getId(),
                FullName.of(e.getFirstName(), e.getLastName()),
                Email.of(e.getEmail()),
                HashedPassword.of(e.getPasswordHash()),
                e.getStatus(),
                e.getType(),
                roles,
                e.getCreatedAt(),
                e.getUpdatedAt(),
                e.getLastLoginAt()
        );
    }
}
