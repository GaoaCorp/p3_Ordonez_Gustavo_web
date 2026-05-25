package co.udes.microinternships.domain.service;

import co.udes.microinternships.application.command.RegisterUserCommand;
import co.udes.microinternships.domain.model.role.Role;
import co.udes.microinternships.domain.model.user.User;
import co.udes.microinternships.domain.model.user.UserType;
import co.udes.microinternships.domain.port.in.user.RegisterUserUseCase;
import co.udes.microinternships.domain.port.out.PasswordEncoderPort;
import co.udes.microinternships.domain.port.out.RoleRepositoryPort;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import co.udes.microinternships.domain.vo.Email;
import co.udes.microinternships.domain.vo.FullName;
import co.udes.microinternships.domain.vo.HashedPassword;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RegisterUserService implements RegisterUserUseCase {

    private final UserRepositoryPort userRepository;
    private final RoleRepositoryPort roleRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final UserDomainService userDomainService;

    public RegisterUserService(UserRepositoryPort userRepository,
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
    public User execute(RegisterUserCommand cmd) {
        Email email = Email.of(cmd.email());
        userDomainService.assertEmailUnique(email);

        FullName name = FullName.of(cmd.firstName(), cmd.lastName());
        HashedPassword pwd = passwordEncoder.encode(cmd.rawPassword());
        UserType type = cmd.type() == null ? UserType.STUDENT : cmd.type();

        User user = User.newUser(name, email, pwd, type);

        // Asigna rol por defecto según el tipo de usuario
        String defaultRoleName = switch (type) {
            case ADMIN -> "ADMIN";
            case PUBLISHER -> "PUBLISHER";
            case STUDENT -> "STUDENT";
        };
        roleRepository.findByName(defaultRoleName).ifPresent(user::addRole);
        // Si no existe el rol, no se asigna ninguno (el DataInitializer los creará al inicio)

        return userRepository.save(user);
    }
}
