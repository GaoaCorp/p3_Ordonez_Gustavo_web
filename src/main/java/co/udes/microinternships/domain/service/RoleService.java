package co.udes.microinternships.domain.service;

import co.udes.microinternships.application.command.CreateRoleCommand;
import co.udes.microinternships.application.command.UpdateRoleCommand;
import co.udes.microinternships.domain.exception.RoleNotFoundException;
import co.udes.microinternships.domain.model.role.Role;
import co.udes.microinternships.domain.port.in.role.*;
import co.udes.microinternships.domain.port.out.RoleRepositoryPort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class RoleService implements
        CreateRoleUseCase,
        UpdateRoleUseCase,
        DeleteRoleUseCase,
        GetRolesQuery {

    private final RoleRepositoryPort roleRepository;

    public RoleService(RoleRepositoryPort roleRepository) {
        this.roleRepository = roleRepository;
    }

    @Override
    @Transactional
    public Role execute(CreateRoleCommand cmd) {
        if (roleRepository.existsByName(cmd.name())) {
            throw new IllegalArgumentException("Ya existe un rol con nombre: " + cmd.name());
        }
        Role r = Role.of(cmd.name().toUpperCase(), cmd.description());
        return roleRepository.save(r);
    }

    @Override
    @Transactional
    public Role execute(UpdateRoleCommand cmd) {
        Role r = roleRepository.findById(cmd.roleId())
                .orElseThrow(() -> new RoleNotFoundException(cmd.roleId().toString()));
        r.rename(cmd.name().toUpperCase());
        r.describe(cmd.description());
        return roleRepository.save(r);
    }

    @Override
    @Transactional
    public void execute(UUID roleId) {
        if (roleRepository.findById(roleId).isEmpty()) {
            throw new RoleNotFoundException(roleId.toString());
        }
        roleRepository.deleteById(roleId);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Role> all() { return roleRepository.findAll(); }

    @Override
    @Transactional(readOnly = true)
    public Optional<Role> byId(UUID id) { return roleRepository.findById(id); }

    @Override
    @Transactional(readOnly = true)
    public List<Role> search(String term) {
        if (term == null || term.isBlank()) return roleRepository.findAll();
        return roleRepository.findByNameOrDescriptionContaining(term.trim());
    }
}
