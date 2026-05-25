package co.udes.microinternships.infrastructure.persistence.adapter;

import co.udes.microinternships.domain.model.role.Action;
import co.udes.microinternships.domain.model.role.Permission;
import co.udes.microinternships.domain.model.role.Role;
import co.udes.microinternships.domain.port.out.RoleRepositoryPort;
import co.udes.microinternships.infrastructure.persistence.entity.RoleJpaEntity;
import co.udes.microinternships.infrastructure.persistence.repository.RoleJpaRepository;
import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class RoleRepositoryAdapter implements RoleRepositoryPort {

    private final RoleJpaRepository jpaRepository;

    public RoleRepositoryAdapter(RoleJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Role save(Role role) {
        RoleJpaEntity entity = (role.getId() != null)
                ? jpaRepository.findById(role.getId()).orElse(new RoleJpaEntity())
                : new RoleJpaEntity();

        entity.setName(role.getName());
        entity.setDescription(role.getDescription());

        Set<String> codes = new HashSet<>();
        for (Permission p : role.getPermissions()) codes.add(p.code());
        entity.setPermissionCodes(codes);

        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<Role> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public Optional<Role> findByName(String name) {
        return jpaRepository.findByName(name.toUpperCase()).map(this::toDomain);
    }

    @Override
    public List<Role> findAll() {
        return jpaRepository.findAll().stream().map(this::toDomain).toList();
    }

    @Override
    public List<Role> findByNameOrDescriptionContaining(String term) {
        return jpaRepository.searchByTerm(term).stream().map(this::toDomain).toList();
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public boolean existsByName(String name) {
        return jpaRepository.existsByName(name.toUpperCase());
    }

    public Role toDomain(RoleJpaEntity e) {
        Set<Permission> perms = new HashSet<>();
        if (e.getPermissionCodes() != null) {
            for (String code : e.getPermissionCodes()) {
                int idx = code.lastIndexOf('_');
                if (idx > 0) {
                    String resource = code.substring(0, idx);
                    String actionStr = code.substring(idx + 1);
                    try {
                        perms.add(new Permission(null, resource, Action.valueOf(actionStr)));
                    } catch (IllegalArgumentException ignored) { /* código mal formado: ignorar */ }
                }
            }
        }
        return new Role(e.getId(), e.getName(), e.getDescription(), perms);
    }
}
