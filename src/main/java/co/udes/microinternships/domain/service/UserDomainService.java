package co.udes.microinternships.domain.service;

import co.udes.microinternships.domain.exception.DuplicateEmailException;
import co.udes.microinternships.domain.exception.UserNotFoundException;
import co.udes.microinternships.domain.model.user.User;
import co.udes.microinternships.domain.port.out.UserRepositoryPort;
import co.udes.microinternships.domain.vo.Email;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Servicio de dominio para reglas transversales del agregado User
 * (cosas que no son responsabilidad natural de un solo User).
 */
@Service
public class UserDomainService {

    private final UserRepositoryPort userRepository;

    public UserDomainService(UserRepositoryPort userRepository) {
        this.userRepository = userRepository;
    }

    /** Garantiza que el email no esté en uso. */
    public void assertEmailUnique(Email email) {
        if (userRepository.existsByEmail(email)) {
            throw new DuplicateEmailException(email.value());
        }
    }

    /** Carga un usuario por id o lanza excepción. */
    public User loadUser(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    /** Carga un usuario por email o lanza excepción. */
    public User loadUserByEmail(Email email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new UserNotFoundException(email.value()));
    }
}
