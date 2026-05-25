package co.udes.microinternships.infrastructure.config;

import co.udes.microinternships.application.command.RegisterUserCommand;
import co.udes.microinternships.domain.model.role.Action;
import co.udes.microinternships.domain.model.role.Permission;
import co.udes.microinternships.domain.model.role.Role;
import co.udes.microinternships.domain.model.user.UserType;
import co.udes.microinternships.domain.port.in.user.RegisterUserUseCase;
import co.udes.microinternships.domain.port.out.RoleRepositoryPort;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import co.udes.microinternships.domain.vo.Email;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Pobla la base de datos con datos iniciales en el arranque:
 *   - Roles: ADMIN, STUDENT, PUBLISHER (con permisos básicos)
 *   - Usuarios demo:
 *       admin@demo.com / admin123
 *       student@demo.com / student123
 *       publisher@demo.com / publisher123
 *
 * Idempotente: solo crea lo que no exista.
 */
@Component
public class DataInitializer implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DataInitializer.class);

    private final RoleRepositoryPort roleRepository;
    private final UserRepositoryPort userRepository;
    private final RegisterUserUseCase registerUser;

    public DataInitializer(RoleRepositoryPort roleRepository,
                           UserRepositoryPort userRepository,
                           RegisterUserUseCase registerUser) {
        this.roleRepository = roleRepository;
        this.userRepository = userRepository;
        this.registerUser = registerUser;
    }

    @Override
    @Transactional
    public void run(String... args) {
        seedRoles();
        seedUsers();
        log.info("==> DataInitializer terminó. Total usuarios: {}", userRepository.count());
    }

    private void seedRoles() {
        ensureRole("ADMIN", "Acceso completo al sistema", new String[][]{
                {"USER", "MANAGE"}, {"ROLE", "MANAGE"}, {"TASK", "MANAGE"},
                {"PAYMENT", "MANAGE"}, {"NOTIFICATION", "MANAGE"}
        });
        ensureRole("PUBLISHER", "Publica tareas y contrata estudiantes", new String[][]{
                {"TASK", "CREATE"}, {"TASK", "READ"}, {"TASK", "UPDATE"},
                {"APPLICATION", "READ"}, {"APPLICATION", "UPDATE"}, {"PAYMENT", "CREATE"}
        });
        ensureRole("STUDENT", "Estudiante que se postula a tareas", new String[][]{
                {"TASK", "READ"}, {"APPLICATION", "CREATE"}, {"APPLICATION", "READ"},
                {"PROFILE", "UPDATE"}
        });
    }

    private void ensureRole(String name, String description, String[][] permissions) {
        if (roleRepository.findByName(name).isPresent()) return;
        Role role = Role.of(name, description);
        for (String[] p : permissions) {
            try {
                role.addPermission(new Permission(null, p[0], Action.valueOf(p[1])));
            } catch (IllegalArgumentException e) {
                log.warn("Permiso inválido {} {}: {}", p[0], p[1], e.getMessage());
            }
        }
        roleRepository.save(role);
        log.info("Rol creado: {}", name);
    }

    private void seedUsers() {
        ensureUser("Admin", "User", "admin@demo.com", "admin123", UserType.ADMIN);
        ensureUser("Estudiante", "Demo", "student@demo.com", "student123", UserType.STUDENT);
        ensureUser("Publicador", "Demo", "publisher@demo.com", "publisher123", UserType.PUBLISHER);
    }

    private void ensureUser(String firstName, String lastName, String email,
                            String password, UserType type) {
        if (userRepository.existsByEmail(Email.of(email))) return;
        registerUser.execute(new RegisterUserCommand(firstName, lastName, email, password, type));
        log.info("Usuario creado: {} ({})", email, type);
    }
}
