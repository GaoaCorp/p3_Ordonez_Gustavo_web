package co.udes.microinternships.domain.service;

import co.udes.microinternships.application.command.UpdateUserCommand;
import co.udes.microinternships.domain.exception.DuplicateEmailException;
import co.udes.microinternships.domain.exception.RoleNotFoundException;
import co.udes.microinternships.domain.model.role.Role;
import co.udes.microinternships.domain.model.user.User;
import co.udes.microinternships.domain.port.in.user.UpdateUserUseCase;
import co.udes.microinternships.domain.port.out.PasswordEncoderPort;
import co.udes.microinternships.domain.port.out.RoleRepositoryPort;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import co.udes.microinternships.domain.vo.Email;
import co.udes.microinternships.domain.vo.FullName;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.Set;

@Service
public class UpdateUserService implements UpdateUserUseCase {

    private final UserRepositoryPort userRepository;
    private final RoleRepositoryPort roleRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final UserDomainService userDomainService;

    public UpdateUserService(UserRepositoryPort userRepository,
                             RoleRepositoryPort roleRepository,
                             PasswordEncoderPort passwordEncoder,
                             UserDomainService userDomainService) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
        this.userDomainService = userDomainService;
    }

    @Override
    @Transactional
    public User execute(UpdateUserCommand cmd) {
        User user = userDomainService.loadUser(cmd.userId());

        // Email — validar unicidad si cambia
        Email newEmail = Email.of(cmd.email());
        if (!user.getEmail().equals(newEmail)) {
            if (userRepository.existsByEmail(newEmail)) {
                throw new DuplicateEmailException(newEmail.value());
            }
            user.changeEmail(newEmail);
        }

        // Nombre
        user.rename(FullName.of(cmd.firstName(), cmd.lastName()));

        // Contraseña (solo si vino)
        if (cmd.rawPasswordOrNull() != null && !cmd.rawPasswordOrNull().isBlank()) {
            user.changePassword(passwordEncoder.encode(cmd.rawPasswordOrNull()));
        }

        // Roles
        if (cmd.roleNames() != null) {
            Set<Role> roles = new HashSet<>();
            for (String name : cmd.roleNames()) {
                Role r = roleRepository.findByName(name)
                        .orElseThrow(() -> new RoleNotFoundException(name));
                roles.add(r);
            }
            // Reemplazar conjunto de roles
            user.clearRoles();
            roles.forEach(user::addRole);
        }

        return userRepository.save(user);
    }
}
